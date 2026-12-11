"use client";

import { useState } from "react";
import { keepPreviousData, useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import { Bell } from "lucide-react";

import { Badge } from "@/components/ui/Badge";
import { Button } from "@/components/ui/Button";
import { Skeleton } from "@/components/ui/Skeleton";
import { Surface } from "@/components/ui/Surface";
import { PageContainer } from "@/components/layout/PageContainer";
import { PageHeader } from "@/components/layout/PageHeader";
import { EmptyState } from "@/components/data-display/EmptyState";
import { ErrorState } from "@/components/data-display/ErrorState";
import { notificationApi } from "@/features/notifications/api";
import { useSession } from "@/features/auth/useSession";
import { getErrorMessage } from "@/lib/api/error";

const PAGE_SIZE = 20;

export default function NotificationsPage() {
  const queryClient = useQueryClient();
  const { activeOrganizationId } = useSession();
  const [page, setPage] = useState(0);
  const [unreadOnly, setUnreadOnly] = useState(false);

  const list = useQuery({
    queryKey: ["notifications", "page", activeOrganizationId, page, unreadOnly],
    queryFn: ({ signal }) =>
      notificationApi.list({ page, size: PAGE_SIZE, unreadOnly }, signal),
    placeholderData: keepPreviousData,
    enabled: activeOrganizationId !== null,
  });

  const refresh = () => queryClient.invalidateQueries({ queryKey: ["notifications"] });
  const markRead = useMutation({ mutationFn: notificationApi.markRead, onSuccess: refresh });
  const markAll = useMutation({ mutationFn: notificationApi.markAllRead, onSuccess: refresh });

  return (
    <PageContainer>
      <PageHeader
        eyebrow="Inbox"
        title="Notifications"
        description="Assignments, status changes and comments that involve you."
        actions={
          <Button variant="secondary" disabled={markAll.isPending} onClick={() => markAll.mutate()}>
            Mark all as read
          </Button>
        }
      />

      <div className="mb-4 flex gap-2" role="group" aria-label="Filter notifications">
        {[
          { label: "All", value: false },
          { label: "Unread", value: true },
        ].map((option) => (
          <Button
            key={option.label}
            size="sm"
            variant={unreadOnly === option.value ? "primary" : "secondary"}
            aria-pressed={unreadOnly === option.value}
            onClick={() => {
              setUnreadOnly(option.value);
              setPage(0);
            }}
          >
            {option.label}
          </Button>
        ))}
      </div>

      <Surface className="overflow-hidden">
        {list.isPending && <Skeleton className="m-5 h-16" />}

        {list.isError && (
          <ErrorState
            title="Could not load notifications"
            description={getErrorMessage(list.error)}
            action={<Button variant="secondary" size="sm" onClick={() => list.refetch()}>Try again</Button>}
          />
        )}

        {list.isSuccess && list.data.content.length === 0 && (
          <EmptyState
            icon={<Bell size={20} />}
            title={unreadOnly ? "No unread notifications" : "No notifications yet"}
            description="Updates about your work will appear here."
          />
        )}

        {list.isSuccess && list.data.content.length > 0 && (
          <ul className="divide-y divide-white/[0.06]">
            {list.data.content.map((n) => (
              <li key={n.id} className="flex items-start gap-3 px-4 py-4 sm:px-5">
                <span
                  aria-hidden="true"
                  className={`mt-1.5 h-2 w-2 shrink-0 rounded-full ${n.read ? "bg-transparent" : "bg-[var(--primary)]"}`}
                />
                <div className="min-w-0 flex-1">
                  <p className={`text-sm ${n.read ? "text-[var(--muted)]" : "font-medium"}`}>{n.title}</p>
                  <p className="mt-1 text-xs text-[var(--muted-foreground)]">{n.message}</p>
                  <p className="mt-1.5 text-[11px] text-[var(--muted-foreground)]">
                    {new Date(n.createdAt).toLocaleString()}
                  </p>
                </div>
                {n.read ? (
                  <Badge>Read</Badge>
                ) : (
                  <Button size="sm" variant="ghost" disabled={markRead.isPending} onClick={() => markRead.mutate(n.id)}>
                    Mark read
                  </Button>
                )}
              </li>
            ))}
          </ul>
        )}

        {list.isSuccess && list.data.totalPages > 1 && (
          <nav aria-label="Notification pages" className="flex items-center justify-between border-t border-white/[0.06] px-4 py-3 text-xs text-[var(--muted)] sm:px-5">
            <span>Page {page + 1} of {list.data.totalPages}</span>
            <div className="flex gap-2">
              <Button size="sm" variant="secondary" disabled={page === 0} onClick={() => setPage((p) => Math.max(p - 1, 0))}>Previous</Button>
              <Button size="sm" variant="secondary" disabled={page + 1 >= list.data.totalPages} onClick={() => setPage((p) => p + 1)}>Next</Button>
            </div>
          </nav>
        )}
      </Surface>
    </PageContainer>
  );
}
