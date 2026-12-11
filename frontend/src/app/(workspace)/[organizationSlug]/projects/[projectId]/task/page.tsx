import { redirect } from "next/navigation";

/** Tasks live on the project page; this legacy route only forwards there. */
export default async function ProjectTaskRedirect({
  params,
}: {
  params: Promise<{ organizationSlug: string; projectId: string }>;
}) {
  const { organizationSlug, projectId } = await params;
  redirect(`/${organizationSlug}/projects/${projectId}`);
}
