"use client";

import {
  Command,
  Search,
} from "lucide-react";
import { NotificationBell } from "@/features/notifications/NotificationBell";
import { UserMenu } from "@/components/navigation/UserMenu";

interface TopbarProps {
  onMenuClick: () => void;
  onCommandClick: () => void;
}

export function Topbar({
  onMenuClick,
  onCommandClick,
}: TopbarProps) {
  return (
    <header className="sticky top-0 z-30 flex h-16 items-center justify-between border-b border-white/[0.06] bg-[#08090b]/85 px-4 backdrop-blur-xl lg:px-6">
      <div className="flex items-center gap-3">
        <button
          onClick={onMenuClick}
          className="flex h-9 w-9 items-center justify-center rounded-xl text-[var(--muted)] hover:bg-white/[0.05] hover:text-white lg:hidden"
          aria-label="Open navigation"
        >
          <Command size={17} />
        </button>

        <button
          onClick={onCommandClick}
          className="hidden h-9 items-center gap-2 rounded-xl border border-white/[0.06] bg-white/[0.025] px-3 text-xs text-[var(--muted)] transition-colors hover:bg-white/[0.05] sm:flex"
        >
          <Search size={14} />

          <span>
            Search anything...
          </span>

          <kbd className="ml-8 rounded-md border border-white/[0.08] bg-white/[0.04] px-1.5 py-0.5 font-mono text-[9px]">
            ⌘ K
          </kbd>
        </button>
      </div>

      <div className="flex items-center gap-1">
        <NotificationBell />
        <UserMenu />
      </div>
    </header>
  );
}