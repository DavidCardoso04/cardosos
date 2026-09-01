import type { ProjectStatus, ProjectSummary } from "@/lib/api/types";
import { ProjectCard } from "./ProjectCard";

type ProjectGridProps = {
  projects: ProjectSummary[];
  emptyLabel: string;
  badges: Record<ProjectStatus, string>;
  /** Ver a nota em ProjectCard: depende de haver ou não uma secção h2 por cima. */
  headingLevel?: 2 | 3;
};

export function ProjectGrid({ projects, emptyLabel, badges, headingLevel }: ProjectGridProps) {
  if (projects.length === 0) {
    return <p className="font-body text-ink-soft">{emptyLabel}</p>;
  }

  return (
    <div className="grid grid-cols-[repeat(auto-fit,minmax(min(100%,340px),1fr))] gap-[26px]">
      {projects.map((project) => (
        <ProjectCard key={project.slug} project={project} badges={badges} headingLevel={headingLevel} />
      ))}
    </div>
  );
}
