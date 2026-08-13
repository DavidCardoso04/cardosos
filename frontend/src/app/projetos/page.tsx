import { getProjects } from "@/lib/api/client";
import { ProjectGrid } from "@/components/portfolio/ProjectGrid";

export const metadata = { title: "Projetos — David Cardoso" };

export default async function ProjectsIndexPage() {
  const result = await getProjects();
  const projects = result?.data ?? [];

  return (
    <div className="mx-auto max-w-[1120px] px-6 py-14">
      <h1 className="mb-8 font-display text-display-lg text-ink">Projetos</h1>
      <ProjectGrid projects={projects} />
    </div>
  );
}
