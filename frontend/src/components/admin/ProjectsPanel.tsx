"use client";

import { useState, type FormEvent } from "react";
import type { ProjectAdmin, ProjectStatus } from "@/lib/api/types";
import { adminFetch, reordenar, type AdminResource } from "@/lib/admin/adminApi";
import {
  Alerta,
  CabecalhoSeccao,
  Campo,
  Cartao,
  Confirmacao,
  Escolha,
  Esqueleto,
  Etiqueta,
  IconeDescer,
  IconeSubir,
  Interruptor,
  Ponto,
  Vazio,
  botaoIcone,
  botaoPrimario,
  botaoSecundario,
  campo,
  campoMono,
  tempoRelativo,
  type CorDoPonto,
} from "./ui";

const ESTADOS: { valor: ProjectStatus | ""; texto: string }[] = [
  { valor: "", texto: "Sem estado" },
  { valor: "DONE", texto: "Terminado" },
  { valor: "IN_PROGRESS", texto: "Em progresso" },
  { valor: "STARTING", texto: "Em início" },
  { valor: "PENDING", texto: "Pendente" },
];

const COR_DO_ESTADO: Record<ProjectStatus, CorDoPonto> = {
  DONE: "tinta",
  IN_PROGRESS: "acento",
  STARTING: "aviso",
  PENDING: "apagado",
};

/** A ordem do site: sortOrder crescente, os sem ordem no fim, e entre iguais o push mais recente. */
function ordemDoSite(a: ProjectAdmin, b: ProjectAdmin): number {
  const oa = a.sortOrder ?? Number.POSITIVE_INFINITY;
  const ob = b.sortOrder ?? Number.POSITIVE_INFINITY;
  if (oa !== ob) return oa - ob;
  return (b.pushedAt ?? "").localeCompare(a.pushedAt ?? "");
}

export function ProjectsPanel({ token, recurso }: { token: string; recurso: AdminResource<ProjectAdmin[]> }) {
  const [aberto, setAberto] = useState<string | null>(null);
  const [ocupado, setOcupado] = useState(false);
  // A API devolve-os por data de push; aqui ficam pela ordem em que o site os lista, que e a
  // que os botoes mudam. Com a ordem da API, "subir" gravava e nada mexia no ecra.
  const projetos = recurso.dados ? [...recurso.dados].sort(ordemDoSite) : null;

  async function mover(indice: number, delta: -1 | 1) {
    if (!projetos || ocupado) return;
    setOcupado(true);
    const ok = await reordenar(token, projetos, indice, delta, (p) => p.sortOrder, (p) => `projects/${p.slug}`);
    setOcupado(false);
    recurso.setErro(ok ? null : "Não foi possível guardar a ordem.");
    recurso.recarregar();
  }

  return (
    <div>
      <CabecalhoSeccao
        titulo="Projetos"
        descricao="Chegam do GitHub. Estão pela ordem do site, e a capa mostra os seis primeiros."
        acoes={
          projetos && (
            <Etiqueta>
              {projetos.filter((p) => !p.hidden).length} de {projetos.length} no site
            </Etiqueta>
          )
        }
      />

      {recurso.erro && (
        <div className="mb-4">
          <Alerta>{recurso.erro}</Alerta>
        </div>
      )}

      {!projetos ? (
        !recurso.erro && <Esqueleto />
      ) : projetos.length === 0 ? (
        <Vazio>Ainda não há projetos. Aparecem aqui depois da primeira sincronização do GitHub.</Vazio>
      ) : (
        <ol className="flex flex-col gap-3">
          {projetos.map((projeto, indice) => {
            const estaAberto = aberto === projeto.slug;
            return (
              <li key={projeto.slug}>
                <Cartao destacado={estaAberto}>
                  <div className="flex flex-wrap items-center gap-x-5 gap-y-3 px-5 py-4">
                    <span className="w-6 font-mono text-mono-data text-ink-faint">
                      {String(indice + 1).padStart(2, "0")}
                    </span>
                    <div className="min-w-0 flex-1">
                      <div className="flex flex-wrap items-center gap-2">
                        <h3 className={`font-display text-card-title ${projeto.hidden ? "text-ink-faint" : "text-ink"}`}>
                          {projeto.name}
                        </h3>
                        {projeto.featured && <Etiqueta tom="tinta">destacado</Etiqueta>}
                        {projeto.hidden && <Etiqueta>fora do site</Etiqueta>}
                      </div>
                      <p className="mt-1.5 flex flex-wrap items-center gap-x-3 gap-y-1 font-mono text-mono-data text-ink-faint">
                        <span className="inline-flex items-center gap-1.5">
                          <Ponto cor={projeto.status ? COR_DO_ESTADO[projeto.status] : "apagado"} />
                          {ESTADOS.find((e) => e.valor === (projeto.status ?? ""))?.texto}
                        </span>
                        <span>{projeto.primaryLanguage ?? "sem linguagem"}</span>
                        <span>★ {projeto.stars}</span>
                        {projeto.pushedAt && <span>atualizado {tempoRelativo(projeto.pushedAt)}</span>}
                      </p>
                    </div>
                    <div className="flex items-center gap-2">
                      <div className="flex">
                        <button
                          type="button"
                          onClick={() => mover(indice, -1)}
                          disabled={ocupado || indice === 0}
                          aria-label={`Subir ${projeto.name}`}
                          className={`${botaoIcone} rounded-r-none`}
                        >
                          <IconeSubir />
                        </button>
                        <button
                          type="button"
                          onClick={() => mover(indice, 1)}
                          disabled={ocupado || indice === projetos.length - 1}
                          aria-label={`Descer ${projeto.name}`}
                          className={`${botaoIcone} -ml-px rounded-l-none`}
                        >
                          <IconeDescer />
                        </button>
                      </div>
                      <button
                        type="button"
                        onClick={() => setAberto(estaAberto ? null : projeto.slug)}
                        aria-expanded={estaAberto}
                        className={estaAberto ? botaoPrimario : botaoSecundario}
                      >
                        {estaAberto ? "Fechar" : "Editar"}
                      </button>
                    </div>
                  </div>

                  {estaAberto && (
                    <div className="border-t border-hairline px-5 pb-6 pt-6">
                      <ProjectForm project={projeto} token={token} onSaved={recurso.recarregar} />
                    </div>
                  )}
                </Cartao>
              </li>
            );
          })}
        </ol>
      )}
    </div>
  );
}

function ProjectForm({ project, token, onSaved }: { project: ProjectAdmin; token: string; onSaved: () => void }) {
  const [estado, setEstado] = useState<ProjectStatus | "">(project.status ?? "");
  const [privado, setPrivado] = useState(project.hidden);
  const [destaque, setDestaque] = useState(project.featured);
  const [descricaoPt, setDescricaoPt] = useState(project.descriptionPt ?? "");
  const [descricaoEn, setDescricaoEn] = useState(project.descriptionEn ?? "");
  const [ficheiro, setFicheiro] = useState(project.codeFile ?? "");
  const [excerto, setExcerto] = useState(project.codeSnippet ?? "");
  const [aGuardar, setAGuardar] = useState(false);
  const [erro, setErro] = useState<string | null>(null);
  const [guardado, setGuardado] = useState(false);

  async function guardar(evento: FormEvent<HTMLFormElement>) {
    evento.preventDefault();
    setAGuardar(true);
    setErro(null);
    const res = await adminFetch(token, `projects/${project.slug}`, {
      method: "PATCH",
      // Cadeia vazia limpa o campo; null significaria "não mexer".
      body: {
        status: estado === "" ? null : estado,
        hidden: privado,
        featured: destaque,
        descriptionPt: descricaoPt,
        descriptionEn: descricaoEn,
        codeFile: ficheiro,
        codeSnippet: excerto,
      },
    });
    setAGuardar(false);
    if (!res.ok) {
      setErro("Não foi possível guardar.");
      return;
    }
    setGuardado(true);
    onSaved();
  }

  return (
    <form onSubmit={guardar} className="flex flex-col gap-7">
      <div className="flex flex-wrap items-start justify-between gap-x-10 gap-y-6">
        <Escolha
          nome={`estado-${project.slug}`}
          legenda="Estado no cartão"
          opcoes={ESTADOS}
          valor={estado}
          onMudar={(valor) => {
            setEstado(valor);
            setGuardado(false);
          }}
        />
        <div className="flex flex-col gap-4">
          <Interruptor
            ligado={destaque}
            rotulo="Destacado"
            onMudar={(ligado) => {
              setDestaque(ligado);
              setGuardado(false);
            }}
          />
          <Interruptor
            ligado={privado}
            rotulo="Fora do site"
            descricao="Fica no painel, mas o site deixa de o mostrar."
            onMudar={(ligado) => {
              setPrivado(ligado);
              setGuardado(false);
            }}
          />
        </div>
      </div>

      <div className="grid gap-4 md:grid-cols-2">
        <Campo rotulo="Descrição · Português" dica="Vazia, o site usa a descrição do repositório.">
          <textarea
            className={campo}
            rows={3}
            maxLength={2000}
            value={descricaoPt}
            onChange={(e) => {
              setDescricaoPt(e.target.value);
              setGuardado(false);
            }}
          />
        </Campo>
        <Campo rotulo="Descrição · English" dica="Vazia, o site usa a portuguesa.">
          <textarea
            className={campo}
            rows={3}
            maxLength={2000}
            value={descricaoEn}
            onChange={(e) => {
              setDescricaoEn(e.target.value);
              setGuardado(false);
            }}
          />
        </Campo>
      </div>

      <div className="grid gap-4 md:grid-cols-[minmax(0,1fr)_minmax(0,2fr)]">
        <Campo rotulo="Ficheiro do excerto" dica="Aparece por cima do código. O cartão só mostra o excerto com os dois campos.">
          <input
            className={campoMono}
            maxLength={200}
            value={ficheiro}
            placeholder="web/SystemStatusController.java"
            onChange={(e) => {
              setFicheiro(e.target.value);
              setGuardado(false);
            }}
          />
        </Campo>
        <Campo rotulo="Excerto de código" dica="Sem excerto, o cartão mostra a barra de linguagens.">
          <textarea
            spellCheck={false}
            rows={7}
            maxLength={4000}
            value={excerto}
            onChange={(e) => {
              setExcerto(e.target.value);
              setGuardado(false);
            }}
            className="block w-full rounded-[10px] bg-codeblock px-4 py-3 font-mono text-[13px] leading-relaxed text-paper placeholder:text-paper-faint focus-visible:outline-none focus-visible:ring-4 focus-visible:ring-accent/40"
          />
        </Campo>
      </div>

      {erro && <Alerta>{erro}</Alerta>}

      <div className="flex flex-wrap items-center gap-4">
        <button type="submit" disabled={aGuardar} className={botaoPrimario}>
          {aGuardar ? "A guardar…" : "Guardar"}
        </button>
        {guardado && <Confirmacao>Guardado e publicado no site.</Confirmacao>}
      </div>
    </form>
  );
}
