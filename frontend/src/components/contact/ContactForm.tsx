"use client";

import { useState } from "react";
import { useLocale } from "@/lib/i18n/LocaleProvider";

type State = "idle" | "sending" | "ok" | "error" | "tooMany";

/**
 * O mesmo formulário serve a página /contacto e a secção final da capa. `tone="dark"`
 * troca as cores para o fundo escuro; `compact` esconde o assunto, que na capa só
 * acrescentava um campo entre a pessoa e o botão.
 */
export function ContactForm({
  tone = "light",
  compact = false,
}: {
  tone?: "light" | "dark";
  compact?: boolean;
} = {}) {
  const { t } = useLocale();
  const [state, setState] = useState<State>("idle");
  const escuro = tone === "dark";

  async function onSubmit(event: React.FormEvent<HTMLFormElement>) {
    event.preventDefault();
    const form = event.currentTarget;
    const data = Object.fromEntries(new FormData(form));
    setState("sending");

    try {
      const res = await fetch("/api/proxy/contact", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify(data),
      });
      if (res.status === 429) {
        setState("tooMany");
        return;
      }
      if (!res.ok) {
        setState("error");
        return;
      }
      setState("ok");
      form.reset();
    } catch {
      setState("error");
    }
  }

  // Na variante escura os campos estavam a 1.15:1 do fundo e a borda a 1.45:1 — a norma
  // pede 3:1 para limites de campos (WCAG 1.4.11), e viam-se como tres manchas. Com a
  // borda a 36% o contraste e 3.32:1 — medido, nao escolhido a olho.
  const field = escuro
    ? "w-full rounded-[9px] border border-white/[0.36] bg-white/[0.12] px-3 py-2.5 font-body text-[14px] text-paper outline-none placeholder:text-paper-faint focus-visible:border-paper"
    : "w-full rounded-[9px] border border-hairline-strong bg-surface px-3 py-2.5 font-body text-[14px] text-ink outline-none focus-visible:border-accent";
  const label = `mb-1.5 block font-mono text-mono-label uppercase ${escuro ? "text-paper-faint" : "text-ink-faint"}`;

  return (
    <form onSubmit={onSubmit} className={`max-w-[560px] ${escuro ? "mx-auto text-left" : ""}`}>
      <div className="mb-4">
        <label className={label} htmlFor="name">{t.contact.name}</label>
        <input id="name" name="name" required maxLength={120} className={field} />
      </div>

      <div className="mb-4">
        <label className={label} htmlFor="email">{t.contact.email}</label>
        <input id="email" name="email" type="email" required maxLength={255} className={field} />
      </div>

      {!compact && (
        <div className="mb-4">
          <label className={label} htmlFor="subject">{t.contact.subject}</label>
          <input id="subject" name="subject" maxLength={200} className={field} />
        </div>
      )}

      <div className="mb-5">
        <label className={label} htmlFor="message">{t.contact.message}</label>
        <textarea id="message" name="message" required maxLength={5000} rows={compact ? 4 : 6} className={field} />
      </div>

      {/* Honeypot: fora do ecrã para humanos, visível para bots que leem o HTML.
          aria-hidden + tabIndex={-1} para leitores de ecrã e navegação por teclado o
          ignorarem — senão seria um campo invisível que apanha o foco, o que é pior
          para acessibilidade do que não ter honeypot nenhum. */}
      <div aria-hidden="true" className="absolute left-[-9999px] h-0 w-0 overflow-hidden">
        <label htmlFor="website">Website</label>
        <input id="website" name="website" tabIndex={-1} autoComplete="off" />
      </div>

      <button
        type="submit"
        disabled={state === "sending"}
        className={`rounded-pill px-[26px] py-3.5 font-body text-[14px] font-medium disabled:opacity-50 ${
          escuro ? "bg-paper text-ink hover:bg-accent hover:text-paper" : "bg-ink text-paper hover:bg-accent"
        }`}
      >
        {state === "sending" ? t.contact.sending : t.contact.send}
      </button>

      <p role="status" aria-live="polite" className="mt-4 font-body text-[14px]">
        {state === "ok" && <span className={escuro ? "text-paper" : "text-live"}>{t.contact.ok}</span>}
        {state === "error" && <span className="text-fault">{t.contact.error}</span>}
        {state === "tooMany" && <span className="text-stale">{t.contact.tooMany}</span>}
      </p>

      {/* Se o site guarda a mensagem, di-lo — a mesma regra de não afirmar o que não é. */}
      <p className={`mt-2 font-mono text-mono-data ${escuro ? "text-paper-faint" : "text-ink-faint"}`}>
        {t.contact.stored}
      </p>
    </form>
  );
}
