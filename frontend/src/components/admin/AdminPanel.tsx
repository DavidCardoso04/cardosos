"use client";

import { useCallback, useEffect, useState } from "react";
import type { ProjectAdmin } from "@/lib/api/types";
import { LoginForm } from "./LoginForm";
import { MessagesPanel } from "./MessagesPanel";
import { ProjectForm } from "./ProjectForm";
import { ProfilePanel } from "./ProfilePanel";
import { StackPanel } from "./StackPanel";
import { ExperiencePanel } from "./ExperiencePanel";

type Separador = "projetos" | "perfil" | "experiencia" | "stack" | "mensagens";

export function AdminPanel() {
  const [token, setToken] = useState<string | null>(null);
  const [ready, setReady] = useState(false);
  const [projects, setProjects] = useState<ProjectAdmin[]>([]);
  const [aberto, setAberto] = useState<string | null>(null);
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

  // RF-02: a ordem existia no back-end e no endpoint, e nunca teve controlo nenhum.
  async function mover(project: ProjectAdmin, delta: number) {
    if (!token) return;
    const atual = project.sortOrder ?? 0;
    const res = await fetch(`/api/proxy/admin/projects/${project.slug}`, {
      method: "PATCH",
      headers: { "Content-Type": "application/json", Authorization: `Bearer ${token}` },
      body: JSON.stringify({ sortOrder: atual + delta }),
    });
    if (!res.ok) {
      setError("Não foi possível guardar a ordem.");
      return;
    }
    load(token);
  }

  async function sincronizar() {
    if (!token) return;
    const res = await fetch("/api/proxy/admin/sync/github", {
      method: "POST",
      headers: { Authorization: `Bearer ${token}` },
    });
    setError(res.ok ? null : "Não foi possível pedir a sincronização.");
    if (res.ok) load(token);
  }

  function logout() {
    sessionStorage.removeItem("cardosos-admin-token");
    setToken(null);
    setProjects([]);
    setAberto(null);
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
          <button type="button" onClick={() => setSeparador("perfil")} className={aba(separador === "perfil")}>
            Perfil
          </button>
          <button type="button" onClick={() => setSeparador("experiencia")} className={aba(separador === "experiencia")}>
            Percurso
          </button>
          <button type="button" onClick={() => setSeparador("stack")} className={aba(separador === "stack")}>
            Stack
          </button>
          <button type="button" onClick={() => setSeparador("mensagens")} className={aba(separador === "mensagens")}>
            Mensagens{" "}
            {/* Só mostra número quando há por ler: um "0" permanente é ruído. */}
            {porLer > 0 && <span className="font-mono text-[11px]">{porLer}</span>}
          </button>
        </div>
        <div className="flex gap-2">
          <button
            type="button"
            onClick={sincronizar}
            className="rounded-pill border border-hairline-strong px-4 py-2 font-body text-[13px] font-medium text-ink hover:border-ink"
          >
            Sincronizar agora
          </button>
          <button
            type="button"
            onClick={logout}
            className="rounded-pill border border-hairline-strong px-4 py-2 font-body text-[13px] font-medium text-ink hover:border-ink"
          >
            Sair
          </button>
        </div>
      </div>

      {error && <p role="alert" className="mb-4 font-body text-[14px] text-fault">{error}</p>}

      {separador === "perfil" && <ProfilePanel token={token} />}
      {separador === "experiencia" && <ExperiencePanel token={token} />}
      {separador === "stack" && <StackPanel token={token} />}
      {separador === "mensagens" && <MessagesPanel token={token} onUnreadChange={setPorLer} />}

      <ul className={`flex flex-col ${separador === "projetos" ? "" : "hidden"}`}>
        {projects.map((project) => (
          <li key={project.slug} className="border-t border-hairline py-4">
            <div className="flex flex-wrap items-center justify-between gap-4">
              <div>
                <p className="font-display text-[17px] font-semibold">{project.name}</p>
                <p className="font-mono text-mono-data text-ink-faint">
                  ★ {project.stars} · {project.primaryLanguage ?? "—"}
                  {project.status ? ` · ${project.status}` : " · sem estado"}
                  {project.hidden && " · privado"}
                  {project.featured && " · destacado"}
                </p>
              </div>
              <div className="flex gap-2">
                <button
                  type="button"
                  onClick={() => mover(project, -1)}
                  aria-label={`Subir ${project.name}`}
                  className="rounded-pill border border-hairline-strong px-3 py-2 font-body text-[13px]"
                >
                  ↑
                </button>
                <button
                  type="button"
                  onClick={() => mover(project, 1)}
                  aria-label={`Descer ${project.name}`}
                  className="rounded-pill border border-hairline-strong px-3 py-2 font-body text-[13px]"
                >
                  ↓
                </button>
                <button
                  type="button"
                  onClick={() => setAberto(aberto === project.slug ? null : project.slug)}
                  aria-expanded={aberto === project.slug}
                  className="rounded-pill border border-hairline-strong px-4 py-2 font-body text-[13px] font-medium"
                >
                  {aberto === project.slug ? "Fechar" : "Editar"}
                </button>
              </div>
            </div>

            {aberto === project.slug && (
              <ProjectForm project={project} token={token} onSaved={() => load(token)} />
            )}
          </li>
        ))}
      </ul>
      {separador === "projetos" && <div className="border-t border-hairline" />}
    </div>
  );
}
