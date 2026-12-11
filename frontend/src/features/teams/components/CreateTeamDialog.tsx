"use client";

import { useState, type FormEvent } from "react";
import { useMutation, useQueryClient } from "@tanstack/react-query";

import { Dialog } from "@/components/ui/Dialog";
import { Button } from "@/components/ui/Button";
import { TextField } from "@/components/forms/TextField";
import { FormAlert } from "@/components/forms/FormAlert";
import { ApiError, getErrorMessage } from "@/lib/api/error";
import { teamApi, type Team } from "../api";

interface CreateTeamDialogProps {
  open: boolean;
  onClose: () => void;
  onCreated?: (team: Team) => void;
}

const EMPTY = { name: "", key: "", description: "" };

const toKey = (value: string) =>
  value.toUpperCase().replace(/[^A-Z0-9]+/g, "-").replace(/^-+|-+$/g, "").slice(0, 50);

export function CreateTeamDialog({ open, onClose, onCreated }: CreateTeamDialogProps) {
  const queryClient = useQueryClient();
  const [form, setForm] = useState(EMPTY);
  const [keyEdited, setKeyEdited] = useState(false);

  const mutation = useMutation({
    mutationFn: () =>
      teamApi.create({
        name: form.name.trim(),
        key: form.key.trim(),
        description: form.description.trim() || undefined,
      }),
    onSuccess: (team) => {
      void queryClient.invalidateQueries({ queryKey: ["teams"] });
      setForm(EMPTY);
      setKeyEdited(false);
      onClose();
      onCreated?.(team);
    },
  });

  const fieldErrors = mutation.error instanceof ApiError ? mutation.error.fieldErrors : {};
  const code = mutation.error instanceof ApiError ? mutation.error.code : "";

  function submit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    if (!mutation.isPending && form.name.trim() && form.key.trim()) mutation.mutate();
  }

  return (
    <Dialog
      open={open}
      onClose={() => {
        mutation.reset();
        onClose();
      }}
      title="New team"
      description="Teams are groups of people. Adding a team to a project does not add its people."
    >
      <form onSubmit={submit} className="space-y-4" noValidate>
        {mutation.isError &&
          Object.keys(fieldErrors).length === 0 &&
          code !== "TEAM_NAME_ALREADY_EXISTS" &&
          code !== "TEAM_KEY_ALREADY_EXISTS" && <FormAlert>{getErrorMessage(mutation.error)}</FormAlert>}

        <TextField
          label="Name"
          required
          maxLength={150}
          value={form.name}
          onChange={(e) =>
            setForm({ ...form, name: e.target.value, key: keyEdited ? form.key : toKey(e.target.value) })
          }
          error={fieldErrors.name ?? (code === "TEAM_NAME_ALREADY_EXISTS" ? getErrorMessage(mutation.error) : undefined)}
        />
        <TextField
          label="Key"
          required
          maxLength={50}
          hint="Short identifier, for example BACKEND."
          value={form.key}
          onChange={(e) => {
            setKeyEdited(true);
            setForm({ ...form, key: toKey(e.target.value) });
          }}
          error={fieldErrors.key ?? (code === "TEAM_KEY_ALREADY_EXISTS" ? getErrorMessage(mutation.error) : undefined)}
        />
        <div>
          <label htmlFor="team-description" className="mb-1.5 block text-xs font-medium text-[var(--muted)]">
            Purpose
          </label>
          <textarea
            id="team-description"
            rows={3}
            maxLength={5000}
            value={form.description}
            onChange={(e) => setForm({ ...form, description: e.target.value })}
            className="w-full rounded-xl border border-[var(--border)] bg-[var(--surface-elevated)] px-3 py-2 text-sm outline-none focus:border-[var(--primary)] focus:ring-2 focus:ring-[var(--primary)]/30"
          />
        </div>

        <div className="flex justify-end gap-2 pt-2">
          <Button type="button" variant="ghost" onClick={onClose}>
            Cancel
          </Button>
          <Button type="submit" disabled={mutation.isPending || !form.name.trim() || !form.key.trim()}>
            {mutation.isPending ? "Creating…" : "Create team"}
          </Button>
        </div>
      </form>
    </Dialog>
  );
}
