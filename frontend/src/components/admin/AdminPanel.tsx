"use client";

import { useCallback, useEffect, useState } from "react";
import type { ProjectAdmin } from "@/lib/api/types";
import { esquecerToken, useAdminToken } from "@/lib/admin/useAdminToken";
import { LoginForm } from "./LoginForm";
import { MessagesPanel } from "./MessagesPanel";
import { ProjectForm } from "./ProjectForm";
import { ProfilePanel } from "./ProfilePanel";
import { StackPanel } from "./StackPanel";
import { ExperiencePanel } from "./ExperiencePanel";

type Separador = "projetos" | "perfil" | "experiencia" | "stack" | "mensagens";

export function AdminPanel() {
  // O token vem do sessionStorage por useSyncExternalStore: ler num efeito e escrever no
  // estado renderizava duas vezes e era o que o linter apanhava.
  const token = useAdminToken();
  const [projects, setProjects] = useState<ProjectAdmin[]>([]);
  const [aberto, setAberto] = useState<string | null>(null);
  const [aSincronizar, setASincronizar] = useState(false);
  const [error, setError] = useState<string | null>(null);
  const [separador, setSeparador] = useState<Separador>("projetos");
  const [porLer, setPorLer] = useState(0);

  const load = useCallback(async (bearer: string) => {
    const res = await fetch("/api/proxy/admin/projects", {
      headers: { Authorization: `Bearer ${bearer}` },
    });
    if (res.status === 401 || res.status === 403) {
      // token expirado ou inválido — volta ao login em vez de mostrar lista vazia
      esquecerToken();
      return;
    }
    if (!res.ok) {
      setError("Não foi possível carregar os projetos.");
      return;
    }
    setError(null);
    setProjects(await res.json());
  }, []);

  // Guarda de cancelamento: sair da pagina a meio do pedido fazia a resposta chegar a um
  // componente ja desmontado.
  useEffect(() => {
    if (!token) return;
    let cancelado = false;

    async function primeiraLeitura(bearer: string) {
      const res = await fetch("/api/proxy/admin/projects", {
        headers: { Authorization: `Bearer ${bearer}` },
      });
      if (cancelado) return;
      if (res.status === 401 || res.status === 403) {
        esquecerToken();
        return;
      }
      if (!res.ok) {
        setError("Não foi possível carregar os projetos.");
        return;
      }
      const dados = await res.json();
      if (cancelado) return;
      setError(null);
      setProjects(dados);
    }

    primeiraLeitura(token);
    return () => {
      cancelado = true;
    };
  }, [token]);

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

  /**
   * As duas fontes de uma vez. Ate 2026-09-01 so pedia a do GitHub, e a da WakaTime
   * ficava a espera do cron das 03:30 — com o servidor desligado a essa hora, esperava
   * para sempre.
   *
   * Em paralelo e nao em fila: sao independentes, e uma falhar nao e razao para a outra
   * nao correr. O nome da que falhou vai na mensagem — "nao foi possivel sincronizar"
   * sem dizer o que falhou obriga a ir aos registos.
   */
  async function sincronizar() {
    if (!token) return;
    setASincronizar(true);
    setError(null);

    const fontes = ["github", "wakatime"] as const;
    const respostas = await Promise.all(
      fontes.map((fonte) =>
        fetch(`/api/proxy/admin/sync/${fonte}`, {
          method: "POST",
          headers: { Authorization: `Bearer ${token}` },
        }).then(
          (r) => ({ fonte, ok: r.ok }),
          () => ({ fonte, ok: false }),
        ),
      ),
    );

    setASincronizar(false);
    const falhadas = respostas.filter((r) => !r.ok).map((r) => r.fonte);
    setError(falhadas.length === 0 ? null : `Falhou a sincronização: ${falhadas.join(", ")}.`);
    load(token);
  }

  function logout() {
    esquecerToken();
    setProjects([]);
    setAberto(null);
    setSeparador("projetos");
  }

  const aba = (ativo: boolean) =>
    `rounded-pill border px-4 py-2 font-body text-[13px] font-medium ${
      ativo ? "border-ink bg-ink text-paper" : "border-hairline-strong bg-transparent text-ink"
    }`;

  // O min-h reserva o espaco do formulario: sem ele o conteudo aparecia do nada e
  // empurrava a pagina, o que o Lighthouse media como layout shift de 0.14.
  if (!token) {
    return (
      <div className="min-h-[248px]">
        <LoginForm />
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
            disabled={aSincronizar}
            className="rounded-pill border border-hairline-strong px-4 py-2 font-body text-[13px] font-medium text-ink hover:border-ink disabled:opacity-60"
          >
            {aSincronizar ? "A sincronizar…" : "Sincronizar agora"}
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
