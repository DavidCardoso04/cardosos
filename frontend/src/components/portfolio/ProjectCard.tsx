import Link from "next/link";
import type { ProjectSummary } from "@/lib/api/types";
import { LanguageBar } from "./LanguageBar";

export function ProjectCard({ project }: { project: ProjectSummary }) {
  return (
    <Link
      href={`/projetos/${project.slug}`}
      className="flex flex-col gap-3 rounded-lg border border-hairline bg-surface p-5 transition-colors hover:border-azulejo focus-visible:outline focus-visible:outline-2 focus-visible:outline-azulejo"
    >
      <h3 className="font-display text-display-md text-ink">{project.name}</h3>
      {project.description && (
        <p className="line-clamp-2 text-body-sm text-ink-soft">{project.description}</p>
      )}
      <LanguageBar languages={project.languages} />
      <p className="font-mono text-mono-data text-ink-faint">
        ★ {project.stars} ⑂ {project.forks}
        {project.pushedAt && <> · {new Date(project.pushedAt).toLocaleDateString("pt-PT")}</>}
      </p>
    </Link>
  );
}
