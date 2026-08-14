"use client";

import type { ProjectSummary } from "@/lib/api/types";
import { useLocale } from "@/lib/i18n/LocaleProvider";
import { SourceRail } from "@/components/layout/SourceRail";
import { ProjectGrid } from "./ProjectGrid";

export function ProjectsIndex({ projects }: { projects: ProjectSummary[] }) {
  const { t } = useLocale();

  return (
    <div className="mx-auto max-w-[1560px] px-[clamp(20px,3.4vw,56px)] py-14">
      <h1 className="mb-4 font-display text-section">
        <span className="text-ink-ghost">/</span>
        {t.projects.label}
      </h1>
      <div className="mb-8">
        <SourceRail label={t.projects.rail} />
      </div>
      <ProjectGrid projects={projects} emptyLabel={t.projects.empty} badges={t.projects.badges} />
    </div>
  );
}
