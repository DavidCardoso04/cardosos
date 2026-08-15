"use client";

import { useLocale } from "@/lib/i18n/LocaleProvider";
import { LINKEDIN_URL } from "@/lib/data/socials";

export function CtaSection() {
  const { t } = useLocale();

  return (
    <section className="relative overflow-hidden bg-nightfall pb-[clamp(86px,11vw,132px)] pt-[clamp(84px,11vw,128px)] text-center text-paper">
      <div
        aria-hidden="true"
        className="pointer-events-none absolute inset-x-0 top-14 z-0 whitespace-nowrap text-center font-display text-watermark text-paper/[0.06]"
      >
        {t.cta.label}
      </div>

      <div className="relative z-[1] mx-auto max-w-[1000px] px-[clamp(20px,3.4vw,56px)]">
        <h2 className="mb-8 font-display text-cta text-balance">{t.cta.title}</h2>
        <a
          href={LINKEDIN_URL}
          className="inline-flex items-center gap-[9px] rounded-pill bg-paper px-[26px] py-4 font-body text-[15px] font-medium text-ink hover:bg-accent hover:text-paper"
        >
          {t.cta.button}
          <span aria-hidden="true" className="text-[12px]">↗</span>
        </a>
        <p className="mt-[18px] font-mono text-[12px] tracking-[0.02em] text-paper-faint">{t.cta.handle}</p>
      </div>
    </section>
  );
}
