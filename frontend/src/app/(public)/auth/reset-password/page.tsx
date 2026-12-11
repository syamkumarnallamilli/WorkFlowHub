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

function ResetPasswordForm() {
  const router = useRouter();
  const params = useSearchParams();

  const [email, setEmail] = useState(params.get("email") ?? "");
  const [otp, setOtp] = useState("");
  const [password, setPassword] = useState("");
  const [confirm, setConfirm] = useState("");
  const [fieldErrors, setFieldErrors] = useState<FieldErrors>({});
  const [error, setError] = useState<string | null>(null);
  const [busy, setBusy] = useState(false);

  const mismatch = confirm !== "" && confirm !== password;

  async function handleSubmit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    if (busy || mismatch) return;
    setBusy(true);
    setError(null);
    setFieldErrors({});

    try {
      await authApi.resetPassword({ email: email.trim(), otp, newPassword: password });
      router.replace(`/auth/login?reset=1&email=${encodeURIComponent(email.trim())}`);
    } catch (err) {
      if (err instanceof ApiError && Object.keys(err.fieldErrors).length > 0) {
        setFieldErrors(err.fieldErrors);
      } else {
        setError(getErrorMessage(err, "Could not reset your password."));
      }
      setBusy(false);
    }
  }

  return (
    <AuthCard
      title="Choose a new password"
      description="Enter the code we sent and your new password."
      footer={
        <Link href="/auth/forgot-password" className="text-[var(--primary)] hover:underline">
          Send a new code
        </Link>
      }
    >
      <form onSubmit={handleSubmit} className="space-y-4" noValidate>
        {error && <FormAlert>{error}</FormAlert>}

        <TextField
          label="Email"
          type="email"
          autoComplete="email"
          required
          value={email}
          onChange={(e) => setEmail(e.target.value)}
          error={fieldErrors.email}
        />
        <TextField
          label="6-digit code"
          inputMode="numeric"
          autoComplete="one-time-code"
          maxLength={6}
          required
          value={otp}
          onChange={(e) => setOtp(e.target.value.replace(/\D/g, ""))}
          error={fieldErrors.otp}
        />
        <TextField
          label="New password"
          type="password"
          autoComplete="new-password"
          required
          hint="8 to 72 characters."
          value={password}
          onChange={(e) => setPassword(e.target.value)}
          error={fieldErrors.newPassword}
        />
        <TextField
          label="Confirm new password"
          type="password"
          autoComplete="new-password"
          required
          value={confirm}
          onChange={(e) => setConfirm(e.target.value)}
          error={mismatch ? "Passwords do not match" : undefined}
        />

        <Button
          type="submit"
          size="lg"
          className="w-full"
          disabled={busy || otp.length !== 6 || password.length < 8 || mismatch || !email.trim()}
        >
          {busy ? "Saving…" : "Reset password"}
        </Button>
      </form>
    </AuthCard>
  );
}

export default function ResetPasswordPage() {
  return (
    <Suspense fallback={null}>
      <ResetPasswordForm />
    </Suspense>
  );
}
