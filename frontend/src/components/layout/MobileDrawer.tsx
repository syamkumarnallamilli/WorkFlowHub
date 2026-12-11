"use client";

import { X } from "lucide-react";
import {
  primaryNavigation,
  secondaryNavigation,
} from "@/config/navigation";
import { NavItem } from "@/components/navigation/NavItems";
import { OrganizationSwitcher } from "../navigation/OrganisationSwitcher";


interface MobileDrawerProps {
  open: boolean;
  onClose: () => void;
}

export function MobileDrawer({
  open,
  onClose,
}: MobileDrawerProps) {
  if (!open) {
    return null;
  }

  return (
    <div className="fixed inset-0 z-[90] lg:hidden">
      <button
        className="absolute inset-0 bg-black/60 backdrop-blur-sm"
        onClick={onClose}
        aria-label="Close navigation"
      />

      <aside className="relative flex h-full w-[280px] flex-col border-r border-white/[0.08] bg-[#0b0d10] shadow-2xl">
        <div className="flex h-16 items-center justify-between border-b border-white/[0.06] px-4">
          <div className="flex items-center gap-3">
            <div className="flex h-9 w-9 items-center justify-center rounded-xl bg-[var(--primary)] text-sm font-bold">
              W
            </div>

            <span className="text-sm font-semibold">
              WorkFlowHub
            </span>
          </div>

          <button
            onClick={onClose}
            className="flex h-8 w-8 items-center justify-center rounded-lg text-[var(--muted)] hover:bg-white/[0.05] hover:text-white"
            aria-label="Close navigation"
          >
            <X size={17} />
          </button>
        </div>

        <div className="p-3">
          <OrganizationSwitcher />
        </div>

        <nav className="flex-1 overflow-y-auto px-3">
          <p className="mb-2 px-2 text-[9px] font-semibold uppercase tracking-[0.18em] text-[var(--muted-foreground)]">
            Workspace
          </p>

          <div className="space-y-1">
            {primaryNavigation.map((item) => (
              <NavItem
                key={item.href}
                item={item}
                onClick={onClose}
              />
            ))}
          </div>

          <div className="my-4 border-t border-white/[0.06]" />

          <p className="mb-2 px-2 text-[9px] font-semibold uppercase tracking-[0.18em] text-[var(--muted-foreground)]">
            System
          </p>

          <div className="space-y-1">
            {secondaryNavigation.map((item) => (
              <NavItem
                key={item.href}
                item={item}
                onClick={onClose}
              />
            ))}
          </div>
        </nav>
      </aside>
    </div>
  );
}