"use client";

import { useState } from "react";
import type { ProjectSummary } from "@/lib/api/types";
import { useLocale } from "@/lib/i18n/LocaleProvider";
import { SectionShell } from "@/components/layout/SectionShell";
import { SourceRail } from "@/components/layout/SourceRail";
import { ProjectGrid } from "@/components/portfolio/ProjectGrid";
import { SourceUnavailable } from "@/components/layout/SourceUnavailable";
import { LocaleLink } from "@/components/layout/LocaleLink";
import { editorialFor } from "@/lib/data/projectEditorial";

type Filter = "all" | "done" | "wip";

export function ProjectsSection({
  projects,
  unavailable = false,
}: {
  projects: ProjectSummary[];
  unavailable?: boolean;
}) {
  const { t } = useLocale();
  const [filter, setFilter] = useState<Filter>("all");

  const visible =
    filter === "all" ? projects : projects.filter((p) => editorialFor(p.slug)?.category === filter);

  const filters: Filter[] = ["all", "done", "wip"];

  return (
    <SectionShell
      id="projetos"
      label={t.projects.label}
      action={
        <LocaleLink
          href="/projetos"
          className="inline-flex items-center gap-[7px] border-b border-hairline-strong pb-0.5 font-body text-[13px] font-medium text-ink hover:border-accent hover:text-accent"
        >
          {t.projects.all}
          <span aria-hidden="true" className="text-[11px]">↗</span>
        </LocaleLink>
      }
    >
      <div className="mb-7 flex flex-wrap items-center justify-between gap-6">
        <div className="flex gap-2">
          {filters.map((key) => (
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
        <SourceRail label={t.projects.rail} />
      </div>

      {unavailable ? (
        <SourceUnavailable source="github api" />
      ) : (
        <ProjectGrid projects={visible} emptyLabel={t.projects.empty} badges={t.projects.badges} />
      )}
    </SectionShell>
  );
}
