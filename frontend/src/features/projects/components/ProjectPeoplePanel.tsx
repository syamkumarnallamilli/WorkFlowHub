"use client";

import { useState } from "react";
import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";

import { Avatar } from "@/components/ui/Avatar";
import { Button } from "@/components/ui/Button";
import { Skeleton } from "@/components/ui/Skeleton";
import { Surface } from "@/components/ui/Surface";
import { ConfirmDialog } from "@/components/ui/ConfirmDialog";
import { SelectField } from "@/components/forms/SelectField";
import { fullName, memberApi } from "@/features/members/api";
import { AddPersonForm } from "@/features/members/components/AddPersonForm";
import { teamApi } from "@/features/teams/api";
import { getErrorMessage } from "@/lib/api/error";
import {
  projectRelationsApi,
  type ProjectMember,
  type ProjectTeam,
} from "../api";

interface ProjectPeoplePanelProps {
  projectId: number;
  organizationId: number;
  canManage: boolean;
  members: ProjectMember[];
  membersLoading: boolean;
  membersError: unknown;
}

export function ProjectPeoplePanel({
  projectId,
  organizationId,
  canManage,
  members,
  membersLoading,
  membersError,
}: ProjectPeoplePanelProps) {
  const queryClient = useQueryClient();
  const [removingMember, setRemovingMember] = useState<ProjectMember | null>(null);
  const [removingTeam, setRemovingTeam] = useState<ProjectTeam | null>(null);
  const [teamToAdd, setTeamToAdd] = useState("");

  const projectTeams = useQuery({
    queryKey: ["project-teams", projectId],
    queryFn: ({ signal }) => projectRelationsApi.teams(projectId, signal),
  });

  const orgMembers = useQuery({
    queryKey: ["members", organizationId],
    queryFn: ({ signal }) => memberApi.list(organizationId, signal),
    enabled: canManage,
  });

  const allTeams = useQuery({
    queryKey: ["teams", organizationId],
    queryFn: ({ signal }) => teamApi.list(signal),
    enabled: canManage,
  });

  const refreshMembers = () =>
    queryClient.invalidateQueries({ queryKey: ["project-members", projectId] });
  const refreshTeams = () =>
    queryClient.invalidateQueries({ queryKey: ["project-teams", projectId] });

  const addMember = useMutation({
    mutationFn: (userId: number) => projectRelationsApi.addMember(projectId, userId),
    onSuccess: refreshMembers,
  });
  const removeMember = useMutation({
    mutationFn: (m: ProjectMember) => projectRelationsApi.removeMember(projectId, m.userId),
    onSuccess: () => {
      setRemovingMember(null);
      void refreshMembers();
      // Tasks assigned to the removed person keep their assignee: refresh the list.
      void queryClient.invalidateQueries({ queryKey: ["tasks", projectId] });
    },
  });
  const addTeam = useMutation({
    mutationFn: (teamId: number) => projectRelationsApi.addTeam(projectId, teamId),
    onSuccess: () => {
      setTeamToAdd("");
      void refreshTeams();
    },
  });
  const removeTeam = useMutation({
    mutationFn: (t: ProjectTeam) => projectRelationsApi.removeTeam(projectId, t.teamId),
    onSuccess: () => {
      setRemovingTeam(null);
      void refreshTeams();
    },
  });

  const memberIds = new Set(members.map((m) => m.userId));
  const memberCandidates = (orgMembers.data ?? []).filter(
    (m) => m.status === "ACTIVE" && !memberIds.has(m.userId),
  );
  const teamIds = new Set((projectTeams.data ?? []).map((t) => t.teamId));
  const teamCandidates = (allTeams.data ?? []).filter(
    (t) => t.status === "ACTIVE" && !teamIds.has(t.id),
  );

  return (
    <div className="grid gap-6 lg:grid-cols-2">
      <Surface className="overflow-hidden">
        <div className="border-b border-white/[0.06] px-4 py-3 text-sm font-semibold sm:px-5">
          Project members ({members.length})
        </div>
        <p className="px-4 pt-3 text-xs text-[var(--muted)] sm:px-5">
          Only project members can be assigned tasks.
        </p>

        {canManage && (
          <div className="p-4 sm:p-5">
            <AddPersonForm
              label="Add a member"
              candidates={memberCandidates}
              busy={addMember.isPending}
              error={addMember.isError ? getErrorMessage(addMember.error) : null}
              onAdd={(userId) => addMember.mutate(userId)}
            />
          </div>
        )}

        {membersLoading && <Skeleton className="m-5 h-12" />}
        {membersError ? (
          <p role="alert" className="p-5 text-sm text-[var(--danger)]">{getErrorMessage(membersError)}</p>
        ) : null}
        {!membersLoading && !membersError && members.length === 0 && (
          <p className="px-5 pb-5 text-sm text-[var(--muted)]">No members yet.</p>
        )}

        <ul className="divide-y divide-white/[0.06]">
          {members.map((member) => (
            <li key={member.projectMemberId} className="flex items-center gap-3 px-4 py-3 sm:px-5">
              <Avatar name={fullName(member)} size="sm" />
              <div className="min-w-0 flex-1">
                <p className="truncate text-sm font-medium">{fullName(member)}</p>
                <p className="truncate text-xs text-[var(--muted-foreground)]">{member.email}</p>
              </div>
              {canManage && (
                <Button variant="ghost" size="sm" onClick={() => setRemovingMember(member)}>
                  Remove
                </Button>
              )}
            </li>
          ))}
        </ul>
      </Surface>

      <Surface className="overflow-hidden">
        <div className="border-b border-white/[0.06] px-4 py-3 text-sm font-semibold sm:px-5">
          Participating teams ({projectTeams.data?.length ?? 0})
        </div>
        <p className="px-4 pt-3 text-xs text-[var(--muted)] sm:px-5">
          Adding a team does not add its people to the project.
        </p>

        {canManage && (
          <form
            className="flex flex-col gap-3 p-4 sm:flex-row sm:items-end sm:p-5"
            onSubmit={(event) => {
              event.preventDefault();
              if (teamToAdd && !addTeam.isPending) addTeam.mutate(Number(teamToAdd));
            }}
          >
            <div className="min-w-0 flex-1">
              <SelectField
                label="Add a team"
                value={teamToAdd}
                onChange={(e) => setTeamToAdd(e.target.value)}
                placeholder={teamCandidates.length ? "Select a team…" : "No active teams available"}
                error={addTeam.isError ? getErrorMessage(addTeam.error) : undefined}
                options={teamCandidates.map((t) => ({ value: String(t.id), label: `${t.name} (${t.key})` }))}
              />
            </div>
            <Button type="submit" disabled={!teamToAdd || addTeam.isPending}>
              {addTeam.isPending ? "Adding…" : "Add"}
            </Button>
          </form>
        )}

        {projectTeams.isPending && <Skeleton className="m-5 h-12" />}
        {projectTeams.isError && (
          <p role="alert" className="p-5 text-sm text-[var(--danger)]">{getErrorMessage(projectTeams.error)}</p>
        )}
        {projectTeams.isSuccess && projectTeams.data.length === 0 && (
          <p className="px-5 pb-5 text-sm text-[var(--muted)]">No teams yet.</p>
        )}

        <ul className="divide-y divide-white/[0.06]">
          {(projectTeams.data ?? []).map((team) => (
            <li key={team.projectTeamId} className="flex items-center gap-3 px-4 py-3 sm:px-5">
              <div className="min-w-0 flex-1">
                <p className="truncate text-sm font-medium">{team.teamName}</p>
                <p className="font-mono text-[11px] text-[var(--muted-foreground)]">{team.teamKey}</p>
              </div>
              {canManage && (
                <Button variant="ghost" size="sm" onClick={() => setRemovingTeam(team)}>
                  Remove
                </Button>
              )}
            </li>
          ))}
        </ul>
      </Surface>

      <ConfirmDialog
        open={removingMember !== null}
        title="Remove from project?"
        description={`${removingMember ? fullName(removingMember) : ""} will lose access to this project. Tasks assigned to them stay assigned until you reassign them.`}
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
        open={removingTeam !== null}
        title="Remove team from project?"
        description="The team's people stay project members if they were added individually."
        confirmLabel="Remove"
        busy={removeTeam.isPending}
        error={removeTeam.isError ? getErrorMessage(removeTeam.error) : null}
        onConfirm={() => removingTeam && removeTeam.mutate(removingTeam)}
        onClose={() => {
          removeTeam.reset();
          setRemovingTeam(null);
        }}
      />
    </div>
  );
}
