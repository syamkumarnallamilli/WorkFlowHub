"use client";

import { useState } from "react";
import Link from "next/link";
import { useParams } from "next/navigation";
import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import { UserPlus, Users } from "lucide-react";

import { Avatar } from "@/components/ui/Avatar";
import { Badge } from "@/components/ui/Badge";
import { Button } from "@/components/ui/Button";
import { Skeleton } from "@/components/ui/Skeleton";
import { Surface } from "@/components/ui/Surface";
import { ConfirmDialog } from "@/components/ui/ConfirmDialog";
import { PageContainer } from "@/components/layout/PageContainer";
import { PageHeader } from "@/components/layout/PageHeader";
import { EmptyState } from "@/components/data-display/EmptyState";
import { ErrorState } from "@/components/data-display/ErrorState";
import { usePermissions } from "@/features/auth/usePermissions";
import { fullName, memberApi, type Invitation, type OrganizationMember } from "@/features/members/api";
import { InviteDialog } from "@/features/members/components/InviteDialog";
import { getErrorMessage } from "@/lib/api/error";

const ROLE_LABELS = { ORG_ADMIN: "Administrator", MANAGER: "Manager", MEMBER: "Member" } as const;

export default function MembersPage() {
  const queryClient = useQueryClient();
  const { organizationSlug } = useParams<{ organizationSlug: string }>();
  const { organizationId, isAdmin, userId: currentUserId } = usePermissions();
  const [removingMember, setRemovingMember] = useState<OrganizationMember | null>(null);
  const [roleError, setRoleError] = useState<string | null>(null);
  const [inviteOpen, setInviteOpen] = useState(false);
  const [revoking, setRevoking] = useState<Invitation | null>(null);

  const members = useQuery({
    queryKey: ["members", organizationId],
    queryFn: ({ signal }) => memberApi.list(organizationId as number, signal),
    enabled: organizationId !== null,
  });

  const invitations = useQuery({
    queryKey: ["invitations", organizationId],
    queryFn: ({ signal }) => memberApi.invitations(organizationId as number, signal),
    enabled: organizationId !== null && isAdmin,
  });

  const revoke = useMutation({
    mutationFn: (invitation: Invitation) =>
      memberApi.revokeInvitation(organizationId as number, invitation.id),
    onSuccess: () => {
      setRevoking(null);
      void queryClient.invalidateQueries({ queryKey: ["invitations", organizationId] });
    },
  });

  const changeRole = useMutation({
    mutationFn: (v: { userId: number; role: OrganizationMember["role"] }) =>
      memberApi.changeRole(organizationId as number, v.userId, v.role),
    onMutate: () => setRoleError(null),
    onError: (error) => setRoleError(getErrorMessage(error)),
    onSettled: () => queryClient.invalidateQueries({ queryKey: ["members", organizationId] }),
  });

  const removeMember = useMutation({
    mutationFn: (member: OrganizationMember) =>
      memberApi.remove(organizationId as number, member.userId),
    onSuccess: () => {
      setRemovingMember(null);
      void queryClient.invalidateQueries({ queryKey: ["members", organizationId] });
    },
  });

  const pending = (invitations.data ?? []).filter((i) => i.status === "PENDING");

  return (
    <PageContainer>
      <PageHeader
        eyebrow="People"
        title="Members"
        description="Everyone who belongs to this organization."
        actions={
          isAdmin ? (
            <Button onClick={() => setInviteOpen(true)}>
              <UserPlus size={16} />
              Invite person
            </Button>
          ) : null
        }
      />

      <Surface className="overflow-hidden">
        {members.isPending && (
          <div className="space-y-3 p-5" aria-busy="true" aria-label="Loading members">
            <Skeleton className="h-12 w-full" />
            <Skeleton className="h-12 w-full" />
          </div>
        )}

        {members.isError && (
          <ErrorState
            title="Could not load members"
            description={getErrorMessage(members.error)}
            action={
              <Button variant="secondary" size="sm" onClick={() => members.refetch()}>
                Try again
              </Button>
            }
          />
        )}

        {members.isSuccess && members.data.length === 0 && (
          <EmptyState icon={<Users size={20} />} title="No members" description="Invite people to get started." />
        )}

        {roleError && (
          <p role="alert" className="border-b border-white/[0.06] px-5 py-3 text-sm text-[var(--danger)]">
            {roleError}
          </p>
        )}

        {members.isSuccess && members.data.length > 0 && (
          <ul className="divide-y divide-white/[0.06]">
            {members.data.map((member) => (
              <li key={member.userId} className="flex flex-wrap items-center gap-x-3 gap-y-2 px-4 py-3.5 sm:flex-nowrap sm:px-5">
                <Avatar name={fullName(member)} size="sm" />
                <div className="min-w-0 basis-[calc(100%-3rem)] sm:basis-auto sm:flex-1">
                  <Link
                    href={`/${organizationSlug}/members/${member.userId}`}
                    className="block truncate text-sm font-medium hover:text-[var(--primary)]"
                  >
                    {fullName(member)}
                  </Link>
                  <p className="truncate text-xs text-[var(--muted-foreground)]">{member.email}</p>
                </div>

                {isAdmin && member.status === "ACTIVE" ? (
                  <label>
                    <span className="sr-only">Role of {fullName(member)}</span>
                    <select
                      value={member.role}
                      disabled={changeRole.isPending}
                      onChange={(e) =>
                        changeRole.mutate({
                          userId: member.userId,
                          role: e.target.value as OrganizationMember["role"],
                        })
                      }
                      className="h-9 rounded-lg border border-[var(--border)] bg-[var(--surface-elevated)] px-2 text-xs"
                    >
                      <option value="MEMBER">Member</option>
                      <option value="MANAGER">Manager</option>
                      <option value="ORG_ADMIN">Administrator</option>
                    </select>
                  </label>
                ) : (
                  <Badge variant={member.role === "ORG_ADMIN" ? "info" : "default"}>
                    {ROLE_LABELS[member.role]}
                  </Badge>
                )}

                <Badge variant={member.status === "ACTIVE" ? "success" : "warning"}>
                  {member.status.toLowerCase()}
                </Badge>

                {isAdmin && member.userId !== currentUserId && member.status !== "REMOVED" && (
                  <Button variant="ghost" size="sm" onClick={() => setRemovingMember(member)}>
                    Remove
                  </Button>
                )}
              </li>
            ))}
          </ul>
        )}
      </Surface>

      {isAdmin && (
        <Surface className="mt-6 overflow-hidden">
          <div className="border-b border-white/[0.06] px-4 py-3 text-sm font-semibold sm:px-5">
            Pending invitations
          </div>

          {invitations.isError && (
            <p role="alert" className="p-5 text-sm text-[var(--danger)]">
              {getErrorMessage(invitations.error)}
            </p>
          )}

          {invitations.isSuccess && pending.length === 0 && (
            <p className="p-5 text-sm text-[var(--muted)]">No pending invitations.</p>
          )}

          <ul className="divide-y divide-white/[0.06]">
            {pending.map((invitation) => (
              <li key={invitation.id} className="flex flex-wrap items-center gap-x-3 gap-y-2 px-4 py-3.5 sm:flex-nowrap sm:px-5">
                <div className="min-w-0 flex-1">
                  <p className="truncate text-sm">{invitation.email}</p>
                  <p className="text-xs text-[var(--muted-foreground)]">
                    {ROLE_LABELS[invitation.role]} · expires{" "}
                    {new Date(invitation.expiresAt).toLocaleDateString()}
                  </p>
                </div>
                <Button variant="ghost" size="sm" onClick={() => setRevoking(invitation)}>
                  Revoke
                </Button>
              </li>
            ))}
          </ul>
        </Surface>
      )}

      {organizationId !== null && (
        <InviteDialog
          organizationId={organizationId}
          open={inviteOpen}
          onClose={() => setInviteOpen(false)}
        />
      )}

      <ConfirmDialog
        open={removingMember !== null}
        title="Remove from organization?"
        description={`${removingMember ? fullName(removingMember) : ""} will lose access to this organization. Their tasks stay assigned until you reassign them.`}
        confirmLabel="Remove"
        busy={removeMember.isPending}
        error={removeMember.isError ? getErrorMessage(removeMember.error) : null}
        onConfirm={() => removingMember && removeMember.mutate(removingMember)}
        onClose={() => {
          removeMember.reset();
          setRemovingMember(null);
        }}
      />

      <ConfirmDialog
        open={revoking !== null}
        title="Revoke invitation?"
        description={`The link sent to ${revoking?.email ?? ""} will stop working.`}
        confirmLabel="Revoke"
        busy={revoke.isPending}
        error={revoke.isError ? getErrorMessage(revoke.error) : null}
        onConfirm={() => revoking && revoke.mutate(revoking)}
        onClose={() => {
          revoke.reset();
          setRevoking(null);
        }}
      />
    </PageContainer>
  );
}
