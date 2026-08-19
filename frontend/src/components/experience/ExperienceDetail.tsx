"use client";

import type { Experience } from "@/lib/api/types";
import { useLocale } from "@/lib/i18n/LocaleProvider";
import { PageHeader } from "@/components/layout/PageHeader";
import { SourceRail } from "@/components/layout/SourceRail";
import { SourceUnavailable } from "@/components/layout/SourceUnavailable";
import { entryRange, formatDuration, totalExperience } from "@/lib/utils/duration";

export function ExperienceDetail({
  experiences,
  unavailable = false,
}: {
  experiences: Experience[];
  unavailable?: boolean;
}) {
  const { locale, t } = useLocale();

  return (
    <div className="mx-auto max-w-[1120px] px-[clamp(20px,3.4vw,56px)] py-14">
      <PageHeader
        label={t.exp.label}
        lead={t.pages.expLead}
        rail={<SourceRail label={t.exp.rail} />}
        action={
          // Sem dados, o total nao aparece: "total 0m" seria uma afirmacao falsa.
          unavailable ? undefined : (
            <span className="font-mono text-[13px] font-medium tracking-[0.02em] text-ink-soft">
              {totalExperience(experiences, locale)}
            </span>
          )
        }
      />

      {unavailable ? (
        <SourceUnavailable source="api" />
      ) : experiences.length === 0 ? (
        <p className="font-body text-ink-soft">{t.exp.empty}</p>
      ) : (
        <div className="flex flex-col">
          {experiences.map((entry) => (
            <div key={entry.organization + entry.startDate} className="border-t border-hairline py-8">
              <div className="flex flex-wrap items-start justify-between gap-x-6 gap-y-3">
                <div>
                  <h2 className="mb-[5px] font-display text-job-title">{entry.organization}</h2>
                  <p className="font-body text-[14px] leading-[1.4] text-ink-soft">{entry.role}</p>
                  {entry.location && (
                    <p className="mt-1 font-mono text-mono-data text-ink-faint">{entry.location}</p>
                  )}
                </div>
                <div className="flex items-center gap-3">
                  {entry.current && (
                    <span className="rounded-chip bg-accent px-2 py-[5px] font-mono text-[9.5px] font-medium uppercase tracking-[0.1em] text-white">
                      {t.exp.nowTag}
                    </span>
                  )}
                  <span className="rounded-chip border border-hairline px-2 py-[5px] font-mono text-[9.5px] uppercase tracking-[0.08em] text-ink-faint">
                    {t.exp.kinds[entry.kind]}
                  </span>
                  <span className="whitespace-nowrap font-mono text-[12.5px] text-ink-soft">
                    {entryRange(entry, locale)}
                  </span>
                  <span className="min-w-[62px] whitespace-nowrap text-right font-mono text-[12.5px] text-ink-faint">
                    {formatDuration(entry.durationMonths, locale)}
                  </span>
                </div>
              </div>

              {/* Sem descrição, não se inventa texto: a entrada mostra só o que existe. */}
              {entry.description && (
                <p className="mt-4 max-w-[80ch] font-body text-[15px] leading-[1.6] text-ink/[0.82] text-pretty">
                  {entry.description}
                </p>
              )}
            </div>
          ))}
          <div className="border-t border-hairline" />
        </div>
      )}

      <p className="mt-5 font-mono text-mono-data tracking-[0.02em] text-ink-faint">{t.exp.note}</p>
    </div>
  );
}
