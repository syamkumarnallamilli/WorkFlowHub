"use client";

import {
  ArrowRight,
  Command,
  FolderKanban,
  Search,
  Users,
} from "lucide-react";

interface CommandPaletteProps {
  open: boolean;
  onClose: () => void;
}

const commands = [
  {
    label: "Go to Projects",
    icon: FolderKanban,
  },
  {
    label: "Search members",
    icon: Users,
  },
];

export function CommandPalette({
  open,
  onClose,
}: CommandPaletteProps) {
  if (!open) {
    return null;
  }

  return (
    <div
      className="fixed inset-0 z-[100] flex items-start justify-center bg-black/60 px-4 pt-[12vh] backdrop-blur-sm"
      onClick={onClose}
    >
      <div
        className="w-full max-w-xl overflow-hidden rounded-2xl border border-white/[0.1] bg-[#111419] shadow-[0_30px_100px_rgba(0,0,0,0.55)]"
        onClick={(event) =>
          event.stopPropagation()
        }
      >
        <div className="flex items-center gap-3 border-b border-white/[0.06] px-4">
          <Search
            size={18}
            className="text-[var(--muted-foreground)]"
          />

          <input
            autoFocus
            placeholder="Search projects, tasks, people..."
            className="h-14 flex-1 bg-transparent text-sm outline-none placeholder:text-[var(--muted-foreground)]"
          />

          <kbd className="rounded-md border border-white/[0.08] px-2 py-1 font-mono text-[10px] text-[var(--muted-foreground)]">
            ESC
          </kbd>
        </div>

        <div className="p-2">
          <p className="px-3 py-2 text-[9px] font-semibold uppercase tracking-[0.18em] text-[var(--muted-foreground)]">
            Quick actions
          </p>

          {commands.map((item) => {
            const Icon = item.icon;

            return (
              <button
                key={item.label}
                className="flex w-full items-center gap-3 rounded-xl px-3 py-3 text-left text-sm text-[var(--muted)] hover:bg-white/[0.05] hover:text-white"
              >
                <Icon size={16} />

                <span className="flex-1">
                  {item.label}
                </span>

                <ArrowRight size={14} />
              </button>
            );
          })}
        </div>

        <div className="flex items-center gap-2 border-t border-white/[0.06] px-4 py-3 text-[10px] text-[var(--muted-foreground)]">
          <Command size={12} />
          Search and navigate your workspace
        </div>
      </div>
    </div>
  );
}