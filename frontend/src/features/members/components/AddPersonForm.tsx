"use client";

import { useState } from "react";
import { Button } from "@/components/ui/Button";
import { SelectField } from "@/components/forms/SelectField";
import { fullName, type OrganizationMember } from "../api";

interface AddPersonFormProps {
  label: string;
  candidates: OrganizationMember[];
  busy: boolean;
  error?: string | null;
  onAdd: (userId: number) => void;
}

/** Pick an ACTIVE organization member who is not yet in the list, then add them. */
export function AddPersonForm({ label, candidates, busy, error, onAdd }: AddPersonFormProps) {
  const [selected, setSelected] = useState("");

  if (candidates.length === 0) {
    return <p className="text-xs text-[var(--muted)]">Everyone eligible has been added.</p>;
  }

  return (
    <form
      className="flex flex-col gap-3 sm:flex-row sm:items-end"
      onSubmit={(event) => {
        event.preventDefault();
        if (selected && !busy) {
          onAdd(Number(selected));
          setSelected("");
        }
      }}
    >
      <div className="min-w-0 flex-1">
        <SelectField
          label={label}
          value={selected}
          onChange={(e) => setSelected(e.target.value)}
          placeholder="Select a person…"
          error={error ?? undefined}
          options={candidates.map((m) => ({
            value: String(m.userId),
            label: `${fullName(m)} — ${m.email}`,
          }))}
        />
      </div>
      <Button type="submit" disabled={!selected || busy}>
        {busy ? "Adding…" : "Add"}
      </Button>
    </form>
  );
}
