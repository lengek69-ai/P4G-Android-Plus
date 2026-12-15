// Phase 9B.1: state machine and append-once event buffer for the diagnostic
// Social Link thread trace. Independent of the runtime so the same code can be
// tested on the host with synthetic events (tests/sl_trace_core_test.cpp).
//
// States:
//   Compiled    compiled in (NX_SL_TRACE=1), install not started
//   Installing  mandatory hook installation in progress
//   Active      every mandatory hook installed; record and export allowed
//   Failed      at least one mandatory hook failed; no record, no export
//   Disabled    stub build (NX_SL_TRACE=0) or install refused (wrong build ID,
//               bad base or site outside the main text)
//
// No transition leaves Active except Disabled. begin_install() is a
// compare-and-swap, so concurrent calls run the install at most once.
#pragma once

#include <atomic>
#include <cstdint>

namespace nx::sl_trace {

enum class TraceState : uint8_t {
    Compiled = 0,
    Installing = 1,
    Active = 2,
    Failed = 3,
    Disabled = 4,
};

// 48 bytes. seq is 1-based (0 means "not committed"). All fields are written
// before committed_seq is published with release ordering.
struct TraceEvent {
    uint64_t seq;
    uint64_t tick;
    uint64_t guest_tid;  // nx::self_thread()->id; 0 when no guest thread is bound
    int64_t host_tid;    // plat::current_thread_id() (gettid)
    uint32_t site;       // event code (site table)
    uint32_t module_pc;  // module-relative main VA of the hooked entry
    uint32_t return_pc;  // module-relative main VA of the guest LR at entry; 0 when outside main text
    uint32_t reserved;   // padding, always 0
};
static_assert(sizeof(TraceEvent) == 48, "TraceEvent must be 48 bytes");
static_assert(alignof(TraceEvent) == 8, "TraceEvent must be 8-byte aligned");

template <uint32_t Capacity>
class TraceCore {
public:
    static_assert(Capacity > 0, "Capacity must be > 0");

    struct Slot {
        TraceEvent event;
        std::atomic<uint64_t> committed_seq{0};
    };
    static_assert(sizeof(Slot) == 56, "TraceSlot must be 56 bytes");
    static_assert(alignof(Slot) == 8, "TraceSlot must be 8-byte aligned");

    // The hook path uses only these atomics. Clang/GCC on AArch64 and x86-64
    // report 1/2/4/8-byte atomics as always lock-free; the build fails if a
    // target would use a library fallback (which can take a lock).
    static_assert(std::atomic<uint64_t>::is_always_lock_free,
                  "TraceCore requires lock-free 64-bit atomics");
    static_assert(std::atomic<bool>::is_always_lock_free,
                  "TraceCore requires lock-free bool atomics");
    static_assert(std::atomic<uint8_t>::is_always_lock_free,
                  "TraceCore requires lock-free 8-bit atomics");

    struct Summary {
        uint64_t reserved;    // reservations at snapshot start (may exceed Capacity)
        uint64_t limit;       // min(reserved, Capacity)
        uint64_t committed;   // slots in [0, limit) whose commit marker was observed
        uint64_t incomplete;  // limit - committed (reserved, not committed at export time)
        uint64_t dropped;     // reservations rejected at capacity (read after the scan)
        bool overflow;        // a reservation was rejected
    };

    TraceState state() const {
        return static_cast<TraceState>(state_.load(std::memory_order_acquire));
    }
    bool active() const { return state() == TraceState::Active; }

    // Compiled -> Installing. Returns false in every other state, so a second
    // or concurrent call does nothing.
    bool begin_install() {
        uint8_t expected = static_cast<uint8_t>(TraceState::Compiled);
        if (!state_.compare_exchange_strong(expected, static_cast<uint8_t>(TraceState::Installing),
                                            std::memory_order_acq_rel, std::memory_order_acquire))
            return false;
        clear();
        return true;
    }

    // Installing -> Active (ok) or Failed (!ok). Returns false if the state is
    // not Installing.
    bool finish_install(bool ok) {
        uint8_t expected = static_cast<uint8_t>(TraceState::Installing);
        return state_.compare_exchange_strong(expected,
                                              static_cast<uint8_t>(ok ? TraceState::Active : TraceState::Failed),
                                              std::memory_order_acq_rel, std::memory_order_acquire);
    }

    // Any state -> Disabled.
    void disable() { state_.store(static_cast<uint8_t>(TraceState::Disabled), std::memory_order_release); }

    // Records one event only in Active. Returns false when not Active or when
    // the buffer is full (dropped).
    bool record(uint32_t site, uint32_t module_pc, uint32_t return_pc, uint64_t guest_tid,
                int64_t host_tid, uint64_t tick) {
        if (state_.load(std::memory_order_acquire) != static_cast<uint8_t>(TraceState::Active)) return false;
        const uint64_t idx = reserved_.fetch_add(1, std::memory_order_relaxed);
        if (idx >= Capacity) {
            dropped_.fetch_add(1, std::memory_order_relaxed);
            overflow_.store(true, std::memory_order_release);
            return false;
        }
        // seq is 1-based and at most Capacity, so it cannot overflow uint64_t.
        const uint64_t seq = idx + 1;
        Slot& slot = slots_[idx];
        slot.event.seq = seq;
        slot.event.tick = tick;
        slot.event.guest_tid = guest_tid;
        slot.event.host_tid = host_tid;
        slot.event.site = site;
        slot.event.module_pc = module_pc;
        slot.event.return_pc = return_pc;
        slot.event.reserved = 0;
        slot.committed_seq.store(seq, std::memory_order_release);
        return true;
    }

    // Snapshot of the reserved range at call time. Calls fn(const TraceEvent&)
    // for every slot whose commit marker is observed; never reads a slot whose
    // marker is not observed. Safe while writers are active and safe to repeat.
    template <typename Fn>
    Summary for_each_committed(Fn&& fn) const {
        Summary s{};
        s.reserved = reserved_.load(std::memory_order_acquire);
        s.limit = s.reserved < Capacity ? s.reserved : Capacity;
        for (uint64_t i = 0; i < s.limit; i++) {
            const uint64_t c = slots_[i].committed_seq.load(std::memory_order_acquire);
            if (c == 0 || c != i + 1) {
                s.incomplete++;
                continue;
            }
            fn(slots_[i].event);
            s.committed++;
        }
        s.dropped = dropped_.load(std::memory_order_acquire);
        s.overflow = overflow_.load(std::memory_order_acquire);
        return s;
    }

    // Test helper: back to Compiled with an empty buffer. Not used by the runtime.
    void reset_for_test() {
        state_.store(static_cast<uint8_t>(TraceState::Compiled), std::memory_order_release);
        clear();
    }

private:
    void clear() {
        for (auto& s : slots_) s.committed_seq.store(0, std::memory_order_relaxed);
        reserved_.store(0, std::memory_order_relaxed);
        dropped_.store(0, std::memory_order_relaxed);
        overflow_.store(false, std::memory_order_relaxed);
    }

    alignas(64) std::atomic<uint8_t> state_{static_cast<uint8_t>(TraceState::Compiled)};
    std::atomic<uint64_t> reserved_{0};
    std::atomic<uint64_t> dropped_{0};
    std::atomic<bool> overflow_{false};
    Slot slots_[Capacity];
};

}  // namespace nx::sl_trace
