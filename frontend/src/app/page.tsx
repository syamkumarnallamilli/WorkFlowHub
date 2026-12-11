"use client";

import { useEffect } from "react";
import { useRouter } from "next/navigation";
import { useSession } from "@/features/auth/useSession";

/** Entry point: send people where they belong once the session is known. */
export default function HomePage() {
  const router = useRouter();
  const { status } = useSession();

  useEffect(() => {
    if (status === "authenticated") router.replace("/organizations");
    if (status === "anonymous") router.replace("/auth/login");
  }, [status, router]);

  return (
    <div
      role="status"
      aria-live="polite"
      className="flex min-h-screen items-center justify-center text-sm text-[var(--muted)]"
    >
      Loading…
    </div>
  );
}
