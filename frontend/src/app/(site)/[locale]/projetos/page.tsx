import { getProjects, isUnreachable } from "@/lib/api/client";
import { ProjectsIndex } from "@/components/portfolio/ProjectsIndex";

export const metadata = { title: "Projetos — David Cardoso" };

export default async function ProjectsIndexPage() {
  const result = await getProjects();
  return <ProjectsIndex projects={result.ok ? result.data : []} unavailable={isUnreachable(result)} />;
}
