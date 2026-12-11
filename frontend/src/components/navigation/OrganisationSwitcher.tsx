"use client";

import { Check, ChevronsUpDown, Plus } from "lucide-react";
import Link from "next/link";
import { useEffect, useRef, useState } from "react";
import { useRouter } from "next/navigation";
import { useQueryClient } from "@tanstack/react-query";

import { authApi } from "@/features/auth/api";
import { useSession } from "@/features/auth/useSession";
import { getErrorMessage } from "@/lib/api/error";

interface OrganizationSwitcherProps {
  collapsed?: boolean;
}

export function OrganizationSwitcher({
  collapsed = false,
}: OrganizationSwitcherProps) {
  const router = useRouter();
  const queryClient = useQueryClient();
  const { organizations, activeOrganizationId } = useSession();
  const [open, setOpen] = useState(false);
  const [busyId, setBusyId] = useState<number | null>(null);
  const [error, setError] = useState<string | null>(null);
  const containerRef = useRef<HTMLDivElement>(null);

  useEffect(() => {
    if (!open) return;
    const close = (event: MouseEvent) => {
      if (!containerRef.current?.contains(event.target as Node)) setOpen(false);
    };
    document.addEventListener("mousedown", close);
    return () => document.removeEventListener("mousedown", close);
  }, [open]);

  const active = organizations.find(
    (o) => o.organizationId === activeOrganizationId,
  );

  async function switchTo(id: number, slug: string) {
    if (busyId !== null || id === activeOrganizationId) {
      setOpen(false);
      return;
    }
    setBusyId(id);
    setError(null);
    try {
      await authApi.selectOrganization(id);
      // Cached data belongs to the previous tenant: drop it before navigating.
      queryClient.clear();
      setOpen(false);
      router.push(`/${slug}/overview`);
    } catch (err) {
      setError(getErrorMessage(err, "Unable to switch organization."));
    } finally {
      setBusyId(null);
    }
  }

  return (
    <div className="relative" ref={containerRef}>
      <button
        type="button"
        onClick={() => setOpen((value) => !value)}
        aria-expanded={open}
        aria-haspopup="menu"
        className={`flex w-full items-center gap-3 rounded-xl border border-white/[0.06] bg-white/[0.025] p-2.5 text-left transition-colors hover:bg-white/[0.05] ${
          collapsed ? "justify-center" : ""
        }`}
      >
        <div className="flex h-8 w-8 shrink-0 items-center justify-center rounded-lg bg-[var(--primary)] text-xs font-bold text-white">
          {(active?.organizationName ?? "W").charAt(0).toUpperCase()}
        </div>

        {!collapsed && (
          <>
            <div className="min-w-0 flex-1">
              <p className="truncate text-sm font-semibold">
                {active?.organizationName ?? "Select organization"}
              </p>
              <p className="mt-0.5 truncate text-[10px] uppercase tracking-wider text-[var(--muted-foreground)]">
                {active?.role?.replace("ORG_", "").toLowerCase()}
              </p>
            </div>
            <ChevronsUpDown size={15} className="text-[var(--muted-foreground)]" />
          </>
        )}
      </button>

      {open && !collapsed && (
        <div
          role="menu"
          className="absolute left-0 right-0 top-[calc(100%+8px)] z-50 overflow-hidden rounded-2xl border border-white/[0.08] bg-[#111419] p-2 shadow-2xl"
        >
          <p className="px-2 py-2 text-[10px] font-semibold uppercase tracking-[0.15em] text-[var(--muted-foreground)]">
            Your organizations
          </p>

          {error && (
            <p role="alert" className="px-2.5 pb-2 text-xs text-rose-300">
              {error}
            </p>
          )}

          {organizations.map((organization) => (
            <button
              type="button"
              role="menuitem"
              key={organization.organizationId}
              onClick={() =>
                switchTo(organization.organizationId, organization.organizationSlug)
              }
              disabled={busyId !== null}
              className="flex w-full items-center gap-3 rounded-xl px-2.5 py-2.5 text-left hover:bg-white/[0.05] disabled:opacity-60"
            >
              <div className="flex h-8 w-8 items-center justify-center rounded-lg bg-white/[0.06] text-xs font-semibold">
                {organization.organizationName.charAt(0).toUpperCase()}
              </div>
              <div className="min-w-0 flex-1">
                <p className="truncate text-sm">{organization.organizationName}</p>
              </div>
              {organization.organizationId === activeOrganizationId && (
                <Check size={15} className="text-[var(--primary)]" />
              )}
            </button>
          ))}

          <div className="my-1 border-t border-white/[0.06]" />

          <Link
            href="/auth/create-organization"
            className="flex w-full items-center gap-2 rounded-xl px-2.5 py-2.5 text-sm text-[var(--muted)] hover:bg-white/[0.05] hover:text-white"
          >
            <Plus size={15} />
            Create organization
          </Link>
        </div>
      )}
    </div>
  );
}
