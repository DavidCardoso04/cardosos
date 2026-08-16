"use client";

import type { ProjectSummary } from "@/lib/api/types";
import { useLocale } from "@/lib/i18n/LocaleProvider";
import { PageHeader } from "@/components/layout/PageHeader";
import { SourceRail } from "@/components/layout/SourceRail";
import { ProjectGrid } from "./ProjectGrid";

export function ProjectsIndex({ projects }: { projects: ProjectSummary[] }) {
  const { t } = useLocale();

  // max-w maior que as outras páginas de propósito: a grelha de cartões precisa da
  // largura, ao contrário de texto corrido.
  return (
    <div className="mx-auto max-w-[1560px] px-[clamp(20px,3.4vw,56px)] py-14">
      <PageHeader label={t.projects.label} rail={<SourceRail label={t.projects.rail} />} />
      <ProjectGrid projects={projects} emptyLabel={t.projects.empty} badges={t.projects.badges} />
    </div>
  );
}
