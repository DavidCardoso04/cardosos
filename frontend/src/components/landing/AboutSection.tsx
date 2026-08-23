"use client";

import { LocaleLink } from "@/components/layout/LocaleLink";
import type { ApiResult, CodingStats, LastActivity, NowPlaying } from "@/lib/api/types";
import { useLocale } from "@/lib/i18n/LocaleProvider";
import { SectionShell } from "@/components/layout/SectionShell";
import { NowCard } from "./NowCard";

export function AboutSection({
  coding,
  nowPlaying,
  lastActivity,
}: {
  coding: ApiResult<CodingStats>;
  nowPlaying: ApiResult<NowPlaying>;
  lastActivity: ApiResult<LastActivity>;
}) {
  const { t } = useLocale();

  return (
    <SectionShell id="sobre" label={t.about.label}>
      <div className="flex flex-wrap items-start gap-[clamp(40px,5vw,80px)]">
        <div className="min-w-0 flex-[1_1_440px]">
          <div className="flex max-w-[560px] flex-col gap-[18px]">
            <p className="font-body text-lead text-ink/[0.82] text-pretty">{t.about.p1}</p>
            <p className="font-body text-lead text-ink/[0.82] text-pretty">{t.about.p2}</p>
            <p className="font-body text-lead text-ink/[0.82] text-pretty">{t.about.p3}</p>
          </div>
          <LocaleLink
            href="/sobre"
            className="mt-7 inline-flex items-center gap-2 rounded-pill border border-hairline-strong px-[18px] py-[11px] font-body text-nav font-medium text-ink hover:border-ink hover:bg-ink hover:text-paper"
          >
            {t.about.more}
            <span aria-hidden="true">→</span>
          </LocaleLink>
        </div>
        <NowCard coding={coding} nowPlaying={nowPlaying} lastActivity={lastActivity} />
      </div>
    </SectionShell>
  );
}
