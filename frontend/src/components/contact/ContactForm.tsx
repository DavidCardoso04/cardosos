"use client";

import { useState } from "react";
import { useLocale } from "@/lib/i18n/LocaleProvider";

type State = "idle" | "sending" | "ok" | "error" | "tooMany";

export function ContactForm() {
  const { t } = useLocale();
  const [state, setState] = useState<State>("idle");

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

  const field =
    "w-full rounded-[9px] border border-hairline-strong bg-surface px-3 py-2.5 font-body text-[14px] text-ink outline-none focus-visible:border-accent";
  const label = "mb-1.5 block font-mono text-mono-label uppercase text-ink-faint";

  return (
    <form onSubmit={onSubmit} className="max-w-[560px]">
      <div className="mb-4">
        <label className={label} htmlFor="name">{t.contact.name}</label>
        <input id="name" name="name" required maxLength={120} className={field} />
      </div>

      <div className="mb-4">
        <label className={label} htmlFor="email">{t.contact.email}</label>
        <input id="email" name="email" type="email" required maxLength={255} className={field} />
      </div>

      <div className="mb-4">
        <label className={label} htmlFor="subject">{t.contact.subject}</label>
        <input id="subject" name="subject" maxLength={200} className={field} />
      </div>

      <div className="mb-5">
        <label className={label} htmlFor="message">{t.contact.message}</label>
        <textarea id="message" name="message" required maxLength={5000} rows={6} className={field} />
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
        className="rounded-pill bg-ink px-[26px] py-3.5 font-body text-[14px] font-medium text-paper hover:bg-accent disabled:opacity-50"
      >
        {state === "sending" ? t.contact.sending : t.contact.send}
      </button>

      <p role="status" aria-live="polite" className="mt-4 font-body text-[14px]">
        {state === "ok" && <span className="text-live">{t.contact.ok}</span>}
        {state === "error" && <span className="text-fault">{t.contact.error}</span>}
        {state === "tooMany" && <span className="text-stale">{t.contact.tooMany}</span>}
      </p>
    </form>
  );
}
