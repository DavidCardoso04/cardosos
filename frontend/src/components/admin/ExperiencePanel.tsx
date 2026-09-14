"use client";

import { useState } from "react";
import type { ExperienceAdmin, ExperienceKind } from "@/lib/api/types";
import { adminFetch, type AdminResource } from "@/lib/admin/adminApi";
import { ExperienceForm } from "./ExperienceForm";
import {
  Alerta,
  CabecalhoSeccao,
  Cartao,
  Esqueleto,
  Etiqueta,
  IconeLixo,
  IconeMais,
  Ponto,
  Vazio,
  botaoIconePerigo,
  botaoPrimario,
  botaoSecundario,
  mesAno,
} from "./ui";

const GRUPOS: { titulo: string; tipos: ExperienceKind[] }[] = [
  { titulo: "Percurso profissional", tipos: ["WORK", "INTERNSHIP"] },
  { titulo: "Formação", tipos: ["EDUCATION"] },
  { titulo: "Certificações", tipos: ["CERTIFICATION"] },
];

function periodo(entrada: ExperienceAdmin): string {
  if (entrada.kind === "CERTIFICATION") {
    return entrada.expiresAt
      ? `${mesAno(entrada.startDate)} · até ${mesAno(entrada.expiresAt)}`
      : `emitida ${mesAno(entrada.startDate)}`;
  }
  return `${mesAno(entrada.startDate)} → ${entrada.endDate ? mesAno(entrada.endDate) : "agora"}`;
}

/**
 * O percurso pela ordem do site, a data de inicio da mais recente para a mais antiga.
 *
 * Os botoes de subir e descer sairam a 2026-09-14. Gravavam o sortOrder, e nem o site
 * nem a API de leitura o usam para ordenar o percurso: carregar neles nao mudava nada.
 */
export function ExperiencePanel({ token, recurso }: { token: string; recurso: AdminResource<ExperienceAdmin[]> }) {
  const entradas = recurso.dados;
  const [aberta, setAberta] = useState<string | null>(null);
  const [aCriar, setACriar] = useState(false);

  async function remover(entrada: ExperienceAdmin) {
    // Apagar leva com ela as descrições nos dois idiomas, e não há lixeira.
    if (!window.confirm(`Apagar "${entrada.organization} — ${entrada.role}"? Não há forma de a recuperar.`)) return;
    const res = await adminFetch(token, `experience/${entrada.id}`, { method: "DELETE" });
    if (!res.ok) {
      recurso.setErro("Não foi possível apagar.");
      return;
    }
    recurso.setErro(null);
    recurso.recarregar();
  }

  return (
    <div>
      <CabecalhoSeccao
        titulo="Percurso"
        descricao="Trabalho, estágios, formação e certificações. O site ordena-os pela data de início."
        acoes={
          <button
            type="button"
            onClick={() => {
              setACriar(true);
              setAberta(null);
            }}
            disabled={aCriar}
            className={botaoPrimario}
          >
            <IconeMais />
            Nova entrada
          </button>
        }
      />

      {recurso.erro && (
        <div className="mb-4">
          <Alerta>{recurso.erro}</Alerta>
        </div>
      )}

      {aCriar && (
        <Cartao destacado className="mb-10">
          <div className="border-b border-hairline px-5 py-4">
            <h3 className="font-display text-card-title">Nova entrada</h3>
          </div>
          <div className="px-5 pb-6 pt-6">
            <ExperienceForm
              entrada={null}
              token={token}
              onSaved={() => {
                setACriar(false);
                recurso.recarregar();
              }}
              onCancel={() => setACriar(false)}
            />
          </div>
        </Cartao>
      )}

      {!entradas ? (
        !recurso.erro && <Esqueleto />
      ) : entradas.length === 0 ? (
        !aCriar && <Vazio>Ainda não há entradas no percurso.</Vazio>
      ) : (
        <div className="flex flex-col gap-10">
          {GRUPOS.map((grupo) => {
            const doGrupo = entradas.filter((e) => grupo.tipos.includes(e.kind));
            if (doGrupo.length === 0) return null;

            return (
              <section key={grupo.titulo}>
                <h3 className="mb-4 flex items-center gap-3 font-mono text-mono-label uppercase tracking-[0.13em] text-ink-faint">
                  {grupo.titulo}
                  <span aria-hidden="true" className="h-px flex-1 bg-hairline" />
                  <span>{doGrupo.length}</span>
                </h3>
                <ol className="flex flex-col gap-3">
                  {doGrupo.map((entrada) => {
                    const estaAberta = aberta === entrada.id;
                    const atual = entrada.kind !== "CERTIFICATION" && !entrada.endDate;
                    return (
                      <li key={entrada.id}>
                        <Cartao destacado={estaAberta}>
                          <div className="flex flex-wrap items-center gap-x-6 gap-y-3 px-5 py-4">
                            <p className="w-full font-mono text-mono-data text-ink-faint sm:w-[150px] sm:shrink-0">
                              {periodo(entrada)}
                            </p>
                            <div className="min-w-0 flex-1">
                              <div className="flex flex-wrap items-center gap-2">
                                <p className="font-display text-card-title">{entrada.organization}</p>
                                {atual && (
                                  <Etiqueta tom="acento">
                                    <Ponto cor="acento" />
                                    atual
                                  </Etiqueta>
                                )}
                              </div>
                              <p className="mt-0.5 font-body text-body text-ink-soft">
                                {entrada.role}
                                {entrada.location && <span className="text-ink-faint"> · {entrada.location}</span>}
                              </p>
                            </div>
                            <div className="flex items-center gap-2">
                              <button
                                type="button"
                                aria-expanded={estaAberta}
                                onClick={() => {
                                  setACriar(false);
                                  setAberta(estaAberta ? null : entrada.id);
                                }}
                                className={estaAberta ? botaoPrimario : botaoSecundario}
                              >
                                {estaAberta ? "Fechar" : "Editar"}
                              </button>
                              <button
                                type="button"
                                onClick={() => remover(entrada)}
                                aria-label={`Apagar ${entrada.organization}`}
                                title="Apagar"
                                className={botaoIconePerigo}
                              >
                                <IconeLixo />
                              </button>
                            </div>
                          </div>

                          {estaAberta && (
                            <div className="border-t border-hairline px-5 pb-6 pt-6">
                              <ExperienceForm
                                entrada={entrada}
                                token={token}
                                onSaved={() => {
                                  setAberta(null);
                                  recurso.recarregar();
                                }}
                                onCancel={() => setAberta(null)}
                              />
                            </div>
                          )}
                        </Cartao>
                      </li>
                    );
                  })}
                </ol>
              </section>
            );
          })}
        </div>
      )}
    </div>
  );
}
