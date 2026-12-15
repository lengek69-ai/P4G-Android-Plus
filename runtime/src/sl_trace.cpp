// Phase 9B.1 diagnostic-only bounded Social Link thread trace (see sl_trace.h).
//
// The trace uses the existing nce::hook() facility (hook_function): each hooked
// entry branches to a stub that saves the guest registers into the thread's CPU
// and calls the hook as an HLE function on the same guest thread. The hook
// records the event when the state is Active, then calls the original function
// through call(c, original) (the trampoline returned by hook_function), exactly
// once, in every state. Guest behavior is unchanged.
//
// The hook ABI is proved in TRACE_HOOK_SEMANTICS.md: HleFn is void(CPU&) and
// c.x[30] holds the guest's return address (LR) at the hooked entry.
#include "sl_trace.h"

#include <cstdint>
#include <cstdio>
#include <cstring>
#include <fstream>
#include <string>

#include <nx/cpu.h>
#include <nx/runtime.h>

#include "kernel.h"
#include "nce/nce.h"
#include "platform.h"
#include "sl_trace_core.h"

namespace nx::sl_trace {

#if NX_SL_TRACE

namespace {

constexpr const char* kBuildId = "C433D980688380A642C086072F620928DF7D6320";
constexpr const char* kRuntimeCommit = "54b96e139952622d2dd6559b3794dbcf11a9d5b0";
constexpr uint32_t kCapacity = 8192;

struct SiteDef {
    uint32_t site;
    uint32_t va;  // module-relative main VA
    const char* name;
};

// Mandatory sites. The host address is main_info.base + va. Each one is a
// verified function entry with a non-PC-relative first instruction (see
// TRACE_HOOK_SITE_VERIFICATION.md and SOCIAL_LINK_TRACE_COVERAGE_MATRIX.md).
// Sites 1..6 are from Phase 9B; sites 7..10 are the Phase 9B.1 writer coverage
// additions (containing function entries of the current-link, key-rewrite and
// accumulator paths, whose own leaf entries are PC-relative and not hookable).
constexpr SiteDef kSites[10] = {
    {1, 0x001D140u, "vm_wrapper"},
    {2, 0x011C150u, "rank_points_writer"},
    {3, 0x011AA70u, "reset_writer"},
    {4, 0x0275A30u, "reset_function"},
    {5, 0x0274300u, "copy_helper"},
    {6, 0x01F7AD0u, "save_load_handler"},
    {7, 0x012C940u, "curlink_set_handler"},
    {8, 0x011C4C0u, "key_rewrite_writer"},
    {9, 0x012D310u, "acc_add_handler"},
    {10, 0x012D340u, "acc_clear_handler"},
};
constexpr uint32_t kSiteCount = sizeof(kSites) / sizeof(kSites[0]);

TraceCore<kCapacity> g_core;
uint64_t g_originals[kSiteCount] = {};
std::string g_build_id;
uint64_t g_main_base = 0;
uint64_t g_text_begin = 0;
uint64_t g_text_end = 0;
bool g_paths_set = false;

// Records one event, then runs the original function exactly once.
template <int I>
void hook_cb(CPU& c) {
    if (g_core.active()) {
        const uint64_t lr = c.x[30];
        uint32_t return_pc = 0;
        if (g_paths_set && lr >= g_text_begin && lr < g_text_end && (lr - g_main_base) <= 0xFFFFFFFFull)
            return_pc = uint32_t(lr - g_main_base);
        KThread* t = self_thread();
        g_core.record(kSites[I].site, kSites[I].va, return_pc, t ? t->id : 0,
                      plat::current_thread_id(), nce::tick());
    }
    const uint64_t orig = g_originals[I];
    if (orig) call(c, orig);
}

const HleFn kHookFns[kSiteCount] = {
    &hook_cb<0>, &hook_cb<1>, &hook_cb<2>, &hook_cb<3>, &hook_cb<4>,
    &hook_cb<5>, &hook_cb<6>, &hook_cb<7>, &hook_cb<8>, &hook_cb<9>,
};

}  // namespace

bool available() { return g_core.active(); }

std::string export_path() { return plat::data_root() + "/sl_thread_trace.txt"; }

void install(const ModuleInfo& main_info, const std::string& build_id) {
    // Idempotent and concurrent-safe: only one caller moves Compiled -> Installing.
    if (!g_core.begin_install()) return;
    if (build_id.rfind(kBuildId, 0) != 0) {
        log("sl_trace: disabled: unsupported main build %s", build_id.c_str());
        g_core.disable();
        return;
    }
    if (main_info.base == 0) {
        log("sl_trace: disabled: main base is 0");
        g_core.disable();
        return;
    }
    const uint64_t text_begin = main_info.base + main_info.text;
    const uint64_t text_end = text_begin + main_info.text_size;
    for (uint32_t i = 0; i < kSiteCount; i++) {
        const uint64_t addr = main_info.base + kSites[i].va;
        if (addr < text_begin || addr >= text_end) {
            log("sl_trace: disabled: site %s (0x%x) is outside the main text", kSites[i].name, kSites[i].va);
            g_core.disable();
            return;
        }
    }
    g_build_id = build_id;
    g_main_base = main_info.base;
    g_text_begin = text_begin;
    g_text_end = text_end;
    bool ok = true;
    uint32_t installed = 0;
    for (uint32_t i = 0; i < kSiteCount && ok; i++) {
        const uint64_t addr = main_info.base + kSites[i].va;
        const uint64_t orig = hook_function(addr, kHookFns[i]);
        g_originals[i] = orig;
        if (!orig) {
            log("sl_trace: hook at %s (0x%llx) failed", kSites[i].name, (unsigned long long)addr);
            ok = false;
        } else {
            installed++;
        }
    }
    if (!ok) {
        // No rollback exists in nce::hook(). The hooks installed before the
        // failure stay as transparent pass-through hooks: state is Failed,
        // active() is false, nothing is recorded, export is rejected, and each
        // installed callback still calls its original trampoline exactly once.
        g_core.finish_install(false);
        log("sl_trace: FAILED: %u of %u hooks installed; trace inactive, pass-through only", installed,
            kSiteCount);
        return;
    }
    g_core.finish_install(true);
    g_paths_set = true;
    log("sl_trace: ACTIVE: %u hooks installed (main base 0x%llx, capacity %u)", kSiteCount,
        (unsigned long long)main_info.base, kCapacity);
}

long export_file() {
    if (!g_core.active()) return -1;
    uint64_t site_counts[kSiteCount] = {};
    std::string rows;
    rows.reserve(size_t(kCapacity) * 80u);
    char line[192];
    const TraceCore<kCapacity>::Summary s = g_core.for_each_committed([&](const TraceEvent& e) {
        int n = std::snprintf(line, sizeof(line), "%llu,%llu,%u,0x%x,0x%x,%llu,%lld\n",
                              (unsigned long long)e.seq, (unsigned long long)e.tick, e.site,
                              e.module_pc, e.return_pc, (unsigned long long)e.guest_tid,
                              (long long)e.host_tid);
        if (n > 0) rows.append(line, size_t(n));
        for (uint32_t k = 0; k < kSiteCount; k++)
            if (kSites[k].site == e.site) site_counts[k]++;
    });
    const std::string final_path = export_path();
    const std::string tmp_path = final_path + ".tmp";
    {
        std::ofstream out(tmp_path, std::ios::binary | std::ios::trunc);
        if (!out) return -1;
        out << "# P4G Social Link thread trace (Phase 9B.1, diagnostic only)\n";
        out << "# build_id=" << g_build_id << "\n";
        out << "# runtime_commit=" << kRuntimeCommit << "\n";
        out << "# main_base=0x" << std::hex << g_main_base << std::dec << "\n";
        out << "# capacity=" << kCapacity << "\n";
        out << "# sites=";
        for (uint32_t k = 0; k < kSiteCount; k++) {
            if (k) out << ";";
            out << kSites[k].site << ":" << kSites[k].name << "@0x" << std::hex << kSites[k].va << std::dec;
        }
        out << "\n";
        out << "# reserved=" << s.reserved << "\n";
        out << "# committed=" << s.committed << "\n";
        out << "# incomplete=" << s.incomplete << "\n";
        out << "# dropped=" << s.dropped << "\n";
        out << "# overflow=" << (s.overflow ? 1 : 0) << "\n";
        out << "# site_counts=";
        for (uint32_t k = 0; k < kSiteCount; k++) {
            if (k) out << ";";
            out << kSites[k].site << ":" << site_counts[k];
        }
        out << "\n";
        out << "# note=guest_tid is the primary identity; host_tid is supporting evidence; ids are valid only within one session\n";
        out << "# note=return_pc is the guest LR (module-relative main VA) at the hooked entry; 0 when outside main text\n";
        out << "seq,tick,site,module_pc,return_pc,guest_tid,host_tid\n";
        out << rows;
        out.flush();
        if (!out) {
            out.close();
            std::remove(tmp_path.c_str());
            return -1;
        }
    }
    if (std::rename(tmp_path.c_str(), final_path.c_str()) != 0) {
        std::remove(tmp_path.c_str());
        return -1;
    }
    return long(s.committed);
}

#else  // !NX_SL_TRACE

bool available() { return false; }
std::string export_path() { return std::string(); }
void install(const ModuleInfo&, const std::string&) {}
long export_file() { return -1; }

#endif  // NX_SL_TRACE

}  // namespace nx::sl_trace
