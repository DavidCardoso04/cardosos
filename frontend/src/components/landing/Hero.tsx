"use client";

import type { Profile } from "@/lib/api/types";
import { useLocale } from "@/lib/i18n/LocaleProvider";
import { SocialChips } from "@/components/layout/SocialChips";
import { SourceUnavailable } from "@/components/layout/SourceUnavailable";

export function Hero({ profile }: { profile: Profile | null }) {
  const { t } = useLocale();

  return (
    <header className="relative mx-auto max-w-[1560px] px-[clamp(20px,3.4vw,56px)]">
      <h1 className="mt-[clamp(64px,10.4vw,132px)] whitespace-nowrap text-center font-display text-hero text-ink">
        <span className="text-transparent [-webkit-text-stroke:1.5px_#14161b]">DAVID</span> CARDOSO
      </h1>

      <div className="mt-[clamp(80px,19vw,256px)] flex flex-wrap items-end justify-between gap-x-12 gap-y-9 pb-10">
        <div className="max-w-[420px] flex-[1_1_320px]">
          {/* O nome fica sempre — e a unica coisa que nao depende de dados. O cargo e a
              linha vem da base de dados, e sem eles o site diz que nao conseguiu ler. */}
          {profile ? (
            <>
              <h2 className="mb-2.5 font-display text-[21px] font-semibold leading-[1.2] tracking-[-0.01em]">
                {profile.role}
              </h2>
              <p className="mb-[22px] font-body text-body text-ink-soft text-pretty">{profile.heroLine}</p>
            </>
          ) : (
            <div className="mb-[22px]">
              <SourceUnavailable source="api" />
            </div>
          )}
          <a
            href="#projetos"
            className="inline-flex items-center gap-2 rounded-pill bg-accent px-5 py-[13px] font-body text-nav font-medium text-white hover:bg-accent-deep"
          >
            {t.hero.cta}
            <span aria-hidden="true" className="text-[11px]">↗</span>
          </a>
        </div>

        <div className="flex flex-col items-end gap-[9px]">
          <SocialChips minWidth />
        </div>
      </div>
    </header>
  );
}
