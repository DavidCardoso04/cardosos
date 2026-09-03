"use client";

import type { Experience } from "@/lib/api/types";
import { useLocale } from "@/lib/i18n/LocaleProvider";
import { SectionShell } from "@/components/layout/SectionShell";
import { SourceRail } from "@/components/layout/SourceRail";
import { SourceUnavailable } from "@/components/layout/SourceUnavailable";
import { entryRange, formatDuration, monthYear, totalExperience } from "@/lib/utils/duration";

export function ExperienceSection({
  experiences,
  unavailable = false,
}: {
  experiences: Experience[];
  unavailable?: boolean;
}) {
  const { locale, t } = useLocale();

  return (
    <SectionShell
      id="experiencia"
      label={t.exp.label}
      tone="dark"
      action={
        // Sem dados, o total nao aparece: "total 0m" seria uma afirmacao falsa.
        unavailable ? undefined : (
          <span className="font-mono text-[13px] font-medium tracking-[0.02em] text-paper/[0.7]">
            {totalExperience(experiences, locale)}
          </span>
        )
      }
      rail={<SourceRail label={t.exp.rail} tone="dark" />}
    >
      {unavailable ? (
        // P2: a secção não desaparece por a API falhar — e diz porquê, em vez de
        // deixar entender que não há percurso nenhum.
        <SourceUnavailable source="api" tone="dark" />
      ) : experiences.length === 0 ? (
        <p className="font-body text-paper-soft">{t.exp.empty}</p>
      ) : (
        <div className="flex flex-col">
          {experiences.map((entry) => (
            <div
              key={entry.organization + entry.startDate}
              className="flex flex-wrap items-center justify-between gap-x-6 gap-y-3.5 border-t border-hairline-dark py-[26px]"
            >
              <div>
                <h3 className="mb-[5px] font-display text-job-title">{entry.organization}</h3>
                <p className="font-body text-[14px] leading-[1.4] text-paper-soft">{entry.role}</p>
              </div>
              <div className="flex items-center gap-3">
                {entry.current && (
                  <span className="rounded-chip bg-accent px-2 py-[5px] font-mono text-[9.5px] font-medium uppercase tracking-[0.1em] text-white">
                    {t.exp.nowTag}
                  </span>
                )}
                {/* Mesma regra de ExperienceDetail: uma certificação tem data de emissão,
                    não intervalo nem duração. Aqui mostrava "Mar 2026 — Agora · 6m". */}
                {entry.kind === "CERTIFICATION" ? (
                  <span className="whitespace-nowrap font-mono text-[12.5px] text-paper/[0.72]">
                    {monthYear(entry.startDate, locale)}
                  </span>
                ) : (
                  <>
                    <span className="rounded-chip border border-hairline-dark px-2 py-[5px] font-mono text-[9.5px] uppercase tracking-[0.08em] text-paper-faint">
                      {t.exp.kinds[entry.kind]}
                    </span>
                    <span className="whitespace-nowrap font-mono text-[12.5px] text-paper/[0.72]">
                      {entryRange(entry, locale)}
                    </span>
                    <span className="min-w-[62px] whitespace-nowrap text-right font-mono text-[12.5px] text-paper-faint">
                      {formatDuration(entry.durationMonths, locale)}
                    </span>
                  </>
                )}
              </div>
            </div>
          ))}
          <div className="border-t border-hairline-dark" />
        </div>
      )}

      <p className="mt-5 font-mono text-mono-data tracking-[0.02em] text-paper-faint">{t.exp.note}</p>
    </SectionShell>
  );
}
