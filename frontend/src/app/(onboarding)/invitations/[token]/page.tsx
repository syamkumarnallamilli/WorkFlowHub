"use client";

import { useState } from "react";
import Link from "next/link";
import { useParams, useRouter } from "next/navigation";
import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";

import { AuthCard } from "@/components/forms/AuthCard";
import { FormAlert } from "@/components/forms/FormAlert";
import { Button } from "@/components/ui/Button";
import { Skeleton } from "@/components/ui/Skeleton";
import { useSession } from "@/features/auth/useSession";
import { invitationApi } from "@/features/invitations/api";
import { ApiError, getErrorMessage } from "@/lib/api/error";

const ROLE_LABELS = {
  ORG_ADMIN: "Administrator",
  MANAGER: "Manager",
  MEMBER: "Member",
} as const;

export default function InvitationPage() {
  const router = useRouter();
  const queryClient = useQueryClient();
  const { token } = useParams<{ token: string }>();
  const session = useSession();
  const [done, setDone] = useState<"accepted" | "rejected" | null>(null);

  const preview = useQuery({
    queryKey: ["invitation", token],
    queryFn: ({ signal }) => invitationApi.preview(token, signal),
    retry: (count, error) =>
      !(error instanceof ApiError && error.status < 500) && count < 2,
  });

  const respond = useMutation({
    mutationFn: (action: "accept" | "reject") =>
      action === "accept"
        ? invitationApi.accept(token)
        : invitationApi.reject(token),
    onSuccess: (_data, action) => {
      void queryClient.invalidateQueries({ queryKey: ["organizations"] });
      setDone(action === "accept" ? "accepted" : "rejected");
    },
  });

  const next = encodeURIComponent(`/invitations/${token}`);
  const signedIn = session.status === "authenticated";

  return (
    <AuthCard
      title="You have been invited"
      description="Review the invitation before you respond."
    >
      {preview.isPending && (
        <div className="space-y-3" aria-busy="true" aria-label="Loading invitation">
          <Skeleton className="h-6 w-2/3" />
          <Skeleton className="h-16 w-full" />
        </div>
      )}

      {preview.isError && (
        <FormAlert>
          {preview.error instanceof ApiError && preview.error.status === 404
            ? "This invitation link is not valid."
            : getErrorMessage(preview.error)}
        </FormAlert>
      )}

      {preview.isSuccess && !done && (
        <div className="space-y-5">
          <dl className="space-y-3 text-sm">
            <div className="flex justify-between gap-4">
              <dt className="text-[var(--muted)]">Organization</dt>
              <dd className="font-medium">{preview.data.organizationName}</dd>
            </div>
            <div className="flex justify-between gap-4">
              <dt className="text-[var(--muted)]">Role</dt>
              <dd className="font-medium">{ROLE_LABELS[preview.data.role]}</dd>
            </div>
            <div className="flex justify-between gap-4">
              <dt className="text-[var(--muted)]">Invited email</dt>
              <dd className="truncate font-medium">{preview.data.email}</dd>
            </div>
          </dl>

          {preview.data.expired && (
            <FormAlert>This invitation has expired. Ask an administrator to send a new one.</FormAlert>
          )}

          {respond.isError && <FormAlert>{getErrorMessage(respond.error)}</FormAlert>}

          {!preview.data.expired && signedIn && (
            <div className="flex gap-3">
              <Button
                className="flex-1"
                disabled={respond.isPending}
                onClick={() => respond.mutate("accept")}
              >
                {respond.isPending ? "Working…" : "Accept"}
              </Button>
              <Button
                className="flex-1"
                variant="secondary"
                disabled={respond.isPending}
                onClick={() => respond.mutate("reject")}
              >
                Decline
              </Button>
            </div>
          )}

          {!preview.data.expired && session.status === "anonymous" && (
            <div className="space-y-3 text-center text-sm">
              <p className="text-[var(--muted)]">
                Sign in with <strong>{preview.data.email}</strong> to respond.
              </p>
              <div className="flex gap-3">
                <Link className="flex-1" href={`/auth/login?next=${next}`}>
                  <Button className="w-full">Sign in</Button>
                </Link>
                <Link className="flex-1" href={`/auth/register?next=${next}`}>
                  <Button className="w-full" variant="secondary">
                    Create account
                  </Button>
                </Link>
              </div>
            </div>
          )}
        </div>
      )}

      {done && (
        <div className="space-y-4 text-center">
          <FormAlert tone="success">
            {done === "accepted"
              ? "You joined the organization."
              : "Invitation declined."}
          </FormAlert>
          <Button className="w-full" onClick={() => router.replace("/organizations")}>
            Continue
          </Button>
        </div>
      )}
    </AuthCard>
  );
}
