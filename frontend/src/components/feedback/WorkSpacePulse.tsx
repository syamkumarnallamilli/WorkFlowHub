"use client";

import { Activity, CheckCircle2, ChevronDown } from "lucide-react";
import { useState } from "react";

export function WorkspacePulse() {
  const [open, setOpen] = useState(false);

  return (
    <div className="relative">
      <button
        onClick={() => setOpen((value) => !value)}
        className="flex items-center gap-2 rounded-xl px-3 py-2 text-xs text-[var(--muted)] transition-colors hover:bg-white/[0.05] hover:text-white"
      >
        <span className="relative flex h-2 w-2">
          <span className="absolute inline-flex h-full w-full animate-ping rounded-full bg-emerald-400 opacity-50" />
          <span className="relative inline-flex h-2 w-2 rounded-full bg-emerald-400" />
        </span>

        <span className="hidden sm:inline">
          Workspace healthy
        </span>

        <ChevronDown size={14} />
      </button>

      {open && (
        <div className="absolute right-0 top-[calc(100%+8px)] z-50 w-80 overflow-hidden rounded-2xl border border-white/[0.08] bg-[#111419] shadow-2xl">
          <div className="border-b border-white/[0.06] p-4">
            <div className="flex items-center gap-3">
              <div className="flex h-9 w-9 items-center justify-center rounded-xl bg-emerald-400/10">
                <CheckCircle2
                  size={18}
                  className="text-emerald-300"
                />
              </div>

              <div>
                <p className="text-sm font-medium">
                  Workspace healthy
                </p>

                <p className="text-xs text-[var(--muted-foreground)]">
                  Everything is operating normally
                </p>
              </div>
            </div>
          </div>

          <div className="grid grid-cols-2 gap-px bg-white/[0.05]">
            <div className="bg-[#111419] p-4">
              <p className="text-[10px] uppercase tracking-wider text-[var(--muted-foreground)]">
                Active users
              </p>

              <p className="mt-1 text-lg font-semibold">
                24
              </p>
            </div>

            <div className="bg-[#111419] p-4">
              <p className="text-[10px] uppercase tracking-wider text-[var(--muted-foreground)]">
                Open tasks
              </p>

              <p className="mt-1 text-lg font-semibold">
                47
              </p>
            </div>
          </div>

          <div className="flex items-center gap-2 px-4 py-3 text-xs text-[var(--muted)]">
            <Activity size={14} />
            Updated moments ago
          </div>
        </div>
      )}
    </div>
  );
}