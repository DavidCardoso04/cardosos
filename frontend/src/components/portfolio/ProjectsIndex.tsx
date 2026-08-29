"use client";

import { useState } from "react";
import type { ProjectStatus, ProjectSummary } from "@/lib/api/types";
import { useLocale } from "@/lib/i18n/LocaleProvider";
import { PageHeader } from "@/components/layout/PageHeader";
import { SourceRail } from "@/components/layout/SourceRail";
import { SourceUnavailable } from "@/components/layout/SourceUnavailable";
import { ProjectGrid } from "./ProjectGrid";

type Filter = "all" | ProjectStatus;

const FILTROS: Filter[] = ["all", "DONE", "IN_PROGRESS", "STARTING", "PENDING"];

export function ProjectsIndex({
  projects,
  unavailable = false,
}: {
  projects: ProjectSummary[];
  unavailable?: boolean;
}) {
  const { t } = useLocale();
  const [filter, setFilter] = useState<Filter>("all");
  const visible = filter === "all" ? projects : projects.filter((p) => p.status === filter);

  // max-w maior que as outras páginas de propósito: a grelha de cartões precisa da
  // largura, ao contrário de texto corrido.
  return (
    <div className="mx-auto max-w-[1560px] px-[clamp(20px,3.4vw,56px)] py-14">
      <PageHeader label={t.projects.label} rail={<SourceRail label={t.projects.rail} />} />

      <div className="mb-7 flex flex-wrap gap-2">
        {FILTROS.map((key) => (
          <button
            key={key}
            type="button"
            onClick={() => setFilter(key)}
            className={`cursor-pointer rounded-pill border px-[15px] py-2 font-body text-[12.5px] font-medium ${
              filter === key
                ? "border-ink bg-ink text-paper"
                : "border-hairline-strong bg-transparent text-ink/[0.7]"
            }`}
          >
            {t.projects.filters[key]}
          </button>
        ))}
      </div>
      {/* headingLevel=2: aqui os cartões vêm logo a seguir ao h1 da página, sem secção
          h2 pelo meio como na capa. */}
      {unavailable ? (
        <SourceUnavailable source="github api" />
      ) : (
        <ProjectGrid
          projects={visible}
          emptyLabel={t.projects.empty}
          badges={t.projects.badges}
          headingLevel={2}
        />
      )}
    </div>
  );
}
