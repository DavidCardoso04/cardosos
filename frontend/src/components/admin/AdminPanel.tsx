"use client";

import { useCallback, useEffect, useState } from "react";
import type { ProjectSummary } from "@/lib/api/types";
import { LoginForm } from "./LoginForm";
import { MessagesPanel } from "./MessagesPanel";

type Separador = "projetos" | "mensagens";

export function AdminPanel() {
  const [token, setToken] = useState<string | null>(null);
  const [ready, setReady] = useState(false);
  const [projects, setProjects] = useState<ProjectSummary[]>([]);
  const [error, setError] = useState<string | null>(null);
  const [separador, setSeparador] = useState<Separador>("projetos");
  const [porLer, setPorLer] = useState(0);

  useEffect(() => {
    setToken(sessionStorage.getItem("cardosos-admin-token"));
    setReady(true);
  }, []);

  const load = useCallback(async (bearer: string) => {
    const res = await fetch("/api/proxy/admin/projects", {
      headers: { Authorization: `Bearer ${bearer}` },
    });
    if (res.status === 401 || res.status === 403) {
      // token expirado ou inválido — volta ao login em vez de mostrar lista vazia
      sessionStorage.removeItem("cardosos-admin-token");
      setToken(null);
      return;
    }
    if (!res.ok) {
      setError("Não foi possível carregar os projetos.");
      return;
    }
    setError(null);
    setProjects(await res.json());
  }, []);

  useEffect(() => {
    if (token) load(token);
  }, [token, load]);

  async function toggleFeatured(project: ProjectSummary) {
    if (!token) return;
    const res = await fetch(`/api/proxy/admin/projects/${project.slug}`, {
      method: "PATCH",
      headers: { "Content-Type": "application/json", Authorization: `Bearer ${token}` },
      body: JSON.stringify({ featured: !project.featured }),
    });
    if (!res.ok) {
      setError("Não foi possível guardar a alteração.");
      return;
    }
    load(token);
  }

  function logout() {
    sessionStorage.removeItem("cardosos-admin-token");
    setToken(null);
    setProjects([]);
    setSeparador("projetos");
  }

  const aba = (ativo: boolean) =>
    `rounded-pill border px-4 py-2 font-body text-[13px] font-medium ${
      ativo ? "border-ink bg-ink text-paper" : "border-hairline-strong bg-transparent text-ink"
    }`;

  // Evita mostrar o login por um instante antes de ler o sessionStorage. O min-h
  // reserva o espaco do formulario: sem ele o conteudo aparecia do nada e empurrava
  // a pagina, o que o Lighthouse media como layout shift de 0.14.
  if (!ready) {
    return <div className="min-h-[248px]" aria-hidden="true" />;
  }

  if (!token) {
    return (
      <div className="min-h-[248px]">
        <LoginForm onToken={setToken} />
      </div>
    );
  }

  return (
    <div>
      <div className="mb-6 flex flex-wrap items-center justify-between gap-3">
        <div className="flex gap-2">
          <button type="button" onClick={() => setSeparador("projetos")} className={aba(separador === "projetos")}>
            Projetos <span className="font-mono text-[11px]">{projects.length}</span>
          </button>
          <button type="button" onClick={() => setSeparador("mensagens")} className={aba(separador === "mensagens")}>
            Mensagens{" "}
            {/* Só mostra número quando há por ler: um "0" permanente é ruído. */}
            {porLer > 0 && <span className="font-mono text-[11px]">{porLer}</span>}
          </button>
        </div>
        <button
          type="button"
          onClick={logout}
          className="rounded-pill border border-hairline-strong px-4 py-2 font-body text-[13px] font-medium text-ink hover:border-ink"
        >
          Sair
        </button>
      </div>

      {error && <p role="alert" className="mb-4 font-body text-[14px] text-fault">{error}</p>}

      {separador === "mensagens" && <MessagesPanel token={token} onUnreadChange={setPorLer} />}

      <ul className={`flex flex-col ${separador === "projetos" ? "" : "hidden"}`}>
        {projects.map((project) => (
          <li
            key={project.slug}
            className="flex flex-wrap items-center justify-between gap-4 border-t border-hairline py-4"
          >
            <div>
              <p className="font-display text-[17px] font-semibold">{project.name}</p>
              <p className="font-mono text-mono-data text-ink-faint">
                ★ {project.stars} · {project.primaryLanguage ?? "—"}
              </p>
            </div>
            <button
              type="button"
              onClick={() => toggleFeatured(project)}
              aria-pressed={project.featured}
              className={`rounded-pill border px-4 py-2 font-body text-[13px] font-medium ${
                project.featured
                  ? "border-ink bg-ink text-paper"
                  : "border-hairline-strong bg-transparent text-ink"
              }`}
            >
              {project.featured ? "Destacado" : "Destacar"}
            </button>
          </li>
        ))}
      </ul>
      {separador === "projetos" && <div className="border-t border-hairline" />}
    </div>
  );
}
