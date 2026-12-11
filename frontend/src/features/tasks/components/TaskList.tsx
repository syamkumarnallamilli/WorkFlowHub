"use client";

import { useState } from "react";
import Link from "next/link";
import { useParams } from "next/navigation";
import { keepPreviousData, useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import { CheckSquare } from "lucide-react";

import { Badge } from "@/components/ui/Badge";
import { Button } from "@/components/ui/Button";
import { Skeleton } from "@/components/ui/Skeleton";
import { EmptyState } from "@/components/data-display/EmptyState";
import { ErrorState } from "@/components/data-display/ErrorState";
import { FormAlert } from "@/components/forms/FormAlert";
import { ApiError, getErrorMessage } from "@/lib/api/error";
import { fullName } from "@/features/members/api";
import type { ProjectMember } from "@/features/projects/api";
import {
  STATUS_LABELS,
  allowedNextStatuses,
  taskApi,
  type TaskDto,
  type TaskStatus,
} from "../api";

const PAGE_SIZE = 20;

const PRIORITY_VARIANT = {
  LOW: "default",
  MEDIUM: "info",
  HIGH: "warning",
  URGENT: "danger",
} as const;

interface TaskListProps {
  projectId: number;
  /** MANAGER / ORG_ADMIN: may cancel and reopen tasks. */
  privileged: boolean;
  currentUserId: number;
  members: ProjectMember[];
  onCreate?: () => void;
}

export function TaskList({ projectId, privileged, currentUserId, members, onCreate }: TaskListProps) {
  const queryClient = useQueryClient();
  const { organizationSlug } = useParams<{ organizationSlug: string }>();
  const [page, setPage] = useState(0);
  const [actionError, setActionError] = useState<string | null>(null);

  const tasks = useQuery({
    queryKey: ["tasks", projectId, page],
    queryFn: ({ signal }) =>
      taskApi.listPage(projectId, { page, size: PAGE_SIZE }, signal),
    placeholderData: keepPreviousData,
  });

  const changeStatus = useMutation({
    mutationFn: ({ task, status }: { task: TaskDto; status: TaskStatus }) =>
      taskApi.changeStatus(task, status),
    onMutate: () => setActionError(null),
    onError: (error) => {
      setActionError(
        error instanceof ApiError && error.code === "TASK_VERSION_CONFLICT"
          ? "Someone else changed this task. The list was refreshed — try again."
          : getErrorMessage(error),
      );
    },
    onSettled: () =>
      queryClient.invalidateQueries({ queryKey: ["tasks", projectId] }),
  });

  const assign = useMutation({
    mutationFn: ({ task, userId }: { task: TaskDto; userId: number }) =>
      taskApi.assign(task, userId),
    onMutate: () => setActionError(null),
    onError: (error) => setActionError(getErrorMessage(error)),
    onSettled: () =>
      queryClient.invalidateQueries({ queryKey: ["tasks", projectId] }),
  });

  const memberName = (userId: number | null) => {
    if (userId === null) return null;
    const member = members.find((m) => m.userId === userId);
    return member ? fullName(member) : "Former member";
  };

  if (tasks.isPending) {
    return (
      <div className="space-y-3 p-5" aria-busy="true" aria-label="Loading tasks">
        <Skeleton className="h-12 w-full" />
        <Skeleton className="h-12 w-full" />
      </div>
    );
  }

  if (tasks.isError) {
    return (
      <ErrorState
        title="Could not load tasks"
        description={getErrorMessage(tasks.error)}
        action={
          <Button variant="secondary" size="sm" onClick={() => tasks.refetch()}>
            Try again
          </Button>
        }
      />
    );
  }

  const { content, totalPages, totalElements } = tasks.data;

  if (totalElements === 0) {
    return (
      <EmptyState
        icon={<CheckSquare size={20} />}
        title="No tasks yet"
        description={
          onCreate
            ? "Create the first task for this project."
            : "No tasks have been created for this project."
        }
        action={
          onCreate ? (
            <Button size="sm" onClick={onCreate}>
              Create task
            </Button>
          ) : undefined
        }
      />
    );
  }

  return (
    <div>
      {actionError && (
        <div className="p-4">
          <FormAlert>{actionError}</FormAlert>
        </div>
      )}

      <ul className="divide-y divide-white/[0.06]">
        {content.map((task) => {
          const isAssignee = task.assignedToUserId === currentUserId;
          const options = allowedNextStatuses(task.status, privileged);
          const canChange = (privileged || isAssignee) && options.length > 0;

          return (
            <li
              key={task.id}
              className="flex flex-col gap-3 px-4 py-4 sm:flex-row sm:items-center sm:px-5"
            >
              <div className="min-w-0 flex-1">
                <Link
                  href={`/${organizationSlug}/projects/${projectId}/tasks/${task.id}`}
                  className="block truncate text-sm font-medium hover:text-[var(--primary)]"
                >
                  {task.title}
                </Link>
                <p className="mt-1 text-xs text-[var(--muted-foreground)]">
                  {task.dueDate
                    ? `Due ${new Date(task.dueDate).toLocaleDateString()}`
                    : "No due date"}
                  {" · "}
                  {isAssignee
                    ? "Assigned to you"
                    : memberName(task.assignedToUserId) ?? "Unassigned"}
                </p>
              </div>

              <span className="self-start sm:self-auto">
                <Badge variant={PRIORITY_VARIANT[task.priority]}>{task.priority}</Badge>
              </span>

              {privileged && (
                <label className="block w-full text-xs text-[var(--muted)] sm:w-auto">
                  <span className="sr-only">Assignee of {task.title}</span>
                  <select
                    value={task.assignedToUserId ?? ""}
                    disabled={assign.isPending || members.length === 0}
                    onChange={(e) =>
                      e.target.value &&
                      assign.mutate({ task, userId: Number(e.target.value) })
                    }
                    className="h-9 w-full max-w-full rounded-lg border sm:w-auto sm:max-w-[11rem] border-[var(--border)] bg-[var(--surface-elevated)] px-2 text-xs"
                  >
                    <option value="" disabled>
                      {members.length === 0 ? "No project members" : "Assign…"}
                    </option>
                    {members.map((m) => (
                      <option key={m.userId} value={m.userId}>
                        {fullName(m)}
                      </option>
                    ))}
                  </select>
                </label>
              )}

              {canChange ? (
                <label className="block w-full text-xs text-[var(--muted)] sm:w-auto">
                  <span className="sr-only">Status of {task.title}</span>
                  <select
                    value={task.status}
                    disabled={changeStatus.isPending}
                    onChange={(e) =>
                      changeStatus.mutate({ task, status: e.target.value as TaskStatus })
                    }
                    className="h-9 w-full rounded-lg border border-[var(--border)] bg-[var(--surface-elevated)] px-2 text-xs sm:w-auto"
                  >
                    <option value={task.status}>{STATUS_LABELS[task.status]}</option>
                    {options.map((status) => (
                      <option key={status} value={status}>
                        {STATUS_LABELS[status]}
                      </option>
                    ))}
                  </select>
                </label>
              ) : (
                <Badge>{STATUS_LABELS[task.status]}</Badge>
              )}
            </li>
          );
        })}
      </ul>

      {totalPages > 1 && (
        <nav
          aria-label="Task pages"
          className="flex items-center justify-between border-t border-white/[0.06] px-4 py-3 text-xs text-[var(--muted)] sm:px-5"
        >
          <span>
            Page {page + 1} of {totalPages} · {totalElements} tasks
          </span>
          <div className="flex gap-2">
            <Button
              variant="secondary"
              size="sm"
              disabled={page === 0}
              onClick={() => setPage((p) => Math.max(p - 1, 0))}
            >
              Previous
            </Button>
            <Button
              variant="secondary"
              size="sm"
              disabled={page + 1 >= totalPages}
              onClick={() => setPage((p) => p + 1)}
            >
              Next
            </Button>
          </div>
        </nav>
      )}
    </div>
  );
}
