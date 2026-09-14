"use client";

import { useState } from "react";
import { adminFetch, type AdminResource } from "@/lib/admin/adminApi";
import { alerta } from "./ui";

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
    if (!window.confirm(`Apagar a mensagem de ${m.name}? Nao ha forma de a recuperar.`)) {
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
    recurso.recarregar();
  }

  if (recurso.erro) {
    return <p role="alert" className={alerta}>{recurso.erro}</p>;
  }

  if (!recurso.dados) {
    return <p className="font-body text-[14px] text-ink-faint">A carregar…</p>;
  }

  if (mensagens.length === 0) {
    return <p className="font-body text-[15px] text-ink-soft">Ainda não chegou nenhuma mensagem.</p>;
  }

  return (
    <ul className="flex flex-col">
      {mensagens.map((m) => (
        <li key={m.id} className="border-t border-hairline py-4">
          <button
            type="button"
            onClick={() => abrir(m)}
            aria-expanded={aberta === m.id}
            className="flex w-full flex-wrap items-center gap-x-3 gap-y-1 text-left"
          >
            {/* Ponto E texto: a cor sozinha não chega (§5 do Documento de Design). */}
            <span
              aria-hidden="true"
              className={`h-[6px] w-[6px] rounded-full ${m.readAt ? "bg-ink-ghost" : "bg-accent"}`}
            />
            <span className="font-display text-[17px] font-semibold">{m.name}</span>
            <span className="font-mono text-mono-data text-ink-faint">{m.email}</span>
            <span className="flex-1" />
            <span className="font-mono text-mono-data text-ink-faint">
              {new Date(m.submittedAt).toLocaleString("pt-PT")}
              {!m.readAt && " · por ler"}
              {!m.notifiedAt && " · email por enviar"}
            </span>
          </button>

          {aberta === m.id && (
            <div className="mt-3 max-w-[68ch]">
              {m.subject && (
                <p className="mb-1 font-mono text-mono-label uppercase tracking-[0.13em] text-ink-faint">
                  {m.subject}
                </p>
              )}
              {/* whitespace-pre-wrap: as quebras de linha de quem escreveu são conteúdo. */}
              <p className="whitespace-pre-wrap font-body text-[15px] text-ink/[0.82]">{m.message}</p>
              <a
                href={`mailto:${m.email}?subject=${encodeURIComponent(m.subject ?? "Re: a tua mensagem")}`}
                className="mt-3 inline-flex items-center gap-2 rounded-pill border border-hairline-strong px-4 py-2 font-body text-[13px] font-medium text-ink hover:border-ink"
              >
                Responder
                <span aria-hidden="true">↗</span>
              </a>
              <button
                type="button"
                onClick={() => apagar(m)}
                className="ml-2 mt-3 inline-flex items-center rounded-pill border border-hairline-strong px-4 py-2 font-body text-[13px] font-medium text-fault hover:border-fault"
              >
                Apagar
              </button>
            </div>
          )}
        </li>
      ))}
    </ul>
  );
}
