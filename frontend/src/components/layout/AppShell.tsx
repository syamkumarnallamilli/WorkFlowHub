"use client";

import { useEffect, useState } from "react";

import { CommandPalette } from "@/components/navigation/CommandPalette";
import { Sidebar } from "./SideBar";
import { Topbar } from "./TopBar";
import { MobileDrawer } from "./MobileDrawer";

interface AppShellProps {
  children: React.ReactNode;
}

export function AppShell({
  children,
}: AppShellProps) {
  const [sidebarCollapsed, setSidebarCollapsed] =
    useState(false);

  const [commandOpen, setCommandOpen] =
    useState(false);

  const [mobileMenuOpen, setMobileMenuOpen] =
    useState(false);

  useEffect(() => {
    const handleKeyDown = (event: KeyboardEvent) => {
      if (
        (event.metaKey || event.ctrlKey) &&
        event.key.toLowerCase() === "k"
      ) {
        event.preventDefault();
        setCommandOpen(true);
      }

      if (event.key === "Escape") {
        setCommandOpen(false);
      }
    };

    window.addEventListener(
      "keydown",
      handleKeyDown,
    );

    return () =>
      window.removeEventListener(
        "keydown",
        handleKeyDown,
      );
  }, []);

  return (
    <div className="flex min-h-screen bg-[var(--background)]">
      <Sidebar
        collapsed={sidebarCollapsed}
        onToggle={() =>
          setSidebarCollapsed(
            (value) => !value,
          )
        }
      />

      <div className="flex min-w-0 flex-1 flex-col">
        <Topbar
          onMenuClick={() =>
            setMobileMenuOpen(true)
          }
          onCommandClick={() =>
            setCommandOpen(true)
          }
        />

        <main className="min-w-0 flex-1">
          {children}
        </main>
      </div>

      <CommandPalette
        open={commandOpen}
        onClose={() => setCommandOpen(false)}
      />

      {mobileMenuOpen && (
        <div className="fixed inset-0 z-[90] lg:hidden">
          <button
            className="absolute inset-0 bg-black/60 backdrop-blur-sm"
            onClick={() =>
              setMobileMenuOpen(false)
            }
            aria-label="Close navigation"
          />

          <div className="relative h-full w-[280px] border-r border-white/[0.08] bg-[#0b0d10]">
            <div className="flex h-16 items-center border-b border-white/[0.06] px-4">
              <div className="flex h-9 w-9 items-center justify-center rounded-xl bg-[var(--primary)] text-sm font-bold">
                W
              </div>

              <span className="ml-3 text-sm font-semibold">
                WorkFlowHub
              </span>
            </div>

            <nav className="p-3">
              {/*
                Mobile navigation will be extracted into
                a dedicated MobileDrawer component once
                we add more mobile-specific behavior.
              */}
                          <MobileDrawer
  open={mobileMenuOpen}
  onClose={() => setMobileMenuOpen(false)}
/>

              <p className="mb-2 px-2 text-[9px] font-semibold uppercase tracking-[0.18em] text-[var(--muted-foreground)]">
                Workspace
              </p>
            </nav>
          </div>
        </div>
      )}
    </div>
  );
}