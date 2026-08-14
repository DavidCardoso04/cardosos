import type { ProjectSummary } from "@/lib/api/types";
import { ProjectCard } from "./ProjectCard";

type ProjectGridProps = {
  projects: ProjectSummary[];
  emptyLabel: string;
  badges: { done: string; wip: string };
};

export function ProjectGrid({ projects, emptyLabel, badges }: ProjectGridProps) {
  if (projects.length === 0) {
    return <p className="font-body text-ink-soft">{emptyLabel}</p>;
  }

  return (
    <div className="grid grid-cols-[repeat(auto-fit,minmax(min(100%,340px),1fr))] gap-[26px]">
      {projects.map((project) => (
        <ProjectCard key={project.slug} project={project} badges={badges} />
      ))}
    </div>
  );
}
