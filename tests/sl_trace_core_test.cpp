// Phase 9B.1 host test for runtime/src/sl_trace_core.h.
// Synthetic events only. No game data, no runtime, no Android.
//
// Build and run on the host:
//   clang++ -std=c++20 -O2 -pthread -I runtime/src tests/sl_trace_core_test.cpp -o sl_trace_core_test
#include "sl_trace_core.h"

#include <atomic>
#include <cstdio>
#include <cstdint>
#include <thread>
#include <vector>

using nx::sl_trace::TraceCore;
using nx::sl_trace::TraceEvent;
using nx::sl_trace::TraceState;

static int g_failures = 0;
#define CHECK(cond, msg)                                                      \
    do {                                                                      \
        if (!(cond)) {                                                        \
            std::printf("FAIL: %s (line %d)\n", msg, __LINE__);               \
            g_failures++;                                                     \
        }                                                                     \
    } while (0)

using Core8 = TraceCore<8>;
using Core32 = TraceCore<32>;
using Core64k = TraceCore<65536>;

static void test_state_transitions() {
    Core8 c;
    CHECK(c.state() == TraceState::Compiled, "initial state Compiled");
    CHECK(!c.active(), "not active initially");
    CHECK(!c.record(1, 0x100, 0x200, 0x50, 1, 100), "record rejected when Compiled");
    CHECK(!c.finish_install(true), "finish_install rejected in Compiled");
    CHECK(c.for_each_committed([](const TraceEvent&) {}).reserved == 0, "no reservation when Compiled");

    CHECK(c.begin_install(), "Compiled -> Installing");
    CHECK(c.state() == TraceState::Installing, "state Installing");
    CHECK(!c.begin_install(), "second begin_install is idempotent (no-op)");
    CHECK(!c.record(1, 0x100, 0x200, 0x50, 1, 100), "record rejected while Installing");

    CHECK(c.finish_install(true), "Installing -> Active");
    CHECK(c.state() == TraceState::Active, "state Active");
    CHECK(c.active(), "active");
    CHECK(!c.begin_install(), "begin_install in Active is a no-op");
    CHECK(!c.finish_install(false), "finish_install in Active is a no-op");
    CHECK(c.record(1, 0x100, 0x200, 0x50, 1, 100), "record accepted in Active");

    c.disable();
    CHECK(c.state() == TraceState::Disabled, "Active -> Disabled");
    CHECK(!c.active(), "not active after Disabled");
    CHECK(!c.record(2, 0x300, 0x400, 0x51, 2, 101), "record rejected in Disabled");
    CHECK(!c.begin_install(), "begin_install rejected in Disabled");
    CHECK(!c.finish_install(true), "finish_install rejected in Disabled");
}

static void test_failed_install() {
    Core8 c;
    CHECK(c.begin_install(), "start install");
    CHECK(c.finish_install(false), "Installing -> Failed");
    CHECK(c.state() == TraceState::Failed, "state Failed");
    CHECK(!c.active(), "not active in Failed");
    CHECK(!c.record(1, 0, 0, 0, 0, 0), "record rejected in Failed");
    CHECK(!c.begin_install(), "cannot reinstall after Failed");
    CHECK(!c.finish_install(true), "cannot become Active after Failed");
    c.disable();
    CHECK(c.state() == TraceState::Disabled, "Failed -> Disabled allowed");
}

static void test_capacity_and_drop() {
    Core8 c;
    c.begin_install();
    c.finish_install(true);
    for (int i = 0; i < 8; i++) {
        CHECK(c.record(uint32_t(i + 1), 0x1000u + i, 0x2000u + i, uint64_t(0x50 + i), int64_t(100 + i),
                       uint64_t(1000 + i)),
              "record within capacity");
    }
    CHECK(!c.record(9, 0x999, 0x888, 0x77, 7, 7), "record beyond capacity is dropped");
    CHECK(!c.record(9, 0x999, 0x888, 0x77, 7, 7), "second dropped record");

    std::vector<TraceEvent> rows;
    auto s = c.for_each_committed([&](const TraceEvent& e) { rows.push_back(e); });
    CHECK(rows.size() == 8, "8 committed rows");
    CHECK(s.reserved == 10, "reserved counts dropped reservations too");
    CHECK(s.limit == 8, "limit is capacity");
    CHECK(s.committed == 8, "committed count");
    CHECK(s.incomplete == 0, "no incomplete slots");
    CHECK(s.dropped == 2, "dropped count");
    CHECK(s.overflow, "overflow flag set");
    for (int i = 0; i < 8; i++) {
        const TraceEvent& e = rows[size_t(i)];
        CHECK(e.seq == uint64_t(i + 1), "1-based seq equals index + 1");
        CHECK(e.tick == uint64_t(1000 + i), "tick field");
        CHECK(e.guest_tid == uint64_t(0x50 + i), "guest_tid field");
        CHECK(e.host_tid == int64_t(100 + i), "host_tid field");
        CHECK(e.site == uint32_t(i + 1), "site field");
        CHECK(e.module_pc == 0x1000u + uint32_t(i), "module_pc field");
        CHECK(e.return_pc == 0x2000u + uint32_t(i), "return_pc field");
        CHECK(e.reserved == 0, "padding field is 0");
    }
    // Export is repeatable and does not change the buffer.
    auto s2 = c.for_each_committed([](const TraceEvent&) {});
    CHECK(s2.reserved == 10 && s2.committed == 8 && s2.dropped == 2 && s2.overflow, "second export equal");
}

static bool coherent(const TraceEvent& e) {
    return e.site == uint32_t(e.guest_tid) + 1u && e.module_pc == 0x10000u + uint32_t(e.guest_tid) &&
           e.host_tid == int64_t(1000) + int64_t(e.guest_tid) &&
           e.tick == uint64_t(e.return_pc) * 4u + e.guest_tid && e.reserved == 0;
}

static void test_concurrent_writers_and_export() {
    Core64k c;
    c.begin_install();
    c.finish_install(true);
    constexpr int kWriters = 4;
    constexpr int kPerWriter = 8000;
    std::atomic<bool> writing{true};
    std::atomic<uint64_t> exports{0};
    std::atomic<uint64_t> bad_rows{0};

    std::thread reader([&] {
        uint64_t prev_committed = 0;
        while (writing.load(std::memory_order_acquire)) {
            uint64_t seen_bad = 0;
            auto s = c.for_each_committed([&](const TraceEvent& e) {
                if (!coherent(e)) seen_bad++;
            });
            if (seen_bad != 0) bad_rows.fetch_add(seen_bad);
            if (s.committed < prev_committed) bad_rows.fetch_add(1);  // committed is monotonic
            prev_committed = s.committed;
            if (s.committed + s.incomplete != s.limit) bad_rows.fetch_add(1);
            exports.fetch_add(1);
        }
    });
    std::vector<std::thread> writers;
    for (int w = 0; w < kWriters; w++) {
        writers.emplace_back([&, w] {
            for (int i = 0; i < kPerWriter; i++) {
                const uint64_t tick = uint64_t(i) * 4u + uint64_t(w);
                bool ok = c.record(uint32_t(w + 1), 0x10000u + uint32_t(w), uint32_t(i),
                                   uint64_t(w), int64_t(1000 + w), tick);
                if (!ok) bad_rows.fetch_add(1);
            }
        });
    }
    for (auto& t : writers) t.join();
    writing.store(false);
    reader.join();

    CHECK(exports.load() > 0, "reader exported during writes");
    CHECK(bad_rows.load() == 0, "no torn rows, no count mismatch, no rejected record");

    // Quiescent: all events committed, unique seq, exactly kCapacity rows.
    std::vector<TraceEvent> rows;
    auto s = c.for_each_committed([&](const TraceEvent& e) { rows.push_back(e); });
    CHECK(s.reserved == uint64_t(kWriters) * kPerWriter, "reserved equals total records");
    CHECK(s.committed == rows.size(), "committed equals rows");
    CHECK(s.committed == uint64_t(kWriters) * kPerWriter, "all events committed");
    CHECK(s.incomplete == 0, "no incomplete after writers stop");
    CHECK(!s.overflow, "no overflow");
    std::vector<uint8_t> seen(rows.size() + 1, 0);
    uint64_t bad_seq = 0, bad_row = 0;
    for (const auto& e : rows) {
        if (e.seq == 0 || e.seq > rows.size() || seen[size_t(e.seq)]) bad_seq++;
        else seen[size_t(e.seq)] = 1;
        if (!coherent(e)) bad_row++;
    }
    CHECK(bad_seq == 0, "seq is unique and in 1..committed");
    CHECK(bad_row == 0, "every final row is coherent");

    // Repeated export after quiescence returns identical data.
    std::vector<TraceEvent> rows2;
    c.for_each_committed([&](const TraceEvent& e) { rows2.push_back(e); });
    CHECK(rows2.size() == rows.size(), "repeat export row count");
    bool same = true;
    for (size_t i = 0; i < rows.size() && i < rows2.size(); i++) {
        const TraceEvent& a = rows[i];
        const TraceEvent& b = rows2[i];
        if (a.seq != b.seq || a.tick != b.tick || a.guest_tid != b.guest_tid || a.host_tid != b.host_tid ||
            a.site != b.site || a.module_pc != b.module_pc || a.return_pc != b.return_pc)
            same = false;
    }
    CHECK(same, "repeat export returns identical rows");
}

static void test_concurrent_overflow() {
    Core32 c;
    c.begin_install();
    c.finish_install(true);
    constexpr int kWriters = 8;
    constexpr int kPerWriter = 200;
    std::atomic<uint64_t> rejected{0};
    std::vector<std::thread> writers;
    for (int w = 0; w < kWriters; w++) {
        writers.emplace_back([&, w] {
            for (int i = 0; i < kPerWriter; i++) {
                const uint64_t tick = uint64_t(i) * 4u + uint64_t(w);
                bool ok = c.record(uint32_t(w + 1), 0x10000u + uint32_t(w), uint32_t(i),
                                   uint64_t(w), int64_t(1000 + w), tick);
                if (!ok) rejected.fetch_add(1);
            }
        });
    }
    for (auto& t : writers) t.join();
    std::vector<uint32_t> sites;
    auto s = c.for_each_committed([&](const TraceEvent& e) {
        if (!coherent(e)) g_failures++;
        sites.push_back(e.site);
    });
    CHECK(s.committed == 32, "committed equals capacity");
    CHECK(s.incomplete == 0, "no incomplete");
    CHECK(s.dropped == uint64_t(kWriters) * kPerWriter - 32, "dropped count");
    CHECK(rejected.load() == s.dropped, "record return false matches dropped count");
    CHECK(s.overflow, "overflow flag");
    CHECK(sites.size() == 32, "32 rows");
    CHECK(s.reserved == uint64_t(kWriters) * kPerWriter, "reserved equals attempts");
}

static void test_install_once_concurrent() {
    Core8 c;
    std::atomic<int> winners{0};
    std::vector<std::thread> ts;
    for (int i = 0; i < 8; i++) {
        ts.emplace_back([&] {
            if (c.begin_install()) winners.fetch_add(1);
        });
    }
    for (auto& t : ts) t.join();
    CHECK(winners.load() == 1, "exactly one concurrent begin_install wins");
    CHECK(c.state() == TraceState::Installing, "state Installing");
    CHECK(c.finish_install(true), "finish install once");
    CHECK(c.state() == TraceState::Active, "Active");
}

int main() {
    test_state_transitions();
    test_failed_install();
    test_capacity_and_drop();
    test_concurrent_writers_and_export();
    test_concurrent_overflow();
    test_install_once_concurrent();
    if (g_failures == 0) std::printf("ALL PASS\n");
    else std::printf("FAILURES: %d\n", g_failures);
    return g_failures == 0 ? 0 : 1;
}
