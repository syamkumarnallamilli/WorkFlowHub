import { redirect } from "next/navigation";

/**
 * A cross-project task list needs a backend endpoint that does not exist yet
 * (tasks are only listed per project). Until then, forward to Projects.
 */
export default async function TasksRedirect({
  params,
}: {
  params: Promise<{ organizationSlug: string }>;
}) {
  const { organizationSlug } = await params;
  redirect(`/${organizationSlug}/projects`);
}
