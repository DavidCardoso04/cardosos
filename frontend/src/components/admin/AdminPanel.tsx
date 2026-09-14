"use client";

import Link from "next/link";
import { useEffect, useRef, useState, type KeyboardEvent, type ReactNode } from "react";
import type { ExperienceAdmin, ProjectAdmin, SourceStatus, StackItemAdmin } from "@/lib/api/types";
import { esquecerToken, useAdminToken } from "@/lib/admin/useAdminToken";
import { adminFetch, useAdminResource } from "@/lib/admin/adminApi";
import { ExperiencePanel } from "./ExperiencePanel";
import { LoginForm } from "./LoginForm";
import { MessagesPanel, type MensagensResposta } from "./MessagesPanel";
import { ProfilePanel } from "./ProfilePanel";
import { ProjectsPanel } from "./ProjectsPanel";
import { StackPanel } from "./StackPanel";
import { IconeSair, IconeSincronizar, Ponto, botaoPrimario, tempoRelativo } from "./ui";

type Separador = "projetos" | "perfil" | "percurso" | "stack" | "mensagens";

const SEPARADORES: { id: Separador; texto: string }[] = [
  { id: "projetos", texto: "Projetos" },
  { id: "perfil", texto: "Perfil" },
  { id: "percurso", texto: "Percurso" },
  { id: "stack", texto: "Stack" },
  { id: "mensagens", texto: "Mensagens" },
];

export function AdminPanel() {
  // O token vem do sessionStorage por useSyncExternalStore: ler num efeito e escrever no
  // estado renderizava duas vezes e era o que o linter apanhava.
  const token = useAdminToken();
  return token ? <PainelComSessao token={token} /> : <LoginForm />;
}

/**
 * Separado para os hooks de leitura so correrem com sessao iniciada.
 *
 * As quatro listas leem-se aqui e nao dentro de cada separador, porque a barra precisa
 * dos numeros desde a entrada. Ate 2026-09-14 o numero de mensagens por ler so aparecia
 * depois de abrir o separador, e uma mensagem nova passava despercebida.
 */
function PainelComSessao({ token }: { token: string }) {
  const projetos = useAdminResource<ProjectAdmin[]>(token, "projects", "Não foi possível carregar os projetos.");
  const percurso = useAdminResource<ExperienceAdmin[]>(token, "experience", "Não foi possível carregar o percurso.");
  const stack = useAdminResource<StackItemAdmin[]>(token, "stack", "Não foi possível carregar a stack.");
  const mensagens = useAdminResource<MensagensResposta>(token, "messages", "Não foi possível carregar as mensagens.");
  const [separador, setSeparador] = useState<Separador>("projetos");
  const [perfilPorGuardar, setPerfilPorGuardar] = useState(false);

  const contagem: Record<Separador, number | null> = {
    projetos: projetos.dados?.length ?? null,
    perfil: null,
    percurso: percurso.dados?.length ?? null,
    stack: stack.dados?.length ?? null,
    mensagens: mensagens.dados?.unread ?? null,
  };

  return (
    <div className="min-h-screen">
      <Cabecalho token={token} perfilPorGuardar={perfilPorGuardar} />
      <BarraDeSeparadores
        ativo={separador}
        onMudar={setSeparador}
        contagem={contagem}
        perfilPorGuardar={perfilPorGuardar}
      />

      {/* Os cinco ficam montados e so se escondem: mudar de separador a meio de uma edicao
          do perfil nao pode deitar fora o que se escreveu. */}
      <div className="mx-auto max-w-[1120px] px-[clamp(20px,3.4vw,56px)] pb-28 pt-12">
        <Painel id="projetos" ativo={separador}>
          <ProjectsPanel token={token} recurso={projetos} />
        </Painel>
        <Painel id="perfil" ativo={separador}>
          <ProfilePanel token={token} onPorGuardar={setPerfilPorGuardar} />
        </Painel>
        <Painel id="percurso" ativo={separador}>
          <ExperiencePanel token={token} recurso={percurso} />
        </Painel>
        <Painel id="stack" ativo={separador}>
          <StackPanel token={token} recurso={stack} />
        </Painel>
        <Painel id="mensagens" ativo={separador}>
          <MessagesPanel token={token} recurso={mensagens} />
        </Painel>
      </div>
    </div>
  );
}

function Painel({ id, ativo, children }: { id: Separador; ativo: Separador; children: ReactNode }) {
  return (
    <section id={`painel-${id}`} role="tabpanel" aria-labelledby={`separador-${id}`} hidden={ativo !== id}>
      {children}
    </section>
  );
}

function BarraDeSeparadores({
  ativo,
  onMudar,
  contagem,
  perfilPorGuardar,
}: {
  ativo: Separador;
  onMudar: (separador: Separador) => void;
  contagem: Record<Separador, number | null>;
  perfilPorGuardar: boolean;
}) {
  const botoes = useRef<Partial<Record<Separador, HTMLButtonElement | null>>>({});

  // Setas, Home e End mudam de separador, como no padrao de separadores da WAI-ARIA.
  function teclado(evento: KeyboardEvent<HTMLButtonElement>, indice: number) {
    const ultimo = SEPARADORES.length - 1;
    const destino =
      evento.key === "ArrowRight"
        ? indice === ultimo
          ? 0
          : indice + 1
        : evento.key === "ArrowLeft"
          ? indice === 0
            ? ultimo
            : indice - 1
          : evento.key === "Home"
            ? 0
            : evento.key === "End"
              ? ultimo
              : null;
    if (destino === null) return;
    evento.preventDefault();
    const { id } = SEPARADORES[destino];
    onMudar(id);
    botoes.current[id]?.focus();
  }

  return (
    <div className="sticky top-0 z-20 border-b border-hairline bg-paper/90 backdrop-blur-md">
      <div
        role="tablist"
        aria-label="Secções do painel"
        className="mx-auto flex max-w-[1120px] gap-1 overflow-x-auto px-[clamp(8px,3vw,44px)]"
      >
        {SEPARADORES.map(({ id, texto }, indice) => {
          const selecionado = ativo === id;
          const numero = contagem[id];
          return (
            <button
              key={id}
              ref={(elemento) => {
                botoes.current[id] = elemento;
              }}
              id={`separador-${id}`}
              type="button"
              role="tab"
              aria-selected={selecionado}
              aria-controls={`painel-${id}`}
              tabIndex={selecionado ? 0 : -1}
              onClick={() => onMudar(id)}
              onKeyDown={(evento) => teclado(evento, indice)}
              className={`relative flex shrink-0 items-center gap-2 px-3 py-4 font-body text-nav font-medium transition-colors focus-visible:outline-2 focus-visible:-outline-offset-4 focus-visible:outline-accent ${
                selecionado ? "text-ink" : "text-ink-soft hover:text-ink"
              }`}
            >
              {texto}
              {id === "mensagens"
                ? numero
                  ? (
                      <span className="rounded-pill bg-accent px-1.5 font-mono text-[11px] leading-[18px] text-paper">
                        {numero}
                        <span className="sr-only"> por ler</span>
                      </span>
                    )
                  : null
                : numero !== null && <span className="font-mono text-[11px] text-ink-faint">{numero}</span>}
              {id === "perfil" && perfilPorGuardar && (
                <span className="relative h-1.5 w-1.5 rounded-full bg-stale">
                  <span className="sr-only">alterações por guardar</span>
                </span>
              )}
              <span
                aria-hidden="true"
                className={`absolute inset-x-3 bottom-0 h-0.5 rounded-full ${selecionado ? "bg-ink" : "bg-transparent"}`}
              />
            </button>
          );
        })}
      </div>
    </div>
  );
}

type Resultado = { fonte: "github" | "wakatime"; estado: "aceite" | "a-decorrer" | "falhou" };

const NOMES: Record<string, string> = { GITHUB: "GitHub", WAKATIME: "WakaTime", github: "GitHub", wakatime: "WakaTime" };

const TEXTO_DO_RESULTADO: Record<Resultado["estado"], string> = {
  aceite: "pedido aceite",
  "a-decorrer": "já estava a sincronizar",
  falhou: "falhou",
};

function textoDaFonte({ state, syncedAt }: SourceStatus): string {
  if (state === "off") return "sem chave configurada";
  if (state === "fault" || !syncedAt) return "nunca sincronizou";
  return `${state === "stale" ? "desatualizado" : "sincronizado"} ${tempoRelativo(syncedAt)}`;
}

function corDaFonte(state: SourceStatus["state"]) {
  return state === "live" ? "acento" : state === "stale" ? "aviso" : state === "fault" ? "falha" : "apagado";
}

function Cabecalho({ token, perfilPorGuardar }: { token: string; perfilPorGuardar: boolean }) {
  const [fontes, setFontes] = useState<SourceStatus[] | null>(null);
  const [leituraFalhou, setLeituraFalhou] = useState(false);
  const [leitura, setLeitura] = useState(0);
  const [aSincronizar, setASincronizar] = useState(false);
  const [resultados, setResultados] = useState<Resultado[] | null>(null);
  const temporizadores = useRef<number[]>([]);

  // A mesma leitura do cartao AGORA do site.
  useEffect(() => {
    let vivo = true;
    fetch("/api/proxy/system-status", { cache: "no-store" })
      .then((r) => (r.ok ? r.json() : Promise.reject(new Error(String(r.status)))))
      // Lista vazia e o proxy a dizer que o back-end nao respondeu, nao "nao ha fontes".
      .then((d: { sources: SourceStatus[] }) => {
        if (!vivo) return;
        if (d.sources.length > 0) {
          setFontes(d.sources);
          setLeituraFalhou(false);
        } else {
          setLeituraFalhou(true);
        }
      })
      .catch(() => {
        if (vivo) setLeituraFalhou(true);
      });
    return () => {
      vivo = false;
    };
  }, [leitura]);

  useEffect(() => {
    const pendentes = temporizadores.current;
    return () => pendentes.forEach((t) => window.clearTimeout(t));
  }, []);

  /**
   * As duas fontes de uma vez e em paralelo: sao independentes, e uma falhar nao e razao
   * para a outra nao correr. O back-end responde started:false quando ja havia uma a
   * correr, e o painel diz isso em vez de dar a entender que disparou outra.
   */
  async function sincronizar() {
    setASincronizar(true);
    setResultados(null);
    const respostas = await Promise.all(
      (["github", "wakatime"] as const).map(async (fonte): Promise<Resultado> => {
        const r = await adminFetch<{ started?: boolean }>(token, `sync/${fonte}`, { method: "POST" });
        return { fonte, estado: !r.ok ? "falhou" : r.data?.started === false ? "a-decorrer" : "aceite" };
      }),
    );
    setASincronizar(false);
    setResultados(respostas);
    // A sincronizacao corre em segundo plano e o proxy guarda o estado um minuto. A primeira
    // leitura depois de a copia caducar ainda pode trazer a antiga, por isso sao duas.
    temporizadores.current.push(
      window.setTimeout(() => setLeitura((n) => n + 1), 65_000),
      window.setTimeout(() => setLeitura((n) => n + 1), 75_000),
    );
  }

  function sair() {
    if (perfilPorGuardar && !window.confirm("Há alterações ao perfil por guardar. Sair na mesma?")) return;
    esquecerToken();
  }

  return (
    <header className="relative overflow-hidden bg-nightfall text-paper">
      <div
        aria-hidden="true"
        className="pointer-events-none absolute -bottom-[0.14em] left-[clamp(20px,3.4vw,56px)] whitespace-nowrap font-display text-watermark text-paper/[0.05]"
      >
        ADMIN
      </div>

      <div className="relative mx-auto max-w-[1120px] px-[clamp(20px,3.4vw,56px)] pb-12 pt-6">
        <div className="flex items-center justify-between gap-4">
          <Link
            href="/pt"
            className="inline-flex items-center gap-2 font-body text-[13px] font-medium text-paper-soft hover:text-paper"
          >
            <span aria-hidden="true">←</span>
            Ver o site
          </Link>
          <button
            type="button"
            onClick={sair}
            className="inline-flex items-center gap-2 rounded-pill border border-hairline-dark px-4 py-2 font-body text-[13px] font-medium text-paper transition-colors hover:border-paper hover:bg-paper hover:text-ink focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-paper"
          >
            <IconeSair />
            Sair
          </button>
        </div>

        <div className="mt-10 flex flex-wrap items-end justify-between gap-x-12 gap-y-8">
          <div className="max-w-[520px]">
            <p className="font-mono text-mono-label uppercase tracking-[0.13em] text-paper-faint">Painel de administração</p>
            <h1 className="mt-4 font-display text-[clamp(48px,6.4vw,84px)] font-extrabold leading-[0.86] tracking-[-0.045em]">
              <span className="text-paper-faint">/</span>ADMIN
            </h1>
            <p className="mt-5 font-body text-lead text-paper-soft text-pretty">
              O que se guarda aqui aparece no site no mesmo pedido.
            </p>
          </div>

          <div className="w-full max-w-[400px] rounded-card border border-hairline bg-surface px-6 pb-5 pt-5 text-ink">
            <div className="flex items-baseline justify-between gap-3">
              <span className="font-display text-[15px] font-bold tracking-[0.14em]">FONTES</span>
              <span className="font-mono text-mono-data text-ink-faint">sozinhas, de 2 em 2 h</span>
            </div>

            {leituraFalhou ? (
              <p
                role="status"
                className="mt-3 flex items-center gap-2 border-t border-hairline py-3 font-mono text-mono-data text-fault"
              >
                <span aria-hidden="true">○</span>
                não foi possível ler o estado das fontes
              </p>
            ) : (
              <ul className="mt-3">
                {fontes
                  ? fontes.map((fonte) => (
                      <li key={fonte.source} className="flex items-center gap-2.5 border-t border-hairline py-3">
                        <Ponto cor={corDaFonte(fonte.state)} pulsar={fonte.state === "live"} />
                        <span className="font-body text-[14px] font-medium">{NOMES[fonte.source] ?? fonte.source}</span>
                        <span className="flex-1" />
                        <span className="font-mono text-mono-data text-ink-soft">{textoDaFonte(fonte)}</span>
                      </li>
                    ))
                  : ["GitHub", "WakaTime"].map((nome) => (
                      <li key={nome} className="flex items-center gap-2.5 border-t border-hairline py-3">
                        <Ponto cor="apagado" />
                        <span className="font-body text-[14px] font-medium">{nome}</span>
                        <span className="flex-1" />
                        <span className="font-mono text-mono-data text-ink-faint">a ler…</span>
                      </li>
                    ))}
              </ul>
            )}

            <button type="button" onClick={sincronizar} disabled={aSincronizar} className={`${botaoPrimario} mt-2 w-full`}>
              <IconeSincronizar className={aSincronizar ? "animate-spin" : ""} />
              {aSincronizar ? "A pedir…" : "Sincronizar agora"}
            </button>

            {resultados && (
              <p role="status" className="mt-3 font-body text-[12.5px] leading-relaxed text-ink-soft">
                {resultados.map((r, i) => (
                  <span key={r.fonte} className={r.estado === "falhou" ? "text-fault" : undefined}>
                    {i > 0 && " · "}
                    {NOMES[r.fonte]}: {TEXTO_DO_RESULTADO[r.estado]}
                  </span>
                ))}
                {resultados.some((r) => r.estado === "aceite") && " · a hora atualiza dentro de um a dois minutos"}
              </p>
            )}
          </div>
        </div>
      </div>
    </header>
  );
}
