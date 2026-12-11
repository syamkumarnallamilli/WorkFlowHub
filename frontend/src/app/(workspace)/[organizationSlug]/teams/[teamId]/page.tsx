"use client";

import { useState } from "react";
import Link from "next/link";
import { useParams } from "next/navigation";
import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import { ArrowLeft } from "lucide-react";

import { Avatar } from "@/components/ui/Avatar";
import { Badge } from "@/components/ui/Badge";
import { Button } from "@/components/ui/Button";
import { Skeleton } from "@/components/ui/Skeleton";
import { Surface } from "@/components/ui/Surface";
import { ConfirmDialog } from "@/components/ui/ConfirmDialog";
import { PageContainer } from "@/components/layout/PageContainer";
import { PageHeader } from "@/components/layout/PageHeader";
import { ErrorState } from "@/components/data-display/ErrorState";
import { usePermissions } from "@/features/auth/usePermissions";
import { fullName, memberApi } from "@/features/members/api";
import { AddPersonForm } from "@/features/members/components/AddPersonForm";
import { teamApi, type TeamMember } from "@/features/teams/api";
import { ApiError, getErrorMessage } from "@/lib/api/error";

export default function TeamDetailPage() {
  const queryClient = useQueryClient();
  const { organizationSlug, teamId } = useParams<{ organizationSlug: string; teamId: string }>();
  const id = Number(teamId);
  const { organizationId, canManage } = usePermissions();
  const [removing, setRemoving] = useState<TeamMember | null>(null);
  const [deactivateOpen, setDeactivateOpen] = useState(false);

  const team = useQuery({
    queryKey: ["team", organizationId, id],
    queryFn: ({ signal }) => teamApi.get(id, signal),
    enabled: Number.isFinite(id) && organizationId !== null,
    retry: (count, error) => !(error instanceof ApiError && [403, 404].includes(error.status)) && count < 2,
  });

  const members = useQuery({
    queryKey: ["team-members", id],
    queryFn: ({ signal }) => teamApi.members(id, signal),
    enabled: team.isSuccess,
  });

  const orgMembers = useQuery({
    queryKey: ["members", organizationId],
    queryFn: ({ signal }) => memberApi.list(organizationId as number, signal),
    enabled: canManage && organizationId !== null,
  });

  const refresh = () => {
    void queryClient.invalidateQueries({ queryKey: ["team-members", id] });
    void queryClient.invalidateQueries({ queryKey: ["team", organizationId, id] });
    void queryClient.invalidateQueries({ queryKey: ["teams"] });
  };

  const add = useMutation({
    mutationFn: (userId: number) => teamApi.addMember(id, userId),
    onSuccess: refresh,
  });
  const remove = useMutation({
    mutationFn: (member: TeamMember) => teamApi.removeMember(id, member.userId),
    onSuccess: () => {
      setRemoving(null);
      refresh();
    },
  });
  const toggle = useMutation({
    mutationFn: (active: boolean) => teamApi.setActive(id, active),
    onSuccess: () => {
      setDeactivateOpen(false);
      refresh();
    },
  });

  const back = (
    <Link
      href={`/${organizationSlug}/teams`}
      className="mb-4 inline-flex items-center gap-1.5 text-xs text-[var(--muted)] hover:text-white"
    >
      <ArrowLeft size={14} />
      All teams
    </Link>
  );

  if (team.isPending) {
    return (
      <PageContainer>
        {back}
        <Skeleton className="mb-6 h-16 w-2/3" />
        <Skeleton className="h-48 w-full" />
      </PageContainer>
    );
  }

  if (team.isError) {
    const notFound = team.error instanceof ApiError && [403, 404].includes(team.error.status);
    return (
      <PageContainer>
        {back}
        <ErrorState
          title={notFound ? "Team not found" : "Could not load this team"}
          description={notFound ? "It may not exist in this organization." : getErrorMessage(team.error)}
          action={
            notFound ? undefined : (
              <Button variant="secondary" size="sm" onClick={() => team.refetch()}>
                Try again
              </Button>
            )
          }
        />
      </PageContainer>
    );
  }

  const data = team.data;
  const active = data.status === "ACTIVE";
  const currentIds = new Set((members.data ?? []).map((m) => m.userId));
  const candidates = (orgMembers.data ?? []).filter((m) => m.status === "ACTIVE" && !currentIds.has(m.userId));

  return (
    <PageContainer>
      {back}

      <PageHeader
        eyebrow={data.key}
        title={data.name}
        description={data.description ?? undefined}
        actions={
          canManage ? (
            active ? (
              <Button variant="secondary" onClick={() => setDeactivateOpen(true)}>
                Deactivate
              </Button>
            ) : (
              <Button variant="secondary" disabled={toggle.isPending} onClick={() => toggle.mutate(true)}>
                Activate
              </Button>
            )
          ) : null
        }
      />

      <div className="mb-6">
        <Badge variant={active ? "success" : "warning"}>{data.status.toLowerCase()}</Badge>
      </div>

      <Surface className="overflow-hidden">
        <div className="border-b border-white/[0.06] px-4 py-3 text-sm font-semibold sm:px-5">
          Members {members.isSuccess ? `(${members.data.length})` : ""}
        </div>

        {canManage && active && (
          <div className="border-b border-white/[0.06] p-4 sm:p-5">
            <AddPersonForm
              label="Add a person"
              candidates={candidates}
              busy={add.isPending}
              error={add.isError ? getErrorMessage(add.error) : null}
              onAdd={(userId) => add.mutate(userId)}
            />
          </div>
        )}

        {members.isPending && <Skeleton className="m-5 h-12" />}

        {members.isError && (
          <p role="alert" className="p-5 text-sm text-[var(--danger)]">
            {getErrorMessage(members.error)}
          </p>
        )}

        {members.isSuccess && members.data.length === 0 && (
          <p className="p-5 text-sm text-[var(--muted)]">This team has no members yet.</p>
        )}

        {members.isSuccess && (
          <ul className="divide-y divide-white/[0.06]">
            {members.data.map((member) => (
              <li key={member.teamMemberId} className="flex items-center gap-3 px-4 py-3.5 sm:px-5">
                <Avatar name={fullName(member)} size="sm" />
                <div className="min-w-0 flex-1">
                  <p className="truncate text-sm font-medium">{fullName(member)}</p>
                  <p className="truncate text-xs text-[var(--muted-foreground)]">{member.email}</p>
                </div>
                {canManage && (
                  <Button variant="ghost" size="sm" onClick={() => setRemoving(member)}>
                    Remove
                  </Button>
                )}
              </li>
            ))}
          </ul>
        )}
      </Surface>

      <ConfirmDialog
        open={removing !== null}
        title="Remove from team?"
        description={`${removing ? fullName(removing) : ""} will leave this team. Their project memberships are not affected.`}
        confirmLabel="Remove"
        busy={remove.isPending}
        error={remove.isError ? getErrorMessage(remove.error) : null}
        onConfirm={() => removing && remove.mutate(removing)}
        onClose={() => {
          remove.reset();
          setRemoving(null);
        }}
      />

      <ConfirmDialog
        open={deactivateOpen}
        title="Deactivate team?"
        description="An inactive team cannot be added to projects or receive new members."
        confirmLabel="Deactivate"
        busy={toggle.isPending}
        error={toggle.isError ? getErrorMessage(toggle.error) : null}
        onConfirm={() => toggle.mutate(false)}
        onClose={() => {
          toggle.reset();
          setDeactivateOpen(false);
        }}
      />
    </PageContainer>
  );
}
