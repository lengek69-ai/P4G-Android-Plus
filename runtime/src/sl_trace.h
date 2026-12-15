// Phase 9B.1 diagnostic-only bounded Social Link thread trace.
//
// Observation only: records the guest thread id, the host thread id, a site
// code, the hooked entry PC, the guest return PC and a tick. It never reads or
// writes Social Link memory, saves or game state. It is compiled in only when
// the CMake option NX_SL_TRACE=1 is set; in every other build the functions
// below are no-ops, the state is Disabled and no hook is installed.
#pragma once

#include <cstdint>
#include <string>

#include <nx/module.h>

namespace nx::sl_trace {

// True only when the tracer is ACTIVE: every mandatory hook is installed.
bool available();

// Installs the mandatory trace hooks in the main module. Call after
// load_modules() and before any guest code runs. Idempotent and safe against
// concurrent calls. Refuses and enters Disabled when the build ID is not the
// verified P4G main build or a site is outside the main text. If a hook
// function fails, the state becomes Failed: no event is recorded, export is
// rejected, and already-installed hooks pass through to their original
// function (the runtime has no unhook).
void install(const ModuleInfo& main_info, const std::string& build_id);

// Writes the committed trace slots to data_root()/sl_thread_trace.txt.
// Accepted only in Active. Writes a temporary file first and replaces the
// final file with rename(); a failed export never truncates an earlier file.
// Returns the number of committed events written, or -1 on error or wrong state.
long export_file();

// Full path of the trace file (data_root()/sl_thread_trace.txt). Empty in a
// stub build.
std::string export_path();

}  // namespace nx::sl_trace
