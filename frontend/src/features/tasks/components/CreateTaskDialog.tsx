"use client";

import { useState, type FormEvent } from "react";
import { useMutation, useQueryClient } from "@tanstack/react-query";

import { Dialog } from "@/components/ui/Dialog";
import { Button } from "@/components/ui/Button";
import { TextField } from "@/components/forms/TextField";
import { FormAlert } from "@/components/forms/FormAlert";
import { ApiError, getErrorMessage } from "@/lib/api/error";
import { taskApi } from "../api";

interface CreateTaskDialogProps {
  projectId: number;
  open: boolean;
  onClose: () => void;
}

const EMPTY = { title: "", description: "", dueDate: "" };

/** Local calendar date (yyyy-mm-dd), matching the backend's "not in the past" rule. */
const today = () => {
  const now = new Date();
  const month = String(now.getMonth() + 1).padStart(2, "0");
  const day = String(now.getDate()).padStart(2, "0");
  return `${now.getFullYear()}-${month}-${day}`;
};

export function CreateTaskDialog({ projectId, open, onClose }: CreateTaskDialogProps) {
  const queryClient = useQueryClient();
  const [form, setForm] = useState(EMPTY);

  const mutation = useMutation({
    mutationFn: () =>
      taskApi.create(projectId, {
        title: form.title.trim(),
        description: form.description.trim() || undefined,
        dueDate: form.dueDate || undefined,
      }),
    onSuccess: () => {
      void queryClient.invalidateQueries({ queryKey: ["tasks", projectId] });
      setForm(EMPTY);
      onClose();
    },
  });

  const fieldErrors =
    mutation.error instanceof ApiError ? mutation.error.fieldErrors : {};

  function handleSubmit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    if (!mutation.isPending && form.title.trim()) mutation.mutate();
  }

  return (
    <Dialog
      open={open}
      onClose={() => {
        mutation.reset();
        onClose();
      }}
      title="New task"
      description="Assign it to a project member once it exists."
    >
      <form onSubmit={handleSubmit} className="space-y-4" noValidate>
        {mutation.isError && Object.keys(fieldErrors).length === 0 && (
          <FormAlert>{getErrorMessage(mutation.error)}</FormAlert>
        )}

        <TextField
          label="Title"
          required
          maxLength={200}
          value={form.title}
          onChange={(e) => setForm({ ...form, title: e.target.value })}
          error={fieldErrors.title}
        />

        <div>
          <label
            htmlFor="task-description"
            className="mb-1.5 block text-xs font-medium text-[var(--muted)]"
          >
            Description
          </label>
          <textarea
            id="task-description"
            rows={3}
            maxLength={10000}
            value={form.description}
            onChange={(e) => setForm({ ...form, description: e.target.value })}
            className="w-full rounded-xl border border-[var(--border)] bg-[var(--surface-elevated)] px-3 py-2 text-sm outline-none focus:border-[var(--primary)] focus:ring-2 focus:ring-[var(--primary)]/30"
          />
        </div>

        <TextField
          label="Due date"
          type="date"
          min={today()}
          value={form.dueDate}
          onChange={(e) => setForm({ ...form, dueDate: e.target.value })}
          error={fieldErrors.dueDate}
        />

        <div className="flex justify-end gap-2 pt-2">
          <Button type="button" variant="ghost" onClick={onClose}>
            Cancel
          </Button>
          <Button type="submit" disabled={mutation.isPending || !form.title.trim()}>
            {mutation.isPending ? "Creating…" : "Create task"}
          </Button>
        </div>
      </form>
    </Dialog>
  );
}
