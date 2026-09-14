"use client";

import Link from "next/link";
import { useState, type FormEvent } from "react";
import { guardarToken } from "@/lib/admin/useAdminToken";
import { Alerta, campo, rotulo } from "./ui";

/** Guardar o token avisa o store; nao ha prop de retorno porque nao e precisa. */
export function LoginForm() {
  const [error, setError] = useState(false);
  const [busy, setBusy] = useState(false);

  async function onSubmit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    const data = Object.fromEntries(new FormData(event.currentTarget));
    setBusy(true);
    setError(false);

    try {
      const res = await fetch("/api/proxy/login", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify(data),
      });
      if (!res.ok) {
        setError(true);
        return;
      }
      const { accessToken } = await res.json();
      guardarToken(accessToken);
    } catch {
      setError(true);
    } finally {
      setBusy(false);
    }
  }

  // O min-h-screen reserva a pagina inteira desde o primeiro render: com o formulario a
  // aparecer do nada, o Lighthouse media um layout shift de 0.14.
  return (
    <div className="grid min-h-screen lg:grid-cols-[minmax(0,1.1fr)_minmax(0,1fr)]">
      <div className="relative flex flex-col justify-between gap-16 overflow-hidden bg-nightfall px-[clamp(20px,3.4vw,56px)] py-8 text-paper lg:py-12">
        <div
          aria-hidden="true"
          className="pointer-events-none absolute -bottom-[0.14em] left-[clamp(20px,3.4vw,56px)] whitespace-nowrap font-display text-watermark text-paper/[0.05]"
        >
          ADMIN
        </div>

        <Link
          href="/pt"
          className="relative inline-flex w-fit items-center gap-2 font-body text-[13px] font-medium text-paper-soft hover:text-paper"
        >
          <span aria-hidden="true">←</span>
          Ver o site
        </Link>

        <div className="relative max-w-[460px]">
          <p className="font-mono text-mono-label uppercase tracking-[0.13em] text-paper-faint">Painel de administração</p>
          <h1 className="mt-4 font-display text-[clamp(56px,7vw,104px)] font-extrabold leading-[0.86] tracking-[-0.045em]">
            <span className="text-paper-faint">/</span>ADMIN
          </h1>
          <p className="mt-6 font-body text-lead text-paper-soft text-pretty">
            Projetos, perfil, percurso, stack e mensagens. O que se guarda aqui aparece no site no mesmo pedido.
          </p>
        </div>

        <p className="relative font-mono text-mono-data text-paper-faint">
          A sessão dura 15 minutos e fica só neste separador.
        </p>
      </div>

      <div className="flex items-center justify-center px-[clamp(20px,3.4vw,56px)] py-16">
        <form onSubmit={onSubmit} className="w-full max-w-[380px]">
          <h2 className="font-display text-[28px] font-bold tracking-[-0.02em]">Entrar</h2>
          <p className="mt-2 font-body text-body text-ink-soft">Com o email e a palavra-passe de administração.</p>

          <div className="mt-8 flex flex-col gap-5">
            <label className="block">
              <span className={rotulo}>Email</span>
              <input name="email" type="email" autoComplete="username" required className={campo} />
            </label>
            <label className="block">
              <span className={rotulo}>Palavra-passe</span>
              <input name="password" type="password" autoComplete="current-password" required className={campo} />
            </label>
          </div>

          <button
            type="submit"
            disabled={busy}
            className="mt-8 inline-flex w-full items-center justify-center gap-2 rounded-pill bg-ink px-5 py-3 font-body text-[14px] font-medium text-paper transition-colors hover:bg-accent focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-accent disabled:cursor-not-allowed disabled:opacity-50"
          >
            {busy ? "A entrar…" : "Entrar"}
            {!busy && <span aria-hidden="true">→</span>}
          </button>

          {error && (
            <div className="mt-5">
              <Alerta>Credenciais inválidas.</Alerta>
            </div>
          )}
        </form>
      </div>
    </div>
  );
}
