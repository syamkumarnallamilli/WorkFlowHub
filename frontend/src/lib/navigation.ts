/**
 * Returns a same-origin path that is safe to redirect to, or null.
 * Rejects absolute URLs and protocol-relative ("//host") values so a crafted
 * ?next= parameter cannot send a user to another site (open redirect).
 */
export function safeNext(value: string | null | undefined): string | null {
  if (!value) return null;
  if (!value.startsWith("/") || value.startsWith("//")) return null;
  if (value.includes("\\")) return null;
  return value;
}
