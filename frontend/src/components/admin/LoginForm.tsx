"use client";

import { useState } from "react";
import { guardarToken } from "@/lib/admin/useAdminToken";

/** Guardar o token avisa o store; nao ha prop de retorno porque nao e precisa. */
export function LoginForm() {
  const [error, setError] = useState(false);
  const [busy, setBusy] = useState(false);

  async function onSubmit(event: React.FormEvent<HTMLFormElement>) {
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

  const field =
    "w-full rounded-[9px] border border-hairline-strong bg-surface px-3 py-2.5 font-body text-[14px] text-ink outline-none focus-visible:border-accent";
  const label = "mb-1.5 block font-mono text-mono-label uppercase text-ink-faint";

  return (
    <form onSubmit={onSubmit} className="max-w-[360px]">
      <div className="mb-4">
        <label className={label} htmlFor="email">Email</label>
        <input id="email" name="email" type="email" required className={field} />
      </div>
      <div className="mb-5">
        <label className={label} htmlFor="password">Password</label>
        <input id="password" name="password" type="password" required className={field} />
      </div>
      <button
        type="submit"
        disabled={busy}
        className="rounded-pill bg-ink px-[26px] py-3 font-body text-[14px] font-medium text-paper hover:bg-accent disabled:opacity-50"
      >
        {busy ? "A entrar…" : "Entrar"}
      </button>
      {error && <p role="alert" className="mt-4 font-body text-[14px] text-fault">Credenciais inválidas.</p>}
    </form>
  );
}
