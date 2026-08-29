import { getProjects, isUnreachable } from "@/lib/api/client";
import { ProjectsIndex } from "@/components/portfolio/ProjectsIndex";

export const metadata = { title: "Projetos — David Cardoso" };

export default async function ProjectsIndexPage({ params }: { params: Promise<{ locale: string }> }) {
  const { locale } = await params;
  const result = await getProjects({ locale });
  return <ProjectsIndex projects={result.ok ? result.data : []} unavailable={isUnreachable(result)} />;
}
