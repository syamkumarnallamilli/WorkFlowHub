"use client";

import { useEffect } from "react";
import { useRouter } from "next/navigation";

import { AppShell } from "@/components/layout/AppShell";
import { useRequireSession } from "@/features/auth/useSession";

/**
 * The workspace chrome (sidebar, top bar) only exists for a signed-in user
 * who has selected an organization. Public and onboarding routes render
 * without it.
 */
export default function WorkspaceLayout({
  children,
}: {
  children: React.ReactNode;
}) {
  const router = useRouter();
  const state = useRequireSession();

  const needsOrganization =
    state.status === "authenticated" && state.activeOrganizationId === null;

  useEffect(() => {
    if (needsOrganization) {
      router.replace("/organizations");
    }
  }, [needsOrganization, router]);

  if (state.status !== "authenticated" || needsOrganization) {
    return (
      <div
        className="flex min-h-screen items-center justify-center text-sm text-[var(--muted)]"
        role="status"
        aria-live="polite"
      >
        Loading your workspace…
      </div>
    );
  }

  return <AppShell>{children}</AppShell>;
}
