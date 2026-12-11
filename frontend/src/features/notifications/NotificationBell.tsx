"use client";

import { Bell } from "lucide-react";
import Link from "next/link";
import { useEffect, useRef, useState } from "react";
import { useParams } from "next/navigation";
import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";

import { notificationApi } from "./api";
import { useSession } from "@/features/auth/useSession";

/** Unread badge + latest notifications. Polls once a minute and on focus. */
export function NotificationBell() {
  const queryClient = useQueryClient();
  const { organizationSlug } = useParams<{ organizationSlug?: string }>();
  const { activeOrganizationId } = useSession();
  const [open, setOpen] = useState(false);
  const ref = useRef<HTMLDivElement>(null);
  const enabled = activeOrganizationId !== null;

  const count = useQuery({
    queryKey: ["notifications", "unread-count", activeOrganizationId],
    queryFn: ({ signal }) => notificationApi.unreadCount(signal),
    enabled,
    refetchInterval: 60_000,
  });

  const latest = useQuery({
    queryKey: ["notifications", "latest", activeOrganizationId],
    queryFn: ({ signal }) =>
      notificationApi.list({ page: 0, size: 5, unreadOnly: false }, signal),
    enabled: enabled && open,
  });

  const markAll = useMutation({
    mutationFn: notificationApi.markAllRead,
    onSuccess: () => queryClient.invalidateQueries({ queryKey: ["notifications"] }),
  });

  useEffect(() => {
    if (!open) return;
    const close = (event: MouseEvent) => {
      if (!ref.current?.contains(event.target as Node)) setOpen(false);
    };
    document.addEventListener("mousedown", close);
    return () => document.removeEventListener("mousedown", close);
  }, [open]);

  const unread = count.data?.count ?? 0;

  return (
    <div className="relative" ref={ref}>
      <button
        type="button"
        onClick={() => setOpen((value) => !value)}
        aria-expanded={open}
        aria-haspopup="menu"
        aria-label={unread > 0 ? `Notifications, ${unread} unread` : "Notifications"}
        className="relative flex h-10 w-10 items-center justify-center rounded-xl text-[var(--muted)] transition-colors hover:bg-white/[0.05] hover:text-white"
      >
        <Bell size={18} />
        {unread > 0 && (
          <span
            aria-hidden="true"
            className="absolute right-1.5 top-1.5 flex h-4 min-w-4 items-center justify-center rounded-full bg-[var(--primary)] px-1 text-[10px] font-semibold text-white"
          >
            {unread > 99 ? "99+" : unread}
          </span>
        )}
      </button>

      {open && (
        <div
          role="menu"
          className="absolute right-0 top-[calc(100%+8px)] z-50 w-[min(22rem,calc(100vw-2rem))] overflow-hidden rounded-2xl border border-white/[0.08] bg-[#111419] shadow-2xl"
        >
          <div className="flex items-center justify-between border-b border-white/[0.06] px-4 py-3">
            <p className="text-sm font-semibold">Notifications</p>
            <button
              type="button"
              disabled={unread === 0 || markAll.isPending}
              onClick={() => markAll.mutate()}
              className="text-xs text-[var(--primary)] disabled:opacity-40"
            >
              Mark all read
            </button>
          </div>

          {latest.isPending && <p className="p-4 text-sm text-[var(--muted)]">Loading…</p>}
          {latest.isError && <p role="alert" className="p-4 text-sm text-[var(--danger)]">Could not load notifications.</p>}
          {latest.isSuccess && latest.data.content.length === 0 && (
            <p className="p-4 text-sm text-[var(--muted)]">You are all caught up.</p>
          )}

          <ul className="max-h-80 divide-y divide-white/[0.06] overflow-y-auto">
            {latest.data?.content.map((n) => (
              <li key={n.id} className="px-4 py-3">
                <p className={`text-sm ${n.read ? "text-[var(--muted)]" : "font-medium"}`}>{n.title}</p>
                <p className="mt-0.5 line-clamp-2 text-xs text-[var(--muted-foreground)]">{n.message}</p>
              </li>
            ))}
          </ul>

          {organizationSlug && (
            <Link
              href={`/${organizationSlug}/notifications`}
              onClick={() => setOpen(false)}
              className="block border-t border-white/[0.06] px-4 py-3 text-center text-xs text-[var(--primary)] hover:bg-white/[0.04]"
            >
              View all
            </Link>
          )}
        </div>
      )}
    </div>
  );
}
