"use client";

import { useState } from "react";
import type { ProjectAdmin } from "@/lib/api/types";
import { esquecerToken, useAdminToken } from "@/lib/admin/useAdminToken";
import { adminFetch, useAdminResource } from "@/lib/admin/adminApi";
import { LoginForm } from "./LoginForm";
import { MessagesPanel } from "./MessagesPanel";
import { ProjectForm } from "./ProjectForm";
import { ProfilePanel } from "./ProfilePanel";
import { StackPanel } from "./StackPanel";
import { ExperiencePanel } from "./ExperiencePanel";
import { alerta, botao, botaoSecundario } from "./ui";

type Separador = "projetos" | "perfil" | "experiencia" | "stack" | "mensagens";

export function AdminPanel() {
  // O token vem do sessionStorage por useSyncExternalStore: ler num efeito e escrever no
  // estado renderizava duas vezes e era o que o linter apanhava.
  const token = useAdminToken();

  // O min-h reserva o espaco do formulario: sem ele o conteudo aparecia do nada e
  // empurrava a pagina, o que o Lighthouse media como layout shift de 0.14.
  if (!token) {
    return (
      <div className="min-h-[248px]">
        <LoginForm />
      </div>
    );
  }

  return <PainelComSessao token={token} />;
}

/** Separado para os hooks de leitura so correrem com sessao iniciada. */
function PainelComSessao({ token }: { token: string }) {
  const projetos = useAdminResource<ProjectAdmin[]>(token, "projects", "Não foi possível carregar os projetos.");
  const projects = projetos.dados ?? [];
  const [aberto, setAberto] = useState<string | null>(null);
  const [aSincronizar, setASincronizar] = useState(false);
  const [separador, setSeparador] = useState<Separador>("projetos");
  const [porLer, setPorLer] = useState(0);

  // RF-02: a ordem existia no back-end e no endpoint, e nunca teve controlo nenhum.
  async function mover(project: ProjectAdmin, delta: number) {
    const atual = project.sortOrder ?? 0;
    const res = await adminFetch(token, `projects/${project.slug}`, {
      method: "PATCH",
      body: { sortOrder: atual + delta },
    });
    if (!res.ok) {
      projetos.setErro("Não foi possível guardar a ordem.");
      return;
    }
    projetos.recarregar();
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
    setASincronizar(true);
    projetos.setErro(null);

    const fontes = ["github", "wakatime"] as const;
    const respostas = await Promise.all(
      fontes.map((fonte) => adminFetch(token, `sync/${fonte}`, { method: "POST" }).then((r) => ({ fonte, ok: r.ok }))),
    );

    setASincronizar(false);
    const falhadas = respostas.filter((r) => !r.ok).map((r) => r.fonte);
    projetos.setErro(falhadas.length === 0 ? null : `Falhou a sincronização: ${falhadas.join(", ")}.`);
    projetos.recarregar();
  }

  function logout() {
    esquecerToken();
  }

  const aba = (ativo: boolean) =>
    `rounded-pill border px-4 py-2 font-body text-[13px] font-medium ${
      ativo ? "border-ink bg-ink text-paper" : "border-hairline-strong bg-transparent text-ink"
    }`;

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
          <button type="button" onClick={sincronizar} disabled={aSincronizar} className={botaoSecundario}>
            {aSincronizar ? "A sincronizar…" : "Sincronizar agora"}
          </button>
          <button type="button" onClick={logout} className={botaoSecundario}>
            Sair
          </button>
        </div>
      </div>

      {projetos.erro && <p role="alert" className={`mb-4 ${alerta}`}>{projetos.erro}</p>}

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
                <button type="button" onClick={() => mover(project, -1)} aria-label={`Subir ${project.name}`} className={botao}>
                  ↑
                </button>
                <button type="button" onClick={() => mover(project, 1)} aria-label={`Descer ${project.name}`} className={botao}>
                  ↓
                </button>
                <button
                  type="button"
                  onClick={() => setAberto(aberto === project.slug ? null : project.slug)}
                  aria-expanded={aberto === project.slug}
                  className={`${botao} font-medium`}
                >
                  {aberto === project.slug ? "Fechar" : "Editar"}
                </button>
              </div>
            </div>

            {aberto === project.slug && (
              <ProjectForm project={project} token={token} onSaved={projetos.recarregar} />
            )}
          </li>
        ))}
      </ul>
      {separador === "projetos" && <div className="border-t border-hairline" />}
    </div>
  );
}
