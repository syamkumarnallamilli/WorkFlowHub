"use client";

import Link from "next/link";
import { useParams } from "next/navigation";
import { useQuery } from "@tanstack/react-query";
import { ArrowLeft } from "lucide-react";

import { Badge } from "@/components/ui/Badge";
import { Button } from "@/components/ui/Button";
import { Skeleton } from "@/components/ui/Skeleton";
import { Surface } from "@/components/ui/Surface";
import { PageContainer } from "@/components/layout/PageContainer";
import { PageHeader } from "@/components/layout/PageHeader";
import { ErrorState } from "@/components/data-display/ErrorState";
import { usePermissions } from "@/features/auth/usePermissions";
import { CommentThread } from "@/features/comments/CommentThread";
import { projectRelationsApi } from "@/features/projects/api";
import { STATUS_LABELS, taskApi } from "@/features/tasks/api";
import { fullName } from "@/features/members/api";
import { ApiError, getErrorMessage } from "@/lib/api/error";

export default function TaskDetailPage() {
  const { organizationSlug, projectId, taskId } = useParams<{
    organizationSlug: string;
    projectId: string;
    taskId: string;
  }>();
  const pid = Number(projectId);
  const tid = Number(taskId);
  const { organizationId, userId, canManage } = usePermissions();

  const task = useQuery({
    queryKey: ["task", organizationId, pid, tid],
    queryFn: ({ signal }) => taskApi.get(pid, tid, signal),
    enabled: Number.isFinite(pid) && Number.isFinite(tid) && organizationId !== null,
    retry: (count, error) => !(error instanceof ApiError && [403, 404].includes(error.status)) && count < 2,
  });

  const members = useQuery({
    queryKey: ["project-members", pid],
    queryFn: ({ signal }) => projectRelationsApi.members(pid, signal),
    enabled: task.isSuccess,
  });

  const back = (
    <Link
      href={`/${organizationSlug}/projects/${projectId}`}
      className="mb-4 inline-flex items-center gap-1.5 text-xs text-[var(--muted)] hover:text-white"
    >
      <ArrowLeft size={14} />
      Back to project
    </Link>
  );

  if (task.isPending) {
    return (
      <PageContainer>
        {back}
        <Skeleton className="mb-6 h-16 w-2/3" />
        <Skeleton className="h-48 w-full" />
      </PageContainer>
    );
  }

  if (task.isError) {
    const notFound = task.error instanceof ApiError && [403, 404].includes(task.error.status);
    return (
      <PageContainer>
        {back}
        <ErrorState
          title={notFound ? "Task not found" : "Could not load this task"}
          description={notFound ? "It may not exist, or you may not have access to it." : getErrorMessage(task.error)}
          action={
            notFound ? undefined : (
              <Button variant="secondary" size="sm" onClick={() => task.refetch()}>Try again</Button>
            )
          }
        />
      </PageContainer>
    );
  }

  const data = task.data;
  const assignee = members.data?.find((m) => m.userId === data.assignedToUserId);

  return (
    <PageContainer>
      {back}
      <PageHeader eyebrow="Task" title={data.title} description={data.description ?? undefined} />

      <div className="mb-6 flex flex-wrap items-center gap-3 text-xs text-[var(--muted)]">
        <Badge>{STATUS_LABELS[data.status]}</Badge>
        <Badge variant="info">{data.priority}</Badge>
        <span>{data.dueDate ? `Due ${new Date(data.dueDate).toLocaleDateString()}` : "No due date"}</span>
        <span>
          {data.assignedToUserId === null
            ? "Unassigned"
            : assignee
              ? `Assigned to ${fullName(assignee)}`
              : data.assignedToUserId === userId
                ? "Assigned to you"
                : "Assigned"}
        </span>
      </div>

      <Surface className="p-4 sm:p-6">
        <h2 className="mb-4 text-sm font-semibold">Discussion</h2>
        <CommentThread projectId={pid} taskId={tid} currentUserId={userId ?? -1} canModerate={canManage} />
      </Surface>
    </PageContainer>
  );
}
