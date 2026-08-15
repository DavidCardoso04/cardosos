"use client";

import { useLocale } from "@/lib/i18n/LocaleProvider";
import { PageHeader } from "@/components/layout/PageHeader";
import { SourceRail } from "@/components/layout/SourceRail";
import { EXPERIENCE, entryDuration, entryRange, totalExperience } from "@/lib/data/experience";

export function ExperienceDetail() {
  const { locale, t } = useLocale();

  return (
    <div className="mx-auto max-w-[1120px] px-[clamp(20px,3.4vw,56px)] py-14">
      <PageHeader
        label={t.exp.label}
        lead={t.pages.expLead}
        rail={<SourceRail label={t.exp.rail} />}
        action={
          <span className="font-mono text-[13px] font-medium tracking-[0.02em] text-ink-soft">
            {totalExperience(locale)}
          </span>
        }
      />

      <div className="flex flex-col">
        {EXPERIENCE.map((entry) => (
          <div
            key={entry.company}
            className="flex flex-wrap items-center justify-between gap-x-6 gap-y-3.5 border-t border-hairline py-8"
          >
            <div>
              <h2 className="mb-[5px] font-display text-job-title">{entry.company}</h2>
              <p className="font-body text-[14px] leading-[1.4] text-ink-soft">{entry.role[locale]}</p>
            </div>
            <div className="flex items-center gap-3">
              {entry.end === null && (
                <span className="rounded-chip bg-accent px-2 py-[5px] font-mono text-[9.5px] font-medium uppercase tracking-[0.1em] text-white">
                  {t.exp.nowTag}
                </span>
              )}
              <span className="whitespace-nowrap font-mono text-[12.5px] text-ink-soft">
                {entryRange(entry, locale)}
              </span>
              <span className="min-w-[62px] whitespace-nowrap text-right font-mono text-[12.5px] text-ink-faint">
                {entryDuration(entry, locale)}
              </span>
            </div>
          </div>
        ))}
        <div className="border-t border-hairline" />
      </div>

      <p className="mt-5 font-mono text-mono-data tracking-[0.02em] text-ink-faint">{t.exp.note}</p>
    </div>
  );
}
