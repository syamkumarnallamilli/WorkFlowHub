"use client";

import { useEffect } from "react";
import { restoreSession } from "@/lib/api/Client";
import { session } from "@/lib/auth/session";

/**
 * Restores the session from the HttpOnly refresh cookie once per page load.
 * Renders nothing; consumers read state through useSession().
 */
export function SessionBootstrap() {
  useEffect(() => {
    if (session.getState().status === "unknown") {
      void restoreSession();
    }
  }, []);

  return null;
}
