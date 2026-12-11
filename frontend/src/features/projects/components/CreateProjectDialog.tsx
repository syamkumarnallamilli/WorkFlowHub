"use client";

import { useState, type FormEvent } from "react";
import { useMutation, useQueryClient } from "@tanstack/react-query";

import { Dialog } from "@/components/ui/Dialog";
import { Button } from "@/components/ui/Button";
import { TextField } from "@/components/forms/TextField";
import { FormAlert } from "@/components/forms/FormAlert";
import { ApiError, getErrorMessage } from "@/lib/api/error";
import { projectApi, type ProjectDto } from "../api";

interface CreateProjectDialogProps {
  open: boolean;
  onClose: () => void;
  onCreated?: (project: ProjectDto) => void;
}

const EMPTY = { name: "", description: "", startDate: "", dueDate: "" };

export function CreateProjectDialog({
  open,
  onClose,
  onCreated,
}: CreateProjectDialogProps) {
  const queryClient = useQueryClient();
  const [form, setForm] = useState(EMPTY);

  const mutation = useMutation({
    mutationFn: () =>
      projectApi.create({
        name: form.name.trim(),
        description: form.description.trim() || undefined,
        startDate: form.startDate || undefined,
        dueDate: form.dueDate || undefined,
      }),
    onSuccess: (project) => {
      void queryClient.invalidateQueries({ queryKey: ["projects"] });
      setForm(EMPTY);
      onClose();
      onCreated?.(project);
    },
  });

  const fieldErrors =
    mutation.error instanceof ApiError ? mutation.error.fieldErrors : {};

  function handleSubmit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    if (!mutation.isPending && form.name.trim()) mutation.mutate();
  }

  return (
    <Dialog
      open={open}
      onClose={() => {
        mutation.reset();
        onClose();
      }}
      title="New project"
      description="Projects are delivery contexts. Add members and teams afterwards."
    >
      <form onSubmit={handleSubmit} className="space-y-4" noValidate>
        {mutation.isError && Object.keys(fieldErrors).length === 0 && (
          <FormAlert>{getErrorMessage(mutation.error)}</FormAlert>
        )}

        <TextField
          label="Name"
          required
          maxLength={150}
          value={form.name}
          onChange={(e) => setForm({ ...form, name: e.target.value })}
          error={fieldErrors.name}
        />

        <div>
          <label
            htmlFor="project-description"
            className="mb-1.5 block text-xs font-medium text-[var(--muted)]"
          >
            Description
          </label>
          <textarea
            id="project-description"
            rows={3}
            maxLength={5000}
            value={form.description}
            onChange={(e) => setForm({ ...form, description: e.target.value })}
            className="w-full rounded-xl border border-[var(--border)] bg-[var(--surface-elevated)] px-3 py-2 text-sm outline-none focus:border-[var(--primary)] focus:ring-2 focus:ring-[var(--primary)]/30"
          />
        </div>

        <div className="grid gap-4 sm:grid-cols-2">
          <TextField
            label="Start date"
            type="date"
            value={form.startDate}
            onChange={(e) => setForm({ ...form, startDate: e.target.value })}
            error={fieldErrors.startDate}
          />
          <TextField
            label="Due date"
            type="date"
            value={form.dueDate}
            min={form.startDate || undefined}
            onChange={(e) => setForm({ ...form, dueDate: e.target.value })}
            error={fieldErrors.dueDate}
          />
        </div>

        <div className="flex justify-end gap-2 pt-2">
          <Button type="button" variant="ghost" onClick={onClose}>
            Cancel
          </Button>
          <Button type="submit" disabled={mutation.isPending || !form.name.trim()}>
            {mutation.isPending ? "Creating…" : "Create project"}
          </Button>
        </div>
      </form>
    </Dialog>
  );
}
