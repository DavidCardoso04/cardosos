"use client";

import { useState } from "react";
import { adminFetch, type AdminResource } from "@/lib/admin/adminApi";
import {
  Alerta,
  CabecalhoSeccao,
  Cartao,
  Esqueleto,
  Etiqueta,
  IconeLixo,
  IconeSeta,
  Vazio,
  botaoPerigo,
  botaoPrimario,
  tempoRelativo,
} from "./ui";

export type Mensagem = {
  id: string;
  name: string;
  email: string;
  subject: string | null;
  message: string;
  submittedAt: string;
  notifiedAt: string | null;
  readAt: string | null;
};

/** O que a API devolve: as 50 mais recentes, e o total por ler, que conta tambem as mais antigas. */
export type MensagensResposta = { data?: Mensagem[]; unread?: number };

/**
 * As mensagens do formulário de contacto.
 *
 * Antes só chegavam por email — um email no spam era uma mensagem perdida sem ninguém
 * saber que existiu. A base de dados sempre as guardou; isto é o sítio onde se leem.
 *
 * O `notifiedAt` também aparece: se o email não saiu, é aqui que se descobre, em vez de
 * se assumir que ninguém escreveu.
 */
export function MessagesPanel({ token, recurso }: { token: string; recurso: AdminResource<MensagensResposta> }) {
  const mensagens = recurso.dados?.data ?? [];
  const porLer = recurso.dados?.unread ?? 0;
  const [aberta, setAberta] = useState<string | null>(null);

  async function abrir(mensagem: Mensagem) {
    const aAbrir = aberta === mensagem.id ? null : mensagem.id;
    setAberta(aAbrir);

    // Marca como lida ao abrir, e só na primeira vez — o back-end é idempotente.
    if (aAbrir && !mensagem.readAt) {
      await adminFetch(token, `messages/${mensagem.id}/read`, { method: "PATCH" });
      recurso.recarregar();
    }
  }

  async function apagar(m: Mensagem) {
    // Apagar leva o texto, o email de quem escreveu e a data. Nao ha lixeira: quem
    // confirma aqui e a ultima linha de defesa.
    if (!window.confirm(`Apagar a mensagem de ${m.name}? Não há forma de a recuperar.`)) {
      return;
    }
    const res = await adminFetch(token, `messages/${m.id}`, { method: "DELETE" });
    if (!res.ok) {
      recurso.setErro("Não foi possível apagar a mensagem.");
      return;
    }
    if (aberta === m.id) {
      setAberta(null);
    }
    recurso.setErro(null);
    recurso.recarregar();
  }

  return (
    <div>
      <CabecalhoSeccao
        titulo="Mensagens"
        descricao="O que chega pelo formulário de contacto. Abrir uma mensagem marca-a como lida."
        acoes={recurso.dados && <Etiqueta tom={porLer > 0 ? "acento" : "neutro"}>{porLer} por ler</Etiqueta>}
      />

      {recurso.erro && (
        <div className="mb-4">
          <Alerta>{recurso.erro}</Alerta>
        </div>
      )}

      {!recurso.dados ? (
        !recurso.erro && <Esqueleto />
      ) : mensagens.length === 0 ? (
        <Vazio>Ainda não chegou nenhuma mensagem.</Vazio>
      ) : (
        <ol className="flex flex-col gap-3">
          {mensagens.map((m) => {
            const estaAberta = aberta === m.id;
            const recebida = new Date(m.submittedAt);
            return (
              <li key={m.id}>
                <Cartao destacado={estaAberta} className="relative overflow-hidden">
                  {/* Barra E etiqueta: a cor sozinha não chega (§5 do Documento de Design). */}
                  {!m.readAt && <span aria-hidden="true" className="absolute inset-y-0 left-0 w-1 bg-accent" />}
                  <button
                    type="button"
                    onClick={() => abrir(m)}
                    aria-expanded={estaAberta}
                    className="flex w-full flex-wrap items-center gap-x-4 gap-y-1.5 rounded-card px-5 py-4 text-left focus-visible:outline-2 focus-visible:-outline-offset-2 focus-visible:outline-accent"
                  >
                    <span
                      className={`font-display text-[17px] tracking-[-0.01em] ${
                        m.readAt ? "font-medium text-ink-soft" : "font-bold text-ink"
                      }`}
                    >
                      {m.name}
                    </span>
                    <span className="font-mono text-mono-data text-ink-faint">{m.email}</span>
                    <span className="min-w-0 flex-1 basis-full truncate font-body text-[14px] text-ink-soft sm:basis-auto">
                      {m.subject ?? m.message.split("\n")[0]}
                    </span>
                    <span className="flex flex-wrap items-center gap-2">
                      {!m.readAt && <Etiqueta tom="acento">por ler</Etiqueta>}
                      {!m.notifiedAt && <Etiqueta tom="aviso">email por enviar</Etiqueta>}
                      <time
                        dateTime={m.submittedAt}
                        title={recebida.toLocaleString("pt-PT")}
                        className="font-mono text-mono-data text-ink-faint"
                      >
                        {tempoRelativo(m.submittedAt)}
                      </time>
                    </span>
                  </button>

                  {estaAberta && (
                    <div className="border-t border-hairline px-5 pb-6 pt-5">
                      {m.subject && (
                        <p className="mb-3 font-display text-[19px] font-semibold tracking-[-0.01em]">{m.subject}</p>
                      )}
                      {/* whitespace-pre-wrap: as quebras de linha de quem escreveu são conteúdo. */}
                      <p className="max-w-[68ch] whitespace-pre-wrap font-body text-[15px] leading-relaxed text-ink/[0.86]">
                        {m.message}
                      </p>
                      <p className="mt-5 font-mono text-mono-data text-ink-faint">
                        recebida a {recebida.toLocaleString("pt-PT")} ·{" "}
                        {m.notifiedAt ? "aviso por email enviado" : "aviso por email por enviar"}
                      </p>
                      <div className="mt-5 flex flex-wrap gap-2">
                        <a
                          href={`mailto:${m.email}?subject=${encodeURIComponent(m.subject ? `Re: ${m.subject}` : "Re: a tua mensagem")}`}
                          className={botaoPrimario}
                        >
                          Responder
                          <IconeSeta />
                        </a>
                        <button type="button" onClick={() => apagar(m)} className={botaoPerigo}>
                          <IconeLixo />
                          Apagar
                        </button>
                      </div>
                    </div>
                  )}
                </Cartao>
              </li>
            );
          })}
        </ol>
      )}
    </div>
  );
}
