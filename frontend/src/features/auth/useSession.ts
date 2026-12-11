"use client";

import { useEffect, useSyncExternalStore } from "react";
import { useRouter } from "next/navigation";
import { session, type SessionState } from "@/lib/auth/session";

export function useSession(): SessionState {
  return useSyncExternalStore(
    session.subscribe,
    session.getState,
    session.getServerState,
  );
}

/** For pages that need a signed-in user: sends anonymous visitors to login. */
export function useRequireSession(): SessionState {
  const state = useSession();
  const router = useRouter();

  useEffect(() => {
    if (state.status === "anonymous") {
      router.replace("/auth/login");
    }
  }, [state.status, router]);

  return state;
}
