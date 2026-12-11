"use client";

import { useState } from "react";
import Link from "next/link";
import { useRouter } from "next/navigation";
import { useQuery } from "@tanstack/react-query";
import { Building2, ChevronRight, Plus } from "lucide-react";

import { AuthCard } from "@/components/forms/AuthCard";
import { FormAlert } from "@/components/forms/FormAlert";
import { Button } from "@/components/ui/Button";
import { Skeleton } from "@/components/ui/Skeleton";
import { ErrorState } from "@/components/data-display/ErrorState";
import { authApi } from "@/features/auth/api";
import { useRequireSession } from "@/features/auth/useSession";
import { organizationApi } from "@/features/organizations/api";
import { getErrorMessage } from "@/lib/api/error";

export default function OrganizationsPage() {
  const router = useRouter();
  const sessionState = useRequireSession();
  const [selectingId, setSelectingId] = useState<number | null>(null);
  const [selectError, setSelectError] = useState<string | null>(null);

  const organizations = useQuery({
    queryKey: ["organizations", sessionState.user?.id],
    queryFn: ({ signal }) => organizationApi.list(signal),
    enabled: sessionState.status === "authenticated",
  });

  async function enter(id: number, slug: string) {
    if (selectingId !== null) return;

    setSelectingId(id);
    setSelectError(null);

    try {
      await authApi.selectOrganization(id);
      router.push(`/${slug}/overview`);
    } catch (err) {
      setSelectError(getErrorMessage(err, "Unable to open this organization."));
      setSelectingId(null);
    }
  }

  async function signOut() {
    await authApi.logout();
    router.replace("/auth/login");
  }

  return (
    <AuthCard
      title="Choose an organization"
      description="Each organization keeps its own people, teams, projects and tasks."
      footer={
        <button
          type="button"
          onClick={signOut}
          className="text-[var(--muted)] hover:text-[var(--foreground)] hover:underline"
        >
          Sign out
        </button>
      }
    >
      {selectError && (
        <div className="mb-4">
          <FormAlert>{selectError}</FormAlert>
        </div>
      )}

      {(sessionState.status === "unknown" || organizations.isPending) && (
        <div className="space-y-3" aria-busy="true" aria-label="Loading organizations">
          <Skeleton className="h-16 w-full" />
          <Skeleton className="h-16 w-full" />
        </div>
      )}

      {organizations.isError && (
        <ErrorState
          title="Could not load your organizations"
          description={getErrorMessage(organizations.error)}
          action={
            <Button variant="secondary" onClick={() => organizations.refetch()}>
              Try again
            </Button>
          }
        />
      )}

      {organizations.isSuccess && organizations.data.length === 0 && (
        <div className="py-6 text-center">
          <div className="mx-auto mb-4 flex h-12 w-12 items-center justify-center rounded-2xl border border-[var(--border)] bg-[var(--surface-elevated)]">
            <Building2 size={20} />
          </div>
          <p className="text-sm font-medium">You are not in an organization yet</p>
          <p className="mx-auto mt-2 max-w-xs text-xs leading-5 text-[var(--muted)]">
            Create one, or ask an administrator to invite you by email.
          </p>
        </div>
      )}

      {organizations.isSuccess && organizations.data.length > 0 && (
        <ul className="space-y-3">
          {organizations.data.map((org) => (
            <li key={org.id}>
              <button
                type="button"
                onClick={() => enter(org.id, org.slug)}
                disabled={selectingId !== null}
                className="flex w-full items-center gap-3 rounded-xl border border-[var(--border)] bg-[var(--surface-elevated)] px-4 py-3 text-left transition hover:bg-[var(--surface-hover)] focus:outline-none focus:ring-2 focus:ring-[var(--primary)]/40 disabled:opacity-60"
              >
                <span className="flex h-10 w-10 shrink-0 items-center justify-center rounded-xl bg-[var(--primary)]/15 text-[var(--primary)]">
                  <Building2 size={18} />
                </span>
                <span className="min-w-0 flex-1">
                  <span className="block truncate text-sm font-medium">{org.name}</span>
                  <span className="block truncate text-xs text-[var(--muted)]">
                    {org.role ?? "Member"}
                    {org.city ? ` · ${org.city}` : ""}
                  </span>
                </span>
                {selectingId === org.id ? (
                  <span className="text-xs text-[var(--muted)]">Opening…</span>
                ) : (
                  <ChevronRight size={16} className="text-[var(--muted)]" />
                )}
              </button>
            </li>
          ))}
        </ul>
      )}

      {organizations.isSuccess && (
        <div className="mt-5">
          <Link href="/auth/create-organization">
            <Button variant="secondary" className="w-full">
              <Plus size={16} /> Create an organization
            </Button>
          </Link>
        </div>
      )}
    </AuthCard>
  );
}
