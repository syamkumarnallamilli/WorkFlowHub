"use client";

import { useState } from "react";
import Link from "next/link";
import { useParams } from "next/navigation";
import { useQuery } from "@tanstack/react-query";
import { ArrowLeft, Plus } from "lucide-react";

import { Button } from "@/components/ui/Button";
import { Surface } from "@/components/ui/Surface";
import { Skeleton } from "@/components/ui/Skeleton";
import { PageContainer } from "@/components/layout/PageContainer";
import { PageHeader } from "@/components/layout/PageHeader";
import { ErrorState } from "@/components/data-display/ErrorState";
import { ApiError, getErrorMessage } from "@/lib/api/error";
import { useSession } from "@/features/auth/useSession";
import { projectApi, projectRelationsApi } from "@/features/projects/api";
import { ProjectPeoplePanel } from "@/features/projects/components/ProjectPeoplePanel";
import { ProjectStatusBadge } from "@/features/projects/components/ProjectStatusBadge";
import { TaskList } from "@/features/tasks/components/TaskList";
import { CreateTaskDialog } from "@/features/tasks/components/CreateTaskDialog";

const formatDate = (value: string | null) =>
  value ? new Date(value).toLocaleDateString() : "—";

export default function ProjectDetailPage() {
  const { organizationSlug, projectId } = useParams<{
    organizationSlug: string;
    projectId: string;
  }>();
  const id = Number(projectId);

  const { user, organizations, activeOrganizationId } = useSession();
  const role = organizations.find(
    (o) => o.organizationId === activeOrganizationId,
  )?.role;
  const privileged = role === "ORG_ADMIN" || role === "MANAGER";

  const [createOpen, setCreateOpen] = useState(false);

  const projectMembers = useQuery({
    queryKey: ["project-members", id],
    queryFn: ({ signal }) => projectRelationsApi.members(id, signal),
    enabled: Number.isFinite(id) && activeOrganizationId !== null,
  });

  const project = useQuery({
    queryKey: ["project", activeOrganizationId, id],
    queryFn: ({ signal }) => projectApi.get(id, signal),
    enabled: Number.isFinite(id) && activeOrganizationId !== null,
    retry: (count, error) =>
      !(error instanceof ApiError && [403, 404].includes(error.status)) && count < 2,
  });

  const back = (
    <Link
      href={`/${organizationSlug}/projects`}
      className="mb-4 inline-flex items-center gap-1.5 text-xs text-[var(--muted)] hover:text-white"
    >
      <ArrowLeft size={14} />
      All projects
    </Link>
  );

  if (project.isPending) {
    return (
      <PageContainer>
        {back}
        <Skeleton className="mb-6 h-16 w-2/3" />
        <Skeleton className="h-64 w-full" />
      </PageContainer>
    );
  }

  if (project.isError) {
    const status = project.error instanceof ApiError ? project.error.status : 0;
    return (
      <PageContainer>
        {back}
        <ErrorState
          title={
            status === 404 || status === 403
              ? "Project not found"
              : "Could not load this project"
          }
          description={
            status === 404 || status === 403
              ? "It may not exist, or you may not be a member of it."
              : getErrorMessage(project.error)
          }
          action={
            status === 404 || status === 403 ? undefined : (
              <Button variant="secondary" size="sm" onClick={() => project.refetch()}>
                Try again
              </Button>
            )
          }
        />
      </PageContainer>
    );
  }

  const data = project.data;

  return (
    <PageContainer>
      {back}

      <PageHeader
        eyebrow="Project"
        title={data.name}
        description={data.description ?? undefined}
        actions={
          privileged ? (
            <Button onClick={() => setCreateOpen(true)}>
              <Plus size={16} />
              New task
            </Button>
          ) : null
        }
      />

      <div className="mb-6 flex flex-wrap items-center gap-x-6 gap-y-2 text-xs text-[var(--muted)]">
        <ProjectStatusBadge status={data.status} />
        <span>Start: {formatDate(data.startDate)}</span>
        <span>Due: {formatDate(data.dueDate)}</span>
      </div>

      <Surface className="overflow-hidden">
        <div className="border-b border-white/[0.06] px-4 py-3 text-sm font-semibold sm:px-5">
          Tasks
        </div>

        <TaskList
          projectId={id}
          privileged={privileged}
          currentUserId={user?.id ?? -1}
          members={projectMembers.data ?? []}
          onCreate={privileged ? () => setCreateOpen(true) : undefined}
        />
      </Surface>

      {activeOrganizationId !== null && (
        <div className="mt-6">
          <ProjectPeoplePanel
            projectId={id}
            organizationId={activeOrganizationId}
            canManage={privileged}
            members={projectMembers.data ?? []}
            membersLoading={projectMembers.isPending}
            membersError={projectMembers.isError ? projectMembers.error : null}
          />
        </div>
      )}

      <CreateTaskDialog
        projectId={id}
        open={createOpen}
        onClose={() => setCreateOpen(false)}
      />
    </PageContainer>
  );
}
