"use client";

import { useLocale } from "@/lib/i18n/LocaleProvider";
import { SourceRail } from "@/components/layout/SourceRail";
import { SourceUnavailable } from "@/components/layout/SourceUnavailable";
import type { Experience, Profile } from "@/lib/api/types";

/**
 * Ficha de factos da página "Sobre". As três primeiras linhas são editoriais e vivem no
 * dicionário; as duas últimas vêm da base de dados, para que mudar de emprego não obrigue
 * a editar o site.
 */

/** A entrada atual mais recente que passa no filtro. null quando não há nenhuma. */
function atual(lista: Experience[], filtro: (e: Experience) => boolean): Experience | null {
  const candidatas = lista.filter((e) => e.current && filtro(e));
  if (candidatas.length === 0) return null;
  return candidatas.reduce((a, b) => (a.startDate >= b.startDate ? a : b));
}

function Linha({ label, valor }: { label: string; valor: string }) {
  return (
    <div className="flex flex-col gap-1 border-t border-hairline py-3.5 sm:flex-row sm:items-baseline sm:gap-6">
      <dt className="font-mono text-mono-label uppercase tracking-[0.13em] text-ink-faint sm:w-[128px] sm:shrink-0">
        {label}
      </dt>
      <dd className="font-body text-[15px] text-ink">{valor}</dd>
    </div>
  );
}

export function QuickFacts({
  experience,
  profile,
  unavailable = false,
}: {
  experience: Experience[];
  profile: Profile | null;
  unavailable?: boolean;
}) {
  const { t } = useLocale();
  const trabalho = atual(experience, (e) => e.professional);
  const formacao = atual(experience, (e) => e.kind === "EDUCATION");

  // Rotulos no dicionario, valores na base de dados: "base" e interface e nao muda quando
  // o David muda de cidade; "Lisboa, Portugal" e conteudo e muda.
  const editoriais: ReadonlyArray<readonly [string, string]> = profile
    ? [
        [t.about.facts.base, profile.base],
        [t.about.facts.availability, profile.availability],
        [t.about.facts.languages, profile.languages],
      ]
    : [];

  return (
    <div>
      <SourceRail label={t.about.facts.rail} />

      <dl className="mt-5 flex flex-col">
        {profile ? (
          editoriais.map(([label, valor]) => <Linha key={label} label={label} valor={valor} />)
        ) : (
          <div className="border-t border-hairline py-3.5">
            <SourceUnavailable source="api" />
          </div>
        )}

        {/* A API em baixo não pode apagar as linhas editoriais: essas são verdade sem
            back-end nenhum. Só as duas linhas que vêm da base de dados é que cedem o
            lugar ao aviso. */}
        {unavailable ? (
          <div className="border-t border-hairline py-3.5">
            <SourceUnavailable source="api" />
          </div>
        ) : (
          <>
            {trabalho && (
              <Linha label={t.about.facts.now} valor={`${trabalho.role} — ${trabalho.organization}`} />
            )}
            {formacao && (
              <Linha label={t.about.facts.education} valor={`${formacao.role} — ${formacao.organization}`} />
            )}
          </>
        )}
      </dl>
    </div>
  );
}
