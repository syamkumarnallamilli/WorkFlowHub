"use client";

import { Suspense, useEffect, useState, type FormEvent } from "react";
import Link from "next/link";
import { useRouter, useSearchParams } from "next/navigation";

import { AuthCard } from "@/components/forms/AuthCard";
import { FormAlert } from "@/components/forms/FormAlert";
import { TextField } from "@/components/forms/TextField";
import { Button } from "@/components/ui/Button";
import { authApi } from "@/features/auth/api";
import { getErrorMessage } from "@/lib/api/error";
import { safeNext } from "@/lib/navigation";

const RESEND_COOLDOWN_SECONDS = 30;

function VerifyEmailForm() {
  const router = useRouter();
  const params = useSearchParams();

  const nextPath = safeNext(params.get("next"));
  const [email, setEmail] = useState(params.get("email") ?? "");
  const [otp, setOtp] = useState("");
  const [error, setError] = useState<string | null>(null);
  const [notice, setNotice] = useState<string | null>(null);
  const [busy, setBusy] = useState(false);
  const [cooldown, setCooldown] = useState(0);

  useEffect(() => {
    if (cooldown <= 0) return;
    const timer = window.setTimeout(() => setCooldown((s) => s - 1), 1000);
    return () => window.clearTimeout(timer);
  }, [cooldown]);

  async function handleSubmit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    if (busy) return;

    setBusy(true);
    setError(null);
    setNotice(null);

    try {
      await authApi.verifyEmail({ email: email.trim(), otp });
      router.replace(
        `/auth/login?verified=1&email=${encodeURIComponent(email.trim())}${
          nextPath ? `&next=${encodeURIComponent(nextPath)}` : ""
        }`,
      );
    } catch (err) {
      setError(getErrorMessage(err, "Verification failed. Please try again."));
    } finally {
      setBusy(false);
    }
  }

  async function handleResend() {
    if (cooldown > 0 || !email) return;

    setError(null);
    setNotice(null);
    setCooldown(RESEND_COOLDOWN_SECONDS);

    try {
      await authApi.resendVerification({ email: email.trim() });
      setNotice("If the address can be verified, a new code is on its way.");
    } catch (err) {
      setError(getErrorMessage(err, "Unable to resend the code."));
    }
  }

  return (
    <AuthCard
      title="Verify your email"
      description="Enter the 6-digit code we sent you."
      footer={
        <Link href="/auth/login" className="text-[var(--primary)] hover:underline">
          Back to sign in
        </Link>
      }
    >
      <form onSubmit={handleSubmit} className="space-y-4" noValidate>
        {error && <FormAlert>{error}</FormAlert>}
        {notice && <FormAlert tone="info">{notice}</FormAlert>}

        <TextField
          label="Email"
          type="email"
          autoComplete="email"
          required
          value={email}
          onChange={(e) => setEmail(e.target.value)}
        />

        <TextField
          label="Verification code"
          inputMode="numeric"
          autoComplete="one-time-code"
          maxLength={6}
          required
          value={otp}
          onChange={(e) => setOtp(e.target.value.replace(/\D/g, ""))}
        />

        <Button
          type="submit"
          size="lg"
          className="w-full"
          disabled={busy || otp.length !== 6 || !email}
        >
          {busy ? "Verifying…" : "Verify email"}
        </Button>

        <Button
          type="button"
          variant="ghost"
          className="w-full"
          onClick={handleResend}
          disabled={cooldown > 0 || !email}
        >
          {cooldown > 0 ? `Resend code in ${cooldown}s` : "Resend code"}
        </Button>
      </form>
    </AuthCard>
  );
}

export default function VerifyEmailPage() {
  return (
    <Suspense fallback={null}>
      <VerifyEmailForm />
    </Suspense>
  );
}
