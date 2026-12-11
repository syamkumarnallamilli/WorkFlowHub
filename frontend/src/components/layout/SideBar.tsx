"use client";

import { PanelLeftClose, PanelLeftOpen } from "lucide-react";
import { primaryNavigation, secondaryNavigation } from "@/config/navigation";
import { NavItem } from "@/components/navigation/NavItems";

import { Button } from "@/components/ui/Button";
import { OrganizationSwitcher } from "../navigation/OrganisationSwitcher";

interface SidebarProps {
  collapsed: boolean;
  onToggle: () => void;
}

export function Sidebar({
  collapsed,
  onToggle,
}: SidebarProps) {
  return (
    <aside
      className={`
        hidden h-screen shrink-0 flex-col
        border-r border-white/[0.06]
        bg-[#0b0d10]
        transition-[width] duration-300
        lg:flex
        ${collapsed ? "w-[76px]" : "w-[248px]"}
      `}
    >
      <div
        className={`flex h-16 items-center border-b border-white/[0.06] ${
          collapsed
            ? "justify-center px-3"
            : "px-4"
        }`}
      >
        {collapsed ? (
          <div className="flex h-9 w-9 items-center justify-center rounded-xl bg-[var(--primary)] text-sm font-bold text-white shadow-[0_0_25px_rgba(124,140,255,0.18)]">
            W
          </div>
        ) : (
          <div className="flex items-center gap-3">
            <div className="flex h-9 w-9 items-center justify-center rounded-xl bg-[var(--primary)] text-sm font-bold text-white shadow-[0_0_25px_rgba(124,140,255,0.18)]">
              W
            </div>

            <div>
              <p className="text-sm font-semibold tracking-tight">
                WorkFlowHub
              </p>

              <p className="text-[9px] uppercase tracking-[0.18em] text-[var(--muted-foreground)]">
                Command Center
              </p>
            </div>
          </div>
        )}
      </div>

      <div
        className={`px-3 py-4 ${
          collapsed ? "px-2" : ""
        }`}
      >
        <OrganizationSwitcher
          collapsed={collapsed}
        />
      </div>

      <nav
        className={`flex-1 overflow-y-auto px-3 ${
          collapsed ? "px-2" : ""
        }`}
      >
        {!collapsed && (
          <p className="mb-2 px-2 text-[9px] font-semibold uppercase tracking-[0.18em] text-[var(--muted-foreground)]">
            Workspace
          </p>
        )}

        <div className="space-y-1">
          {primaryNavigation.map((item) => (
            <NavItem
              key={item.href}
              item={item}
              collapsed={collapsed}
            />
          ))}
        </div>

        <div className="my-4 border-t border-white/[0.06]" />

        {!collapsed && (
          <p className="mb-2 px-2 text-[9px] font-semibold uppercase tracking-[0.18em] text-[var(--muted-foreground)]">
            System
          </p>
        )}

        <div className="space-y-1">
          {secondaryNavigation.map((item) => (
            <NavItem
              key={item.href}
              item={item}
              collapsed={collapsed}
            />
          ))}
        </div>
      </nav>

      <div
        className={`border-t border-white/[0.06] p-3 ${
          collapsed ? "p-2" : ""
        }`}
      >
        <Button
          variant="ghost"
          size="sm"
          onClick={onToggle}
          className={`w-full ${
            collapsed
              ? "justify-center px-0"
              : "justify-start"
          }`}
          aria-label={
            collapsed
              ? "Expand sidebar"
              : "Collapse sidebar"
          }
        >
          {collapsed ? (
            <PanelLeftOpen size={16} />
          ) : (
            <>
              <PanelLeftClose size={16} />
              <span>Collapse sidebar</span>
            </>
          )}
        </Button>
      </div>
    </aside>
  );
}