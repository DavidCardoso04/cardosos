"use client";

import { useEffect, useRef, useState } from "react";
import { useLocale } from "@/lib/i18n/LocaleProvider";

type Message = { from: "me" | "ai"; text: string };
type ChatState = "idle" | "thinking" | "error" | "limited";

const STATE_COLOR: Record<ChatState, string> = {
  idle: "bg-live",
  thinking: "bg-stale",
  error: "bg-fault",
  limited: "bg-stale",
};

const SESSION_STORAGE_KEY = "cardosos-chat-session";

/**
 * Reutilizada entre perguntas para o back-end manter o histórico da conversa.
 *
 * Escrita com getRandomValues e não com crypto.randomUUID, que só existe em contexto
 * seguro — HTTPS ou localhost. Servido por HTTP simples num IP, o randomUUID é
 * `undefined` e rebentava antes de o pedido sair: o chat dizia "indisponível" sem
 * nunca ter falado com o servidor. Apanhado a 2026-09-02, no servidor ainda sem
 * domínio. O getRandomValues não tem essa limitação.
 *
 * 32 caracteres hexadecimais, dentro do [A-Za-z0-9-] e do 8-64 que o ChatRequest exige.
 */
function novaChave(): string {
  const bytes = new Uint8Array(16);
  crypto.getRandomValues(bytes);
  return Array.from(bytes, (b) => b.toString(16).padStart(2, "0")).join("");
}

function sessionKey(): string {
  let key = sessionStorage.getItem(SESSION_STORAGE_KEY);
  if (!key) {
    key = novaChave();
    sessionStorage.setItem(SESSION_STORAGE_KEY, key);
  }
  return key;
}

export function ChatDock() {
  const { locale, t } = useLocale();
  const [open, setOpen] = useState(false);
  const [state, setState] = useState<ChatState>("idle");
  const [draft, setDraft] = useState("");
  const [messages, setMessages] = useState<Message[]>([]);
  const logRef = useRef<HTMLDivElement>(null);

  const shown: Message[] = messages.length > 0 ? messages : [{ from: "ai", text: t.chat.seed }];

  // Manter o fim do histórico à vista ao chegar resposta.
  useEffect(() => {
    if (logRef.current) {
      logRef.current.scrollTop = logRef.current.scrollHeight;
    }
  }, [messages, state]);

  // Esc fecha o painel. Sem isto, quem navega por teclado ficava com um diálogo aberto
  // sem saída óbvia — tinha de percorrer o painel todo até ao botão de fechar.
  useEffect(() => {
    if (!open) return;
    function aoTeclar(evento: KeyboardEvent) {
      if (evento.key === "Escape") setOpen(false);
    }
    window.addEventListener("keydown", aoTeclar);
    return () => window.removeEventListener("keydown", aoTeclar);
  }, [open]);

  async function send() {
    const text = draft.trim();
    if (!text || state === "thinking") return;

    const withQuestion: Message[] = [...shown, { from: "me", text }];
    setMessages(withQuestion);
    setDraft("");
    setState("thinking");

    try {
      const res = await fetch("/api/proxy/chat", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({ sessionKey: sessionKey(), message: text, locale }),
      });

      if (res.status === 429) {
        // 429 tanto do teto diário como do limite por IP. A mensagem do back-end
        // distingue-os; sem ela, fica a do limite por IP, que é a mais provável.
        const detail = await res.json().catch(() => null);
        const quotaSpent = typeof detail?.detail === "string" && detail.detail.includes("diário");
        setMessages([...withQuestion, { from: "ai", text: quotaSpent ? t.chat.quotaSpent : t.chat.tooMany }]);
        setState("limited");
        return;
      }

      if (!res.ok) {
        setMessages([...withQuestion, { from: "ai", text: t.chat.unavailable }]);
        setState("error");
        return;
      }

      const body = await res.json();
      setMessages([...withQuestion, { from: "ai", text: body.reply }]);
      setState("idle");
    } catch {
      setMessages([...withQuestion, { from: "ai", text: t.chat.unavailable }]);
      setState("error");
    }
  }

  return (
    <div className="fixed bottom-[clamp(14px,2vw,26px)] right-[clamp(14px,2vw,26px)] z-40 flex flex-col items-end gap-3">
      {open && (
        <div
          role="dialog"
          aria-modal="false"
          aria-label={t.chat.fab}
          className="w-[min(352px,calc(100vw-34px))] overflow-hidden rounded-2xl border border-hairline bg-surface shadow-[0_24px_60px_rgba(20,22,27,0.16)]"
        >
          <div className="flex items-center gap-2.5 border-b border-hairline px-4 py-[15px]">
            <span aria-hidden="true" className={`h-[7px] w-[7px] rounded-full ${STATE_COLOR[state]}`} />
            <span className="font-mono text-[10.5px] font-medium uppercase tracking-[0.09em] text-ink-soft">
              {t.chat.states[state]}
            </span>
            <span className="flex-1" />
            <button
              type="button"
              onClick={() => setOpen(false)}
              aria-label={t.chat.close}
              className="cursor-pointer px-1 py-0.5 text-[15px] text-ink-faint"
            >
              ✕
            </button>
          </div>

          <div
            ref={logRef}
            role="log"
            aria-live="polite"
            className="flex max-h-[300px] flex-col gap-3 overflow-y-auto p-4"
          >
            {shown.map((message, index) => (
              <div
                key={index}
                className={`max-w-[86%] whitespace-pre-wrap rounded-xl border px-3 py-2.5 font-body text-[13.5px] leading-[1.5] text-pretty ${
                  message.from === "me"
                    ? "self-end border-ink bg-ink text-paper"
                    : "self-start border-hairline bg-paper text-ink"
                }`}
              >
                {/* Texto simples, nunca HTML (§772): o output do modelo não é de confiança. */}
                {message.text}
              </div>
            ))}
            {state === "thinking" && (
              <div className="self-start font-mono text-mono-data text-ink-faint">{t.chat.states.thinking}</div>
            )}
          </div>

          <div className="flex gap-2 border-t border-hairline px-3.5 py-3">
            <input
              value={draft}
              onChange={(event) => setDraft(event.target.value)}
              onKeyDown={(event) => {
                if (event.key === "Enter") send();
              }}
              maxLength={1000}
              disabled={state === "thinking"}
              placeholder={t.chat.placeholder}
              className="flex-1 rounded-[9px] border border-hairline-strong px-3 py-2.5 font-body text-[13.5px] text-ink outline-none focus-visible:border-accent disabled:opacity-60"
            />
            <button
              type="button"
              onClick={send}
              disabled={state === "thinking"}
              className="cursor-pointer rounded-[9px] bg-ink px-3.5 py-2.5 font-body text-[13px] font-medium text-paper disabled:opacity-50"
            >
              {t.chat.send}
            </button>
          </div>

          <p className="m-0 px-4 pb-3.5 font-mono text-[10px] leading-[1.45] text-ink-faint">{t.chat.disclaimer}</p>
        </div>
      )}

      <button
        type="button"
        onClick={() => setOpen((current) => !current)}
        className="flex cursor-pointer items-center gap-2.5 rounded-pill bg-ink px-5 py-3.5 font-body text-[13.5px] font-medium text-paper shadow-[0_10px_30px_rgba(20,22,27,0.22)] hover:bg-accent"
      >
        <span aria-hidden="true" className="h-[7px] w-[7px] rounded-full bg-[#7aa6e6]" />
        {t.chat.fab}
      </button>
    </div>
  );
}
