"use client";

import { useState } from "react";
import Link from "next/link";
import { useParams, useRouter } from "next/navigation";
import { useQuery } from "@tanstack/react-query";
import { Plus, UsersRound } from "lucide-react";

import { Badge } from "@/components/ui/Badge";
import { Button } from "@/components/ui/Button";
import { Skeleton } from "@/components/ui/Skeleton";
import { Surface } from "@/components/ui/Surface";
import { PageContainer } from "@/components/layout/PageContainer";
import { PageHeader } from "@/components/layout/PageHeader";
import { EmptyState } from "@/components/data-display/EmptyState";
import { ErrorState } from "@/components/data-display/ErrorState";
import { usePermissions } from "@/features/auth/usePermissions";
import { teamApi } from "@/features/teams/api";
import { CreateTeamDialog } from "@/features/teams/components/CreateTeamDialog";
import { getErrorMessage } from "@/lib/api/error";

export default function TeamsPage() {
  const router = useRouter();
  const { organizationSlug } = useParams<{ organizationSlug: string }>();
  const { organizationId, canManage } = usePermissions();
  const [createOpen, setCreateOpen] = useState(false);

  const teams = useQuery({
    queryKey: ["teams", organizationId],
    queryFn: ({ signal }) => teamApi.list(signal),
    enabled: organizationId !== null,
  });

  return (
    <PageContainer>
      <PageHeader
        eyebrow="People"
        title="Teams"
        description="Groups of people who work together."
        actions={
          canManage ? (
            <Button onClick={() => setCreateOpen(true)}>
              <Plus size={16} />
              New team
            </Button>
          ) : null
        }
      />

      {teams.isPending && (
        <div className="grid gap-4 sm:grid-cols-2 xl:grid-cols-3" aria-busy="true" aria-label="Loading teams">
          {[0, 1, 2].map((i) => (
            <Skeleton key={i} className="h-32 w-full" />
          ))}
        </div>
      )}

      {teams.isError && (
        <ErrorState
          title="Could not load teams"
          description={getErrorMessage(teams.error)}
          action={
            <Button variant="secondary" size="sm" onClick={() => teams.refetch()}>
              Try again
            </Button>
          }
        />
      )}

      {teams.isSuccess && teams.data.length === 0 && (
        <Surface>
          <EmptyState
            icon={<UsersRound size={20} />}
            title="No teams yet"
            description={canManage ? "Create a team to group people." : "No teams have been created."}
            action={
              canManage ? (
                <Button size="sm" onClick={() => setCreateOpen(true)}>
                  Create team
                </Button>
              ) : undefined
            }
          />
        </Surface>
      )}

      {teams.isSuccess && teams.data.length > 0 && (
        <ul className="grid gap-4 sm:grid-cols-2 xl:grid-cols-3">
          {teams.data.map((team) => (
            <li key={team.id} className="min-w-0">
              <Link
                href={`/${organizationSlug}/teams/${team.id}`}
                className="block h-full min-w-0 rounded-2xl focus:outline-none focus-visible:ring-2 focus-visible:ring-[var(--primary)]/50"
              >
                <Surface className="h-full min-w-0 p-5 transition hover:bg-white/[0.03]">
                  <div className="flex items-start justify-between gap-3">
                    <div className="min-w-0">
                      <p className="truncate font-medium">{team.name}</p>
                      <p className="mt-0.5 font-mono text-[11px] text-[var(--muted-foreground)]">{team.key}</p>
                    </div>
                    <Badge variant={team.status === "ACTIVE" ? "success" : "warning"}>
                      {team.status.toLowerCase()}
                    </Badge>
                  </div>
                  {team.description && (
                    <p className="mt-3 line-clamp-2 text-sm text-[var(--muted)]">{team.description}</p>
                  )}
                </Surface>
              </Link>
            </li>
          ))}
        </ul>
      )}

      <CreateTeamDialog
        open={createOpen}
        onClose={() => setCreateOpen(false)}
        onCreated={(team) => router.push(`/${organizationSlug}/teams/${team.id}`)}
      />
    </PageContainer>
  );
}
