"use client";

import { useLocale } from "@/lib/i18n/LocaleProvider";
import { SourceRail } from "@/components/layout/SourceRail";

export function NowCard() {
  const { t } = useLocale();

  return (
    <div className="max-w-[440px] flex-[1_1_340px] rounded-card border border-hairline bg-surface px-6 pb-5 pt-[22px]">
      <div className="mb-1.5 flex items-center justify-between">
        <span className="font-display text-[15px] font-bold tracking-[0.14em]">{t.now.title}</span>
        <span className="flex items-center gap-1.5 font-mono text-[10.5px] text-ink-faint">
          <span
            aria-hidden="true"
            className="h-1.5 w-1.5 rounded-full bg-accent"
            style={{ animation: "live-pulse 2.4s ease-in-out infinite" }}
          />
          {t.now.updated}
        </span>
      </div>

      <div className="border-b border-hairline pb-3.5">
        <SourceRail label={t.now.rail} />
      </div>

      <div className="flex flex-col">
        {t.now.rows.map((row) => (
          <div key={row.source} className="flex flex-col gap-[5px] border-b border-hairline py-[15px]">
            <div className="flex items-center gap-[7px]">
              <span aria-hidden="true" className="h-[5px] w-[5px] rounded-full bg-accent" />
              <span className="font-mono text-[10px] uppercase tracking-[0.09em] text-ink-faint">{row.label}</span>
              <span className="flex-1" />
              <span className="font-mono text-[10px] text-ink-ghost">{row.source}</span>
            </div>
            <span className="font-mono text-[14px] font-medium tracking-[-0.01em] text-ink">{row.value}</span>
            <span className="font-mono text-[11px] text-ink-soft">{row.meta}</span>
          </div>
        ))}
      </div>

      <p className="mt-3.5 font-mono text-mono-data text-ink-ghost">{t.now.note}</p>
    </div>
  );
}
