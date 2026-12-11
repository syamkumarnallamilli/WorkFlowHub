import { redirect } from "next/navigation";

/** Organization creation lives at /auth/create-organization. */
export default function OrganizationRedirect() {
  redirect("/auth/create-organization");
}
