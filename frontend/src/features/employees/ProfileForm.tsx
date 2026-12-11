"use client";

import { useState, type FormEvent } from "react";
import { useMutation, useQueryClient } from "@tanstack/react-query";

import { Button } from "@/components/ui/Button";
import { TextField } from "@/components/forms/TextField";
import { FormAlert } from "@/components/forms/FormAlert";
import { ApiError, getErrorMessage } from "@/lib/api/error";
import {
  parseSkills,
  type EmployeeProfile,
  type UpdateEmployeeProfileInput,
} from "./api";

interface ProfileFormProps {
  profile: EmployeeProfile;
  save: (body: UpdateEmployeeProfileInput) => Promise<EmployeeProfile>;
  queryKeyToRefresh: readonly unknown[];
}

export function ProfileForm({ profile, save, queryKeyToRefresh }: ProfileFormProps) {
  const queryClient = useQueryClient();
  const [form, setForm] = useState({
    designation: profile.designation ?? "",
    department: profile.department ?? "",
    months: profile.totalExperienceMonths?.toString() ?? "",
    start: profile.employmentStartDate ?? "",
    skills: profile.skills.join(", "),
  });

  const mutation = useMutation({
    mutationFn: () =>
      save({
        designation: form.designation.trim(),
        department: form.department.trim(),
        totalExperienceMonths: form.months === "" ? undefined : Number(form.months),
        employmentStartDate: form.start || undefined,
        skills: parseSkills(form.skills),
      }),
    onSuccess: () => queryClient.invalidateQueries({ queryKey: queryKeyToRefresh }),
  });

  const fieldErrors = mutation.error instanceof ApiError ? mutation.error.fieldErrors : {};

  function submit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    if (!mutation.isPending) mutation.mutate();
  }

  return (
    <form onSubmit={submit} className="space-y-4" noValidate>
      {mutation.isError && Object.keys(fieldErrors).length === 0 && (
        <FormAlert>{getErrorMessage(mutation.error)}</FormAlert>
      )}
      {mutation.isSuccess && <FormAlert tone="success">Profile saved.</FormAlert>}

      <div className="grid gap-4 sm:grid-cols-2">
        <TextField label="Designation" maxLength={100} value={form.designation}
          onChange={(e) => setForm({ ...form, designation: e.target.value })} error={fieldErrors.designation} />
        <TextField label="Department" maxLength={100} value={form.department}
          onChange={(e) => setForm({ ...form, department: e.target.value })} error={fieldErrors.department} />
        <TextField label="Total experience (months)" type="number" min={0} max={1200} value={form.months}
          onChange={(e) => setForm({ ...form, months: e.target.value })} error={fieldErrors.totalExperienceMonths} />
        <TextField label="Employment start date" type="date" value={form.start}
          onChange={(e) => setForm({ ...form, start: e.target.value })} error={fieldErrors.employmentStartDate} />
      </div>

      <TextField
        label="Skills"
        hint="Separate with commas. Duplicates are merged."
        value={form.skills}
        onChange={(e) => setForm({ ...form, skills: e.target.value })}
        error={fieldErrors.skills}
      />

      <div className="flex justify-end">
        <Button type="submit" disabled={mutation.isPending}>
          {mutation.isPending ? "Saving…" : "Save profile"}
        </Button>
      </div>
    </form>
  );
}
