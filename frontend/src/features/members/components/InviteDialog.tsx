"use client";

import { useState, type FormEvent } from "react";
import { useMutation, useQueryClient } from "@tanstack/react-query";

import { Dialog } from "@/components/ui/Dialog";
import { Button } from "@/components/ui/Button";
import { TextField } from "@/components/forms/TextField";
import { SelectField } from "@/components/forms/SelectField";
import { FormAlert } from "@/components/forms/FormAlert";
import { ApiError, getErrorMessage } from "@/lib/api/error";
import { memberApi, type Invitation } from "../api";

interface InviteDialogProps {
  organizationId: number;
  open: boolean;
  onClose: () => void;
}

export function InviteDialog({ organizationId, open, onClose }: InviteDialogProps) {
  const queryClient = useQueryClient();
  const [email, setEmail] = useState("");
  const [role, setRole] = useState<Invitation["role"]>("MEMBER");

  const mutation = useMutation({
    mutationFn: () => memberApi.invite(organizationId, { email: email.trim(), role }),
    onSuccess: () => {
      void queryClient.invalidateQueries({ queryKey: ["invitations", organizationId] });
      setEmail("");
      setRole("MEMBER");
      onClose();
    },
  });

  const fieldErrors = mutation.error instanceof ApiError ? mutation.error.fieldErrors : {};

  function submit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    if (!mutation.isPending && email.trim()) mutation.mutate();
  }

  return (
    <Dialog
      open={open}
      onClose={() => {
        mutation.reset();
        onClose();
      }}
      title="Invite a person"
      description="They receive an email link. Accepting it makes them a member of this organization."
    >
      <form onSubmit={submit} className="space-y-4" noValidate>
        {mutation.isError && Object.keys(fieldErrors).length === 0 && (
          <FormAlert>{getErrorMessage(mutation.error)}</FormAlert>
        )}

        <TextField
          label="Email"
          type="email"
          required
          autoComplete="off"
          value={email}
          onChange={(e) => setEmail(e.target.value)}
          error={fieldErrors.email}
        />

        <SelectField
          label="Role"
          value={role}
          onChange={(e) => setRole(e.target.value as Invitation["role"])}
          error={fieldErrors.role}
          options={[
            { value: "MEMBER", label: "Member" },
            { value: "MANAGER", label: "Manager" },
            { value: "ORG_ADMIN", label: "Administrator" },
          ]}
        />

        <div className="flex justify-end gap-2 pt-2">
          <Button type="button" variant="ghost" onClick={onClose}>
            Cancel
          </Button>
          <Button type="submit" disabled={mutation.isPending || !email.trim()}>
            {mutation.isPending ? "Sending…" : "Send invitation"}
          </Button>
        </div>
      </form>
    </Dialog>
  );
}
