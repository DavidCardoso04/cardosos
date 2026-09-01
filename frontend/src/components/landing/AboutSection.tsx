"use client";

import { LocaleLink } from "@/components/layout/LocaleLink";
import type { ApiResult, CodingStats, ContributionCalendar, Profile } from "@/lib/api/types";
import { useLocale } from "@/lib/i18n/LocaleProvider";
import { SectionShell } from "@/components/layout/SectionShell";
import { NowCard } from "./NowCard";
import { ActivityStrip } from "./ActivityStrip";
import { SourceUnavailable } from "@/components/layout/SourceUnavailable";

export function AboutSection({
  coding,
  profile,
  contributions,
}: {
  coding: ApiResult<CodingStats>;
  profile: Profile | null;
  contributions: ContributionCalendar | null;
}) {
  const { t } = useLocale();
  // Linha em branco separa paragrafos: a biografia e um texto so na base de dados, para
  // nao obrigar a inventar um "p4" no dia em que houver um quarto paragrafo.
  const paragrafos = profile ? profile.bio.split(/\n\s*\n/).filter(Boolean) : [];

  return (
    <SectionShell id="sobre" label={t.about.label} tone="dark">
      <div className="flex flex-wrap items-start gap-[clamp(40px,5vw,80px)]">
        <div className="min-w-0 flex-[1_1_440px]">
          <div className="flex max-w-[560px] flex-col gap-[18px]">
            {profile ? (
              paragrafos.map((paragrafo, i) => (
                <p key={i} className="font-body text-lead text-paper-soft text-pretty">
                  {paragrafo}
                </p>
              ))
            ) : (
              <SourceUnavailable source="api" tone="dark" />
            )}
          </div>
          <LocaleLink
            href="/sobre"
            className="mt-7 inline-flex items-center gap-2 rounded-pill border border-hairline-dark px-[18px] py-[11px] font-body text-nav font-medium text-paper hover:border-paper hover:bg-paper hover:text-ink"
          >
            {t.about.more}
            <span aria-hidden="true">→</span>
          </LocaleLink>
        </div>
        {/* A tira de atividade vive por baixo do cartao: mesma coluna e mesma fonte,
            so que em dias em vez de numeros.

            O -mt sobe a coluna ate ao nivel do titulo "/SOBRE": sem ele os cartoes
            comecavam a par do primeiro paragrafo e sobravam 65px por baixo do botao,
            que era o desalinhamento que se via. So a partir de 900px, que e onde as
            duas colunas ficam lado a lado. */}
        <div className="flex max-w-[440px] flex-[1_1_340px] flex-col min-[900px]:-mt-12">
          <NowCard coding={coding} />
          <ActivityStrip calendar={contributions} />
        </div>
      </div>
    </SectionShell>
  );
}
