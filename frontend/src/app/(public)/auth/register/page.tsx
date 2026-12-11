"use client";

import { Suspense, useState, type FormEvent } from "react";
import Link from "next/link";
import { useRouter, useSearchParams } from "next/navigation";

import { AuthCard } from "@/components/forms/AuthCard";
import { FormAlert } from "@/components/forms/FormAlert";
import { TextField } from "@/components/forms/TextField";
import { Button } from "@/components/ui/Button";
import { authApi } from "@/features/auth/api";
import { ApiError, getErrorMessage } from "@/lib/api/error";
import type { FieldErrors } from "@/lib/api/types";
import { safeNext } from "@/lib/navigation";

const EMPTY = {
  firstName: "",
  lastName: "",
  username: "",
  email: "",
  password: "",
};

function RegisterForm() {
  const router = useRouter();
  const nextPath = safeNext(useSearchParams().get("next"));
  const [form, setForm] = useState(EMPTY);
  const [fieldErrors, setFieldErrors] = useState<FieldErrors>({});
  const [error, setError] = useState<string | null>(null);
  const [busy, setBusy] = useState(false);

  const set = (key: keyof typeof EMPTY) => (value: string) =>
    setForm((current) => ({ ...current, [key]: value }));

  async function handleSubmit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    if (busy) return;

    setBusy(true);
    setError(null);
    setFieldErrors({});

    try {
      await authApi.register({
        email: form.email.trim(),
        username: form.username.trim(),
        password: form.password,
        firstName: form.firstName.trim(),
        lastName: form.lastName.trim() || undefined,
      });
      router.push(
        `/auth/verify-email?email=${encodeURIComponent(form.email.trim())}${
          nextPath ? `&next=${encodeURIComponent(nextPath)}` : ""
        }`,
      );
    } catch (err) {
      if (err instanceof ApiError) {
        setFieldErrors(err.fieldErrors);
        // Map known conflict codes onto the offending field.
        if (err.code === "EMAIL_ALREADY_EXISTS") {
          setFieldErrors({ email: err.message });
        } else if (err.code === "USERNAME_ALREADY_EXISTS") {
          setFieldErrors({ username: err.message });
        } else if (Object.keys(err.fieldErrors).length === 0) {
          setError(err.message);
        }
      } else {
        setError(getErrorMessage(err));
      }
    } finally {
      setBusy(false);
    }
  }

  return (
    <AuthCard
      title="Create your account"
      description="You will verify your email next."
      footer={
        <>
          Already have an account?{" "}
          <Link href="/auth/login" className="text-[var(--primary)] hover:underline">
            Sign in
          </Link>
        </>
      }
    >
      <form onSubmit={handleSubmit} className="space-y-4" noValidate>
        {error && <FormAlert>{error}</FormAlert>}

        <div className="grid gap-4 sm:grid-cols-2">
          <TextField
            label="First name"
            autoComplete="given-name"
            required
            value={form.firstName}
            onChange={(e) => set("firstName")(e.target.value)}
            error={fieldErrors.firstName}
          />
          <TextField
            label="Last name"
            autoComplete="family-name"
            value={form.lastName}
            onChange={(e) => set("lastName")(e.target.value)}
            error={fieldErrors.lastName}
          />
        </div>

        <TextField
          label="Username"
          autoComplete="username"
          required
          hint="3–50 characters: letters, numbers and underscores."
          value={form.username}
          onChange={(e) => set("username")(e.target.value)}
          error={fieldErrors.username}
        />

        <TextField
          label="Email"
          type="email"
          autoComplete="email"
          required
          value={form.email}
          onChange={(e) => set("email")(e.target.value)}
          error={fieldErrors.email}
        />

        <TextField
          label="Password"
          type="password"
          autoComplete="new-password"
          required
          hint="At least 8 characters."
          value={form.password}
          onChange={(e) => set("password")(e.target.value)}
          error={fieldErrors.password}
        />

        <Button
          type="submit"
          size="lg"
          className="w-full"
          disabled={
            busy ||
            !form.firstName ||
            !form.username ||
            !form.email ||
            form.password.length < 8
          }
        >
          {busy ? "Creating account…" : "Create account"}
        </Button>
      </form>
    </AuthCard>
  );
}


export default function RegisterPage() {
  return (
    <Suspense fallback={null}>
      <RegisterForm />
    </Suspense>
  );
}
