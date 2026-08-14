"use client";

import { useLocale } from "@/lib/i18n/LocaleProvider";
import { SectionShell } from "@/components/layout/SectionShell";
import { SourceRail } from "@/components/layout/SourceRail";
import { EXPERIENCE, entryDuration, entryRange, totalExperience } from "@/lib/data/experience";

export function ExperienceSection() {
  const { locale, t } = useLocale();

  return (
    <SectionShell
      id="experiencia"
      label={t.exp.label}
      tone="dark"
      action={
        <span className="font-mono text-[13px] font-medium tracking-[0.02em] text-paper/[0.7]">
          {totalExperience(locale)}
        </span>
      }
      rail={<SourceRail label={t.exp.rail} tone="dark" />}
    >
      <div className="flex flex-col">
        {EXPERIENCE.map((entry) => (
          <div
            key={entry.company}
            className="flex flex-wrap items-center justify-between gap-x-6 gap-y-3.5 border-t border-hairline-dark py-[26px]"
          >
            <div>
              <h3 className="mb-[5px] font-display text-job-title">{entry.company}</h3>
              <p className="font-body text-[14px] leading-[1.4] text-paper-soft">{entry.role[locale]}</p>
            </div>
            <div className="flex items-center gap-3">
              {entry.end === null && (
                <span className="rounded-chip bg-accent px-2 py-[5px] font-mono text-[9.5px] font-medium uppercase tracking-[0.1em] text-white">
                  {t.exp.nowTag}
                </span>
              )}
              <span className="whitespace-nowrap font-mono text-[12.5px] text-paper/[0.72]">
                {entryRange(entry, locale)}
              </span>
              <span className="min-w-[62px] whitespace-nowrap text-right font-mono text-[12.5px] text-paper-faint">
                {entryDuration(entry, locale)}
              </span>
            </div>
          </div>
        ))}
        <div className="border-t border-hairline-dark" />
      </div>

      <p className="mt-5 font-mono text-mono-data tracking-[0.02em] text-paper/[0.32]">{t.exp.note}</p>
    </SectionShell>
  );
}
