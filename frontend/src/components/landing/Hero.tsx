"use client";

import { useLocale } from "@/lib/i18n/LocaleProvider";
import { SOCIALS } from "@/lib/data/socials";

export function Hero() {
  const { t } = useLocale();

  return (
    <header className="relative mx-auto max-w-[1560px] px-[clamp(20px,3.4vw,56px)]">
      <h1 className="mt-[clamp(64px,10.4vw,132px)] whitespace-nowrap text-center font-display text-hero text-ink">
        <span className="text-transparent [-webkit-text-stroke:1.5px_#14161b]">DAVID</span> CARDOSO
      </h1>

      <div className="mt-[clamp(80px,19vw,256px)] flex flex-wrap items-end justify-between gap-x-12 gap-y-9 pb-10">
        <div className="max-w-[420px] flex-[1_1_320px]">
          <h2 className="mb-2.5 font-display text-[21px] font-semibold leading-[1.2] tracking-[-0.01em]">
            {t.hero.role}
          </h2>
          <p className="mb-[22px] font-body text-body text-ink-soft text-pretty">{t.hero.line}</p>
          <a
            href="#projetos"
            className="inline-flex items-center gap-2 rounded-pill bg-accent px-5 py-[13px] font-body text-nav font-medium text-white hover:bg-accent-deep"
          >
            {t.hero.cta}
            <span aria-hidden="true" className="text-[11px]">↗</span>
          </a>
        </div>

        <div className="flex flex-col items-end gap-[9px]">
          {SOCIALS.map((social) => (
            <a
              key={social.tag}
              href={social.url}
              className="flex min-w-[148px] items-center gap-2.5 rounded-pill border border-hairline bg-surface py-2 pl-2.5 pr-[15px] font-body text-[13px] font-medium text-ink hover:border-accent hover:text-accent"
            >
              <span
                aria-hidden="true"
                className="flex h-5 w-5 items-center justify-center rounded-chip border border-hairline-strong font-mono text-[8.5px] font-medium text-ink-soft"
              >
                {social.tag}
              </span>
              {social.name}
            </a>
          ))}
        </div>
      </div>
    </header>
  );
}
