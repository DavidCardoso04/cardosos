"use client";

import type { ReactNode } from "react";

/**
 * Pecas partilhadas do painel de administracao.
 *
 * Comecou por ser so classes, que estavam copiadas em cinco ficheiros com pequenas
 * variacoes que ninguem tinha escolhido. Desde o redesenho de 2026-09-14 tem tambem os
 * componentes que os separadores repetiam.
 *
 * Nenhuma classe daqui se completa com outra da mesma propriedade (`campo` mais
 * `text-[13px]`, por exemplo): a ordem no atributo class nao decide qual ganha. Quem
 * precisa de uma variante tem a sua constante.
 */

const foco = "focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-accent";

const campoBase =
  "block w-full rounded-[10px] border border-hairline-strong bg-surface px-3.5 py-2.5 text-ink placeholder:text-ink-faint transition-colors hover:border-ink/40 focus-visible:border-accent focus-visible:outline-none focus-visible:ring-4 focus-visible:ring-accent/15 disabled:opacity-60";

export const campo = `${campoBase} font-body text-[14px]`;
export const campoMono = `${campoBase} font-mono text-[13px]`;
export const campoCompacto =
  "rounded-[8px] border border-hairline-strong bg-surface px-2.5 py-1.5 font-body text-[13px] text-ink transition-colors hover:border-ink/40 focus-visible:border-accent focus-visible:outline-none focus-visible:ring-4 focus-visible:ring-accent/15 disabled:opacity-60";

export const rotulo = "mb-1.5 block font-mono text-mono-label uppercase tracking-[0.13em] text-ink-faint";

const botaoBase = `inline-flex items-center justify-center gap-2 rounded-pill font-body font-medium transition-colors disabled:cursor-not-allowed disabled:opacity-50 ${foco}`;

export const botaoPrimario = `${botaoBase} bg-ink px-5 py-2.5 text-[13px] text-paper hover:bg-accent`;
export const botaoSecundario = `${botaoBase} border border-hairline-strong bg-surface px-4 py-2 text-[13px] text-ink hover:border-ink`;
export const botaoPerigo = `${botaoBase} border border-hairline-strong bg-surface px-4 py-2 text-[13px] text-fault hover:border-fault`;

const icone = `${botaoBase} h-9 w-9 shrink-0 border`;
export const botaoIcone = `${icone} border-hairline-strong bg-surface text-ink hover:border-ink`;
export const botaoIconeAtivo = `${icone} border-ink bg-ink text-paper hover:border-accent hover:bg-accent`;
export const botaoIconePerigo = `${icone} border-hairline-strong bg-surface text-fault hover:border-fault`;

/** Da versao anterior, para os separadores ainda por redesenhar. Saem na Tarefa 3. */
export const botao = "rounded-pill border border-hairline-strong px-3 py-2 font-body text-[13px]";
export const alerta = "font-body text-[14px] text-fault";

/** O titulo de cada separador, com a barra do site, e uma linha a dizer o que ali se edita. */
export function CabecalhoSeccao({ titulo, descricao, acoes }: { titulo: string; descricao: string; acoes?: ReactNode }) {
  return (
    <div className="mb-8 flex flex-wrap items-end justify-between gap-x-8 gap-y-4">
      <div className="max-w-[600px]">
        <h2 className="font-display text-section uppercase">
          <span className="text-ink-ghost">/</span>
          {titulo}
        </h2>
        <p className="mt-3 font-body text-body text-ink-soft text-pretty">{descricao}</p>
      </div>
      {acoes && <div className="flex flex-wrap items-center gap-2">{acoes}</div>}
    </div>
  );
}

export function Cartao({
  children,
  destacado = false,
  className = "",
}: {
  children: ReactNode;
  destacado?: boolean;
  className?: string;
}) {
  return (
    <div
      className={`rounded-card border bg-surface transition-colors ${
        destacado ? "border-ink" : "border-hairline hover:border-hairline-strong"
      } ${className}`}
    >
      {children}
    </div>
  );
}

export type TomDaEtiqueta = "neutro" | "tinta" | "acento" | "aviso";

const TONS: Record<TomDaEtiqueta, string> = {
  neutro: "border-hairline-strong text-ink-soft",
  tinta: "border-ink bg-ink text-paper",
  acento: "border-accent/30 bg-accent/[0.07] text-accent-deep",
  aviso: "border-stale/50 bg-stale/10 text-ink",
};

export function Etiqueta({ tom = "neutro", children }: { tom?: TomDaEtiqueta; children: ReactNode }) {
  return (
    <span
      className={`inline-flex items-center gap-1.5 whitespace-nowrap rounded-pill border px-2.5 py-0.5 font-mono text-mono-data ${TONS[tom]}`}
    >
      {children}
    </span>
  );
}

export type CorDoPonto = "acento" | "aviso" | "falha" | "apagado" | "tinta";

const CORES: Record<CorDoPonto, string> = {
  acento: "bg-accent",
  aviso: "bg-stale",
  falha: "bg-fault",
  apagado: "bg-ink-ghost",
  tinta: "bg-ink",
};

/** O ponto de estado do site. Nunca vem sozinho: o texto ao lado diz o mesmo (§5 do Documento de Design). */
export function Ponto({ cor, pulsar = false }: { cor: CorDoPonto; pulsar?: boolean }) {
  return (
    <span
      aria-hidden="true"
      className={`inline-block h-1.5 w-1.5 shrink-0 rounded-full ${CORES[cor]}`}
      style={pulsar ? { animation: "live-pulse 2.4s ease-in-out infinite" } : undefined}
    />
  );
}

export function Alerta({ children }: { children: ReactNode }) {
  return (
    <p
      role="alert"
      className="flex items-start gap-2 rounded-[10px] border border-fault/25 bg-fault/[0.05] px-4 py-3 font-body text-[14px] text-fault"
    >
      <span aria-hidden="true">○</span>
      <span>{children}</span>
    </p>
  );
}

export function Confirmacao({ children }: { children: ReactNode }) {
  return (
    <span role="status" className="inline-flex items-center gap-1.5 font-body text-[13px] text-ink-soft">
      <span aria-hidden="true" className="text-accent">
        ✓
      </span>
      {children}
    </span>
  );
}

export function Vazio({ children }: { children: ReactNode }) {
  return (
    <p className="rounded-card border border-dashed border-hairline-strong px-6 py-12 text-center font-body text-body text-ink-soft">
      {children}
    </p>
  );
}

/** Enquanto a leitura nao volta: a forma dos cartoes, sem afirmar que a lista esta vazia. */
export function Esqueleto({ linhas = 3 }: { linhas?: number }) {
  return (
    <div>
      <p role="status" className="sr-only">
        A carregar…
      </p>
      <div aria-hidden="true" className="flex flex-col gap-3">
        {Array.from({ length: linhas }, (_, i) => (
          <div key={i} className="h-[72px] animate-pulse rounded-card border border-hairline bg-surface" />
        ))}
      </div>
    </div>
  );
}

export function Campo({
  rotulo: texto,
  dica,
  className = "",
  children,
}: {
  rotulo: string;
  dica?: string;
  className?: string;
  children: ReactNode;
}) {
  return (
    <label className={`block ${className}`}>
      <span className={rotulo}>{texto}</span>
      {children}
      {dica && <span className="mt-1.5 block font-body text-[12.5px] text-ink-faint">{dica}</span>}
    </label>
  );
}

/** Um sim/nao com o estado a vista. E um botao com role="switch", que o leitor de ecra anuncia com o estado. */
export function Interruptor({
  ligado,
  onMudar,
  rotulo: texto,
  descricao,
}: {
  ligado: boolean;
  onMudar: (ligado: boolean) => void;
  rotulo: string;
  descricao?: string;
}) {
  return (
    <button
      type="button"
      role="switch"
      aria-checked={ligado}
      onClick={() => onMudar(!ligado)}
      className="flex items-center gap-3 rounded-[10px] text-left focus-visible:outline-2 focus-visible:outline-offset-4 focus-visible:outline-accent"
    >
      <span
        aria-hidden="true"
        className={`relative h-6 w-10 shrink-0 rounded-pill transition-colors ${ligado ? "bg-ink" : "bg-ink/45"}`}
      >
        <span
          className={`absolute left-0.5 top-0.5 h-5 w-5 rounded-full bg-surface shadow-sm transition-transform ${
            ligado ? "translate-x-4" : "translate-x-0"
          }`}
        />
      </span>
      <span className="flex flex-col">
        <span className="font-body text-[14px] font-medium text-ink">{texto}</span>
        {descricao && <span className="font-body text-[12.5px] text-ink-faint">{descricao}</span>}
      </span>
    </button>
  );
}

/** Uma escolha entre poucas opcoes, a vista de uma vez. Por baixo sao radios nativos. */
export function Escolha<T extends string>({
  nome,
  legenda,
  opcoes,
  valor,
  onMudar,
}: {
  nome: string;
  legenda: string;
  opcoes: { valor: T; texto: string }[];
  valor: T;
  onMudar: (valor: T) => void;
}) {
  return (
    <fieldset>
      <legend className={rotulo}>{legenda}</legend>
      <div className="flex flex-wrap gap-1.5">
        {opcoes.map((opcao) => (
          <label key={opcao.valor} className="cursor-pointer">
            <input
              type="radio"
              name={nome}
              value={opcao.valor}
              checked={valor === opcao.valor}
              onChange={() => onMudar(opcao.valor)}
              className="peer sr-only"
            />
            <span className="inline-flex rounded-pill border border-hairline-strong bg-surface px-3.5 py-1.5 font-body text-[13px] text-ink-soft transition-colors hover:border-ink peer-checked:border-ink peer-checked:bg-ink peer-checked:text-paper peer-focus-visible:outline-2 peer-focus-visible:outline-offset-2 peer-focus-visible:outline-accent">
              {opcao.texto}
            </span>
          </label>
        ))}
      </div>
    </fieldset>
  );
}

function Icone({ children, className = "" }: { children: ReactNode; className?: string }) {
  return (
    <svg
      aria-hidden="true"
      viewBox="0 0 16 16"
      width="16"
      height="16"
      fill="none"
      stroke="currentColor"
      strokeWidth="1.5"
      strokeLinecap="round"
      strokeLinejoin="round"
      className={`shrink-0 ${className}`}
    >
      {children}
    </svg>
  );
}

export function IconeSubir() {
  return (
    <Icone>
      <path d="M8 13V3M4 7l4-4 4 4" />
    </Icone>
  );
}

export function IconeDescer() {
  return (
    <Icone>
      <path d="M8 3v10M4 9l4 4 4-4" />
    </Icone>
  );
}

export function IconeEstrela({ cheia = false }: { cheia?: boolean }) {
  return (
    <Icone>
      <path d="M8 1.8l1.9 4 4.3.5-3.2 2.9.9 4.3L8 11.3l-3.9 2.2.9-4.3-3.2-2.9 4.3-.5z" fill={cheia ? "currentColor" : "none"} />
    </Icone>
  );
}

export function IconeOlho({ fechado = false }: { fechado?: boolean }) {
  return (
    <Icone>
      <path d="M1.5 8S4 3.5 8 3.5 14.5 8 14.5 8 12 12.5 8 12.5 1.5 8 1.5 8z" />
      <circle cx="8" cy="8" r="2" />
      {fechado && <path d="M2.5 2.5l11 11" />}
    </Icone>
  );
}

export function IconeLixo() {
  return (
    <Icone>
      <path d="M2.5 4h11M6.5 4V2.5h3V4M4 4l.7 9.5h6.6L12 4" />
    </Icone>
  );
}

export function IconeMais() {
  return (
    <Icone>
      <path d="M8 3v10M3 8h10" />
    </Icone>
  );
}

export function IconeSincronizar({ className }: { className?: string }) {
  return (
    <Icone className={className}>
      <path d="M13.5 8a5.5 5.5 0 0 1-9.9 3.3M2.5 8a5.5 5.5 0 0 1 9.9-3.3M12.5 2v2.8H9.7M3.5 14v-2.8h2.8" />
    </Icone>
  );
}

export function IconeSair() {
  return (
    <Icone>
      <path d="M6 13.5H3.5a1 1 0 0 1-1-1v-9a1 1 0 0 1 1-1H6M10.5 11l3-3-3-3M13.5 8H6" />
    </Icone>
  );
}

export function IconeSeta() {
  return (
    <Icone>
      <path d="M5 11l6-6M6 5h5v5" />
    </Icone>
  );
}

const relativo = new Intl.RelativeTimeFormat("pt-PT", { numeric: "auto" });

/** "há 12 minutos", "ontem", "há 3 dias". */
export function tempoRelativo(iso: string): string {
  const minutos = Math.round((Date.now() - new Date(iso).getTime()) / 60000);
  if (minutos < 60) return relativo.format(-minutos, "minute");
  if (minutos < 60 * 24) return relativo.format(-Math.round(minutos / 60), "hour");
  return relativo.format(-Math.round(minutos / (60 * 24)), "day");
}

const MESES = ["jan", "fev", "mar", "abr", "mai", "jun", "jul", "ago", "set", "out", "nov", "dez"];

/** "2025-10-01" da "out 2025". Le a data como texto: com Date, o fuso podia puxar o dia 1 para o mes anterior. */
export function mesAno(iso: string): string {
  const [ano, mes] = iso.split("-");
  return `${MESES[Number(mes) - 1]} ${ano}`;
}
