"use client";

import { ChevronDown, LogOut } from "lucide-react";
import { useEffect, useRef, useState } from "react";
import Link from "next/link";
import { useParams, useRouter } from "next/navigation";
import { useQueryClient } from "@tanstack/react-query";

import { Avatar } from "@/components/ui/Avatar";
import { authApi } from "@/features/auth/api";
import { useSession } from "@/features/auth/useSession";

const ROLE_LABELS: Record<string, string> = {
  ORG_ADMIN: "Administrator",
  MANAGER: "Manager",
  MEMBER: "Member",
};

export function UserMenu() {
  const router = useRouter();
  const { organizationSlug } = useParams<{ organizationSlug?: string }>();
  const queryClient = useQueryClient();
  const { user, organizations, activeOrganizationId } = useSession();
  const [open, setOpen] = useState(false);
  const containerRef = useRef<HTMLDivElement>(null);

  useEffect(() => {
    if (!open) return;
    const close = (event: MouseEvent) => {
      if (!containerRef.current?.contains(event.target as Node)) setOpen(false);
    };
    document.addEventListener("mousedown", close);
    return () => document.removeEventListener("mousedown", close);
  }, [open]);

  if (!user) return null;

  const name = [user.firstName, user.lastName].filter(Boolean).join(" ");
  const role = organizations.find(
    (o) => o.organizationId === activeOrganizationId,
  )?.role;

  async function signOut() {
    await authApi.logout();
    queryClient.clear();
    router.replace("/auth/login");
  }

  return (
    <div className="relative" ref={containerRef}>
      <button
        type="button"
        onClick={() => setOpen((value) => !value)}
        aria-expanded={open}
        aria-haspopup="menu"
        className="flex items-center gap-2 rounded-xl p-1.5 transition-colors hover:bg-white/[0.05]"
      >
        <Avatar name={name} size="sm" />

        <div className="hidden text-left lg:block">
          <p className="text-xs font-medium">{name}</p>
          {role && (
            <p className="text-[10px] text-[var(--muted-foreground)]">
              {ROLE_LABELS[role] ?? role}
            </p>
          )}
        </div>

        <ChevronDown
          size={14}
          className="hidden text-[var(--muted-foreground)] sm:block"
        />
      </button>

      {open && (
        <div
          role="menu"
          className="absolute right-0 top-[calc(100%+8px)] z-50 w-56 rounded-2xl border border-white/[0.08] bg-[#111419] p-2 shadow-2xl"
        >
          <div className="border-b border-white/[0.06] px-3 py-3">
            <p className="text-sm font-medium">{name}</p>
            <p className="mt-0.5 truncate text-xs text-[var(--muted-foreground)]">
              {user.email}
            </p>
          </div>

          {organizationSlug && (
            <Link
              href={`/${organizationSlug}/settings/profile`}
              role="menuitem"
              onClick={() => setOpen(false)}
              className="mt-1 flex w-full items-center gap-3 rounded-xl px-3 py-2.5 text-sm text-[var(--muted)] hover:bg-white/[0.05] hover:text-white"
            >
              My profile
            </Link>
          )}

          <button
            type="button"
            role="menuitem"
            onClick={signOut}
            className="mt-1 flex w-full items-center gap-3 rounded-xl px-3 py-2.5 text-sm text-rose-300 hover:bg-rose-400/10"
          >
            <LogOut size={15} />
            Sign out
          </button>
        </div>
      )}
    </div>
  );
}
