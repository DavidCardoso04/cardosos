"use client";

import { useEffect, useState } from "react";
import type { ApiResult, CodingStats, SystemStatus } from "@/lib/api/types";
import { useLocale } from "@/lib/i18n/LocaleProvider";
import { SourceRail } from "@/components/layout/SourceRail";
import { SourceUnavailable } from "@/components/layout/SourceUnavailable";

type Estado = "a-ler" | "ligada" | "por-ligar" | "sem-dados" | "indisponivel";

function Linha({
  label,
  source,
  estado,
  value,
  meta,
}: {
  label: string;
  source: string;
  estado: Estado;
  value?: string;
  meta?: string;
}) {
  const { t } = useLocale();

  return (
    <div className="flex flex-col gap-[5px] border-b border-hairline py-[15px]">
      <div className="flex items-center gap-[7px]">
        <span
          aria-hidden="true"
          className={`h-[5px] w-[5px] rounded-full ${estado === "ligada" ? "bg-accent" : "bg-ink-ghost"}`}
        />
        <span className="font-mono text-[10px] uppercase tracking-[0.09em] text-ink-faint">{label}</span>
        <span className="flex-1" />
        <span className="font-mono text-[10px] text-ink-ghost">{source}</span>
      </div>

      {estado === "indisponivel" ? (
        <SourceUnavailable source={source} />
      ) : (
        <>
          <span
            className={`font-mono text-[14px] font-medium tracking-[-0.01em] ${
              estado === "ligada" ? "text-ink" : "text-ink-ghost"
            }`}
          >
            {estado === "ligada"
              ? value
              : estado === "a-ler"
                ? t.now.loading
                : estado === "sem-dados"
                  ? t.now.noData
                  : t.now.notConnected}
          </span>
          <span className="font-mono text-[11px] text-ink-soft">
            {/* "integração agendada" só faz sentido em fontes por ligar. Uma fonte ligada
                mas ainda sem valores não tem nada a acrescentar — melhor calada. */}
            {estado === "ligada" ? meta : estado === "por-ligar" ? t.now.notConnectedHint : null}
          </span>
        </>
      )}
    </div>
  );
}

/**
 * Cartão "AGORA". Até 2026-08-22 mostrava uma música e uma corrida inventadas; hoje as
 * duas linhas vêm de APIs reais — e a que não conseguir ler diz que não conseguiu. O
 * site não afirma nada que não saiba (P2 do Documento de Design).
 *
 * Strava e Spotify estiveram aqui e saíram a 2026-08-24: ambas as APIs passaram a exigir
 * subscrição paga, e uma linha permanentemente "por ligar" é ruído.
 *
 * Desde 2026-08-23 mostra também o GitHub, com a hora da última sincronização. É aqui
 * que vive o RF-10 (§4.1, "elemento assinatura"): o site a dizer quando se atualizou
 * sozinho. Houve uma tira separada acima do rodapé a fazer isto, e foi removida — duas
 * zonas a dizer o mesmo estado é uma a mais, e esta é a que o visitante lê.
 */
export function NowCard({ coding }: { coding: ApiResult<CodingStats> }) {
  const { locale, t } = useLocale();
  const [status, setStatus] = useState<SystemStatus | null>(null);
  const [statusFalhou, setStatusFalhou] = useState(false);

  // Cliente e não servidor: é a única linha da página que quer estar fresca a cada
  // visita, e no servidor ficava presa à cache ISR de 5 minutos — precisamente o que
  // esta informação existe para desmentir.
  useEffect(() => {
    let vivo = true;
    fetch("/api/proxy/system-status", { cache: "no-store" })
      .then((r) => (r.ok ? r.json() : Promise.reject(new Error(String(r.status)))))
      // O proxy devolve { sources: [] } quando o back-end nao responde — lista vazia
      // aqui e falha de leitura, nao "nao ha fontes".
      .then((d: SystemStatus) => vivo && (d.sources.length > 0 ? setStatus(d) : setStatusFalhou(true)))
      .catch(() => vivo && setStatusFalhou(true));
    return () => {
      vivo = false;
    };
  }, []);

  const github = status?.sources.find((f) => f.source === "GITHUB");
  // Enquanto o fetch nao volta, o cartao nao sabe nada — e nao afirma "sem dados" nem
  // "por sincronizar" no primeiro render, como fazia ate 2026-09-03.
  const aLer = status === null && !statusFalhou;
  const githubEstado: Estado = aLer
    ? "a-ler"
    : statusFalhou
      ? "indisponivel"
      : github?.syncedAt
        ? "ligada"
        : "sem-dados";

  // Zero segundos e a resposta honesta de uma conta sem tempo registado ainda — mostrar
  // "0 secs" seria verdade e nao diria nada a ninguem.
  const codingEstado: Estado = !coding.ok
    ? estadoDe(coding)
    : coding.data.totalSeconds > 0
      ? "ligada"
      : "sem-dados";


  const linguagens = coding.ok
    ? coding.data.languages
        .slice(0, 3)
        .map((l) => `${l.name} ${Math.round(l.percentage)}%`)
        .join(" · ")
    : undefined;

  // O text-ink e explicito de proposito: o SectionShell com tone="dark" poe text-paper
  // na seccao inteira, e este cartao e branco. Sem ele, tudo o que nao traga cor propria
  // herda o texto claro e fica branco sobre branco — foi o que aconteceu ao titulo
  // "AGORA", com 1.09 de contraste, apanhado pelo Lighthouse a 2026-09-06.
  return (
    <div className="max-w-[440px] flex-[1_1_340px] rounded-card border border-hairline bg-surface text-ink px-6 pb-5 pt-[22px]">
      <div className="mb-1.5 flex items-center justify-between">
        <span className="font-display text-[15px] font-bold tracking-[0.14em]">{t.now.title}</span>
        <span className="flex items-center gap-1.5 font-mono text-[10.5px] text-ink-faint">
          <span
            aria-hidden="true"
            className={`h-1.5 w-1.5 rounded-full ${github?.syncedAt ? "bg-accent" : "bg-ink-ghost"}`}
            style={github?.syncedAt ? { animation: "live-pulse 2.4s ease-in-out infinite" } : undefined}
          />
          {/* Sem sincronização não há hora nenhuma para mostrar — antes dizia sempre
              "há 4 min", que era texto fixo a fingir de relógio. */}
          {github?.syncedAt ? `⟳ ${relativo(github.syncedAt, locale)}` : aLer ? "…" : t.now.neverSynced}
        </span>
      </div>

      <div className="border-b border-hairline pb-3.5">
        <SourceRail label={t.now.rail} />
      </div>

      <div className="flex flex-col">
        <Linha
          label={t.now.labels.repos}
          source="github"
          estado={githubEstado}
          value={
            github?.syncedAt
              ? `${github.state === "stale" ? t.status.stale : t.status.live} ${relativo(github.syncedAt, locale)}`
              : undefined
          }
          // O `summary` que a API devolve existe só em português — o texto é montado
          // aqui para acompanhar a língua da página.
          meta={t.now.reposMeta}
        />
        <Linha
          label={t.now.labels.coding}
          source="wakatime"
          estado={codingEstado}
          value={coding.ok ? coding.data.humanReadable : undefined}
          meta={linguagens}
        />
      </div>

    </div>
  );
}

function relativo(iso: string, locale: string): string {
  const minutos = Math.round((Date.now() - new Date(iso).getTime()) / 60000);
  const formatter = new Intl.RelativeTimeFormat(locale === "en" ? "en" : "pt-PT", { numeric: "auto" });

  if (minutos < 60) return formatter.format(-minutos, "minute");
  if (minutos < 60 * 24) return formatter.format(-Math.round(minutos / 60), "hour");
  return formatter.format(-Math.round(minutos / (60 * 24)), "day");
}

/** 404 é "ainda não há"; falha de rede é "não consegui ler". A diferença vem da
 *  Semana 6 e é o que evita o cartão afirmar o que não sabe. */
function estadoDe(resultado: ApiResult<unknown>): Estado {
  if (resultado.ok) return "ligada";
  return resultado.reason === "unreachable" ? "indisponivel" : "por-ligar";
}
