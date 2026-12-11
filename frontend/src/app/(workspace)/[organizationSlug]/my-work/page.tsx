"use client";

import { useState } from "react";
import Link from "next/link";
import { useParams } from "next/navigation";
import { keepPreviousData, useQuery } from "@tanstack/react-query";
import { CheckSquare } from "lucide-react";

import { Badge } from "@/components/ui/Badge";
import { Button } from "@/components/ui/Button";
import { Skeleton } from "@/components/ui/Skeleton";
import { Surface } from "@/components/ui/Surface";
import { PageContainer } from "@/components/layout/PageContainer";
import { PageHeader } from "@/components/layout/PageHeader";
import { EmptyState } from "@/components/data-display/EmptyState";
import { ErrorState } from "@/components/data-display/ErrorState";
import { usePermissions } from "@/features/auth/usePermissions";
import { STATUS_LABELS, taskApi } from "@/features/tasks/api";
import { getErrorMessage } from "@/lib/api/error";

const PAGE_SIZE = 20;

export default function MyWorkPage() {
  const { organizationSlug } = useParams<{ organizationSlug: string }>();
  const { organizationId } = usePermissions();
  const [page, setPage] = useState(0);

  const tasks = useQuery({
    queryKey: ["tasks", "mine", organizationId, page],
    queryFn: ({ signal }) => taskApi.mine({ page, size: PAGE_SIZE }, signal),
    placeholderData: keepPreviousData,
    enabled: organizationId !== null,
  });

  return (
    <PageContainer>
      <PageHeader eyebrow="Workspace" title="My work" description="Tasks assigned to you, soonest due first." />

      <Surface className="overflow-hidden">
        {tasks.isPending && <Skeleton className="m-5 h-16" />}

        {tasks.isError && (
          <ErrorState
            title="Could not load your tasks"
            description={getErrorMessage(tasks.error)}
            action={<Button variant="secondary" size="sm" onClick={() => tasks.refetch()}>Try again</Button>}
          />
        )}

        {tasks.isSuccess && tasks.data.content.length === 0 && (
          <EmptyState icon={<CheckSquare size={20} />} title="Nothing assigned to you" description="Tasks assigned to you will show up here." />
        )}

        {tasks.isSuccess && (
          <ul className="divide-y divide-white/[0.06]">
            {tasks.data.content.map((task) => (
              <li key={task.id} className="flex flex-col gap-2 px-4 py-4 sm:flex-row sm:items-center sm:px-5">
                <div className="min-w-0 flex-1">
                  <Link
                    href={`/${organizationSlug}/projects/${task.projectId}/tasks/${task.id}`}
                    className="block truncate text-sm font-medium hover:text-[var(--primary)]"
                  >
                    {task.title}
                  </Link>
                  <p className="mt-1 text-xs text-[var(--muted-foreground)]">
                    {task.dueDate ? `Due ${new Date(task.dueDate).toLocaleDateString()}` : "No due date"}
                  </p>
                </div>
                <Badge variant="info">{task.priority}</Badge>
                <Badge>{STATUS_LABELS[task.status]}</Badge>
              </li>
            ))}
          </ul>
        )}

        {tasks.isSuccess && tasks.data.totalPages > 1 && (
          <nav aria-label="Task pages" className="flex items-center justify-between border-t border-white/[0.06] px-4 py-3 text-xs text-[var(--muted)] sm:px-5">
            <span>Page {page + 1} of {tasks.data.totalPages}</span>
            <div className="flex gap-2">
              <Button size="sm" variant="secondary" disabled={page === 0} onClick={() => setPage((p) => Math.max(p - 1, 0))}>Previous</Button>
              <Button size="sm" variant="secondary" disabled={page + 1 >= tasks.data.totalPages} onClick={() => setPage((p) => p + 1)}>Next</Button>
            </div>
          </nav>
        )}
      </Surface>
    </PageContainer>
  );
}
