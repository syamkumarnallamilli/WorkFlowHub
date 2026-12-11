"use client";

import { useState, type FormEvent } from "react";
import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";

import { Avatar } from "@/components/ui/Avatar";
import { Button } from "@/components/ui/Button";
import { Skeleton } from "@/components/ui/Skeleton";
import { ConfirmDialog } from "@/components/ui/ConfirmDialog";
import { FormAlert } from "@/components/forms/FormAlert";
import { getErrorMessage } from "@/lib/api/error";
import { commentApi, type TaskComment } from "./api";

interface CommentThreadProps {
  projectId: number;
  taskId: number;
  currentUserId: number;
  /** Managers and administrators may delete anyone's comment. */
  canModerate: boolean;
}

export function CommentThread({ projectId, taskId, currentUserId, canModerate }: CommentThreadProps) {
  const queryClient = useQueryClient();
  const key = ["comments", projectId, taskId] as const;
  const [draft, setDraft] = useState("");
  const [editing, setEditing] = useState<{ id: number; text: string } | null>(null);
  const [deleting, setDeleting] = useState<TaskComment | null>(null);

  const comments = useQuery({
    queryKey: key,
    queryFn: ({ signal }) => commentApi.list(projectId, taskId, 0, signal),
  });

  const refresh = () => queryClient.invalidateQueries({ queryKey: key });

  const add = useMutation({
    mutationFn: (content: string) => commentApi.add(projectId, taskId, content),
    onSuccess: () => {
      setDraft("");
      void refresh();
    },
  });
  const update = useMutation({
    mutationFn: (v: { id: number; text: string }) => commentApi.update(projectId, taskId, v.id, v.text),
    onSuccess: () => {
      setEditing(null);
      void refresh();
    },
  });
  const remove = useMutation({
    mutationFn: (c: TaskComment) => commentApi.remove(projectId, taskId, c.id),
    onSuccess: () => {
      setDeleting(null);
      void refresh();
    },
  });

  function submit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    const text = draft.trim();
    if (text && !add.isPending) add.mutate(text);
  }

  return (
    <section aria-label="Comments" className="space-y-4">
      {comments.isPending && <Skeleton className="h-16 w-full" />}

      {comments.isError && (
        <FormAlert>{getErrorMessage(comments.error)}</FormAlert>
      )}

      {comments.isSuccess && comments.data.content.length === 0 && (
        <p className="text-sm text-[var(--muted)]">No comments yet. Start the discussion.</p>
      )}

      <ul className="space-y-4">
        {comments.data?.content.map((comment) => {
          const own = comment.userId === currentUserId;
          const edited = comment.updatedAt !== comment.createdAt;
          const isEditing = editing?.id === comment.id;

          return (
            <li key={comment.id} className="flex min-w-0 gap-3">
              <Avatar name={comment.authorName} size="sm" />
              <div className="min-w-0 flex-1">
                <p className="text-sm [overflow-wrap:anywhere]">
                  <span className="font-medium">{comment.authorName}</span>
                  <span className="ml-2 text-xs text-[var(--muted-foreground)]">
                    {new Date(comment.createdAt).toLocaleString()}
                    {edited ? " · edited" : ""}
                  </span>
                </p>

                {isEditing ? (
                  <form
                    className="mt-2 space-y-2"
                    onSubmit={(e) => {
                      e.preventDefault();
                      if (editing.text.trim()) update.mutate({ id: comment.id, text: editing.text.trim() });
                    }}
                  >
                    <label className="sr-only" htmlFor={`edit-${comment.id}`}>Edit comment</label>
                    <textarea
                      id={`edit-${comment.id}`}
                      rows={3}
                      maxLength={5000}
                      value={editing.text}
                      onChange={(e) => setEditing({ id: comment.id, text: e.target.value })}
                      className="w-full rounded-xl border border-[var(--border)] bg-[var(--surface-elevated)] px-3 py-2 text-sm outline-none focus:border-[var(--primary)]"
                    />
                    {update.isError && <FormAlert>{getErrorMessage(update.error)}</FormAlert>}
                    <div className="flex gap-2">
                      <Button size="sm" type="submit" disabled={update.isPending || !editing.text.trim()}>Save</Button>
                      <Button size="sm" type="button" variant="ghost" onClick={() => setEditing(null)}>Cancel</Button>
                    </div>
                  </form>
                ) : (
                  <p className="mt-1 whitespace-pre-wrap text-sm text-[var(--foreground)] [overflow-wrap:anywhere]">
                    {comment.content}
                  </p>
                )}

                {!isEditing && (own || canModerate) && (
                  <div className="mt-1.5 flex gap-3 text-xs">
                    {own && (
                      <button type="button" className="text-[var(--muted)] hover:text-white" onClick={() => setEditing({ id: comment.id, text: comment.content })}>
                        Edit
                      </button>
                    )}
                    <button type="button" className="text-[var(--muted)] hover:text-rose-300" onClick={() => setDeleting(comment)}>
                      Delete
                    </button>
                  </div>
                )}
              </div>
            </li>
          );
        })}
      </ul>

      <form onSubmit={submit} className="space-y-2">
        <label htmlFor="new-comment" className="sr-only">Add a comment</label>
        <textarea
          id="new-comment"
          rows={3}
          maxLength={5000}
          placeholder="Write a comment…"
          value={draft}
          onChange={(e) => setDraft(e.target.value)}
          className="w-full rounded-xl border border-[var(--border)] bg-[var(--surface-elevated)] px-3 py-2 text-sm outline-none focus:border-[var(--primary)] focus:ring-2 focus:ring-[var(--primary)]/30"
        />
        {add.isError && <FormAlert>{getErrorMessage(add.error)}</FormAlert>}
        <div className="flex justify-end">
          <Button type="submit" disabled={add.isPending || !draft.trim()}>
            {add.isPending ? "Posting…" : "Comment"}
          </Button>
        </div>
      </form>

      <ConfirmDialog
        open={deleting !== null}
        title="Delete comment?"
        description="This cannot be undone."
        confirmLabel="Delete"
        busy={remove.isPending}
        error={remove.isError ? getErrorMessage(remove.error) : null}
        onConfirm={() => deleting && remove.mutate(deleting)}
        onClose={() => {
          remove.reset();
          setDeleting(null);
        }}
      />
    </section>
  );
}
