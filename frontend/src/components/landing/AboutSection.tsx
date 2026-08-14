"use client";

import { useLocale } from "@/lib/i18n/LocaleProvider";
import { SectionShell } from "@/components/layout/SectionShell";
import { NowCard } from "./NowCard";

export function AboutSection() {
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
        </div>
        <NowCard />
      </div>
    </SectionShell>
  );
}
