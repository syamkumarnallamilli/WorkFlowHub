"use client";

import { Suspense, useEffect, useState, type FormEvent } from "react";
import Link from "next/link";
import { useRouter, useSearchParams } from "next/navigation";

import { AuthCard } from "@/components/forms/AuthCard";
import { FormAlert } from "@/components/forms/FormAlert";
import { TextField } from "@/components/forms/TextField";
import { Button } from "@/components/ui/Button";
import { authApi } from "@/features/auth/api";
import { useSession } from "@/features/auth/useSession";
import { ApiError, getErrorMessage } from "@/lib/api/error";
import { safeNext } from "@/lib/navigation";

function LoginForm() {
  const router = useRouter();
  const params = useSearchParams();
  const sessionState = useSession();

  const [email, setEmail] = useState(params.get("email") ?? "");
  const [password, setPassword] = useState("");
  const [error, setError] = useState<string | null>(null);
  const [busy, setBusy] = useState(false);

  const nextPath = safeNext(params.get("next"));

  useEffect(() => {
    if (sessionState.status === "authenticated") {
      router.replace(nextPath ?? "/organizations");
    }
  }, [sessionState.status, router, nextPath]);

  async function handleSubmit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    if (busy) return;

    setBusy(true);
    setError(null);

    try {
      await authApi.login({ email: email.trim(), password });
      router.replace(nextPath ?? "/organizations");
    } catch (err) {
      if (err instanceof ApiError && err.code === "EMAIL_NOT_VERIFIED") {
        router.push(
          `/auth/verify-email?email=${encodeURIComponent(email.trim())}${
            nextPath ? `&next=${encodeURIComponent(nextPath)}` : ""
          }`,
        );
        return;
      }
      setError(getErrorMessage(err, "Unable to sign in. Please try again."));
    } finally {
      setBusy(false);
    }
  }

  return (
    <AuthCard
      title="Welcome back"
      description="Sign in to your WorkFlowHub account."
      footer={
        <>
          New to WorkFlowHub?{" "}
          <Link
            href={nextPath ? `/auth/register?next=${encodeURIComponent(nextPath)}` : "/auth/register"}
            className="text-[var(--primary)] hover:underline">
            Create an account
          </Link>
        </>
      }
    >
      <form onSubmit={handleSubmit} className="space-y-4" noValidate>
        {params.get("reset") === "1" && (
          <FormAlert tone="success">
            Password updated. Sign in with your new password.
          </FormAlert>
        )}

        {params.get("verified") === "1" && (
          <FormAlert tone="success">
            Email verified. You can sign in now.
          </FormAlert>
        )}

        {error && <FormAlert>{error}</FormAlert>}

        <TextField
          label="Email"
          type="email"
          autoComplete="email"
          required
          value={email}
          onChange={(e) => setEmail(e.target.value)}
        />

        <TextField
          label="Password"
          type="password"
          autoComplete="current-password"
          required
          value={password}
          onChange={(e) => setPassword(e.target.value)}
        />

        <div className="text-right">
          <Link
            href="/auth/forgot-password"
            className="text-xs text-[var(--primary)] hover:underline"
          >
            Forgot password?
          </Link>
        </div>

        <Button type="submit" size="lg" className="w-full" disabled={busy || !email || !password}>
          {busy ? "Signing in…" : "Sign in"}
        </Button>
      </form>
    </AuthCard>
  );
}

export default function LoginPage() {
  return (
    <Suspense fallback={null}>
      <LoginForm />
    </Suspense>
  );
}
