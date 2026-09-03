"use client";

import { useState } from "react";
import type { ExperienceAdmin, ExperienceKind } from "@/lib/api/types";
import { adminFetch, useAdminResource } from "@/lib/admin/adminApi";
import { ExperienceForm } from "./ExperienceForm";
import { alerta, botao, botaoPrimario } from "./ui";

const GRUPOS: { titulo: string; tipos: ExperienceKind[] }[] = [
  { titulo: "Percurso profissional", tipos: ["WORK", "INTERNSHIP"] },
  { titulo: "Formação", tipos: ["EDUCATION"] },
  { titulo: "Certificações", tipos: ["CERTIFICATION"] },
];

export function ExperiencePanel({ token }: { token: string }) {
  const recurso = useAdminResource<ExperienceAdmin[]>(token, "experience", "Não foi possível carregar o percurso.");
  const entradas = recurso.dados ?? [];
  const [aberta, setAberta] = useState<string | null>(null);
  const [aCriar, setACriar] = useState(false);

  async function mover(entrada: ExperienceAdmin, delta: number) {
    const res = await adminFetch(token, `experience/${entrada.id}`, {
      method: "PATCH",
      body: { sortOrder: entrada.sortOrder + delta },
    });
    if (!res.ok) {
      recurso.setErro("Não foi possível guardar a ordem.");
      return;
    }
    recurso.recarregar();
  }

  async function remover(entrada: ExperienceAdmin) {
    // Apagar leva com ela as descrições nos dois idiomas, e não há lixeira.
    if (!window.confirm(`Apagar "${entrada.organization} — ${entrada.role}"?`)) return;
    const res = await adminFetch(token, `experience/${entrada.id}`, { method: "DELETE" });
    if (!res.ok) {
      recurso.setErro("Não foi possível apagar.");
      return;
    }
    recurso.recarregar();
  }

  return (
    <div>
      <div className="mb-5">
        <button
          type="button"
          onClick={() => {
            setACriar(true);
            setAberta(null);
          }}
          className={botaoPrimario}
        >
          Acrescentar entrada
        </button>
      </div>

      {recurso.erro && (
        <p role="alert" className={`mb-4 ${alerta}`}>
          {recurso.erro}
        </p>
      )}

      {aCriar && (
        <ExperienceForm
          entrada={null}
          token={token}
          onSaved={() => {
            setACriar(false);
            recurso.recarregar();
          }}
          onCancel={() => setACriar(false)}
        />
      )}

      {GRUPOS.map((grupo) => {
        const doGrupo = entradas.filter((e) => grupo.tipos.includes(e.kind));
        if (doGrupo.length === 0) return null;

        return (
          <section key={grupo.titulo} className="mt-8 first:mt-6">
            <h3 className="mb-2 font-mono text-mono-label uppercase tracking-[0.13em] text-ink-faint">
              {grupo.titulo}
            </h3>
            <ul className="flex flex-col">
              {doGrupo.map((entrada) => (
                <li key={entrada.id} className="border-t border-hairline py-4">
                  <div className="flex flex-wrap items-center justify-between gap-3">
                    <div>
                      <p className="font-display text-[16px] font-semibold">
                        {entrada.organization} <span className="font-body text-ink-faint">— {entrada.role}</span>
                      </p>
                      <p className="font-mono text-mono-data text-ink-faint">
                        {entrada.startDate}
                        {entrada.endDate ? ` → ${entrada.endDate}` : entrada.kind === "CERTIFICATION" ? "" : " → agora"}
                      </p>
                    </div>
                    <div className="flex gap-2">
                      <button type="button" className={botao} aria-label={`Subir ${entrada.organization}`}
                              onClick={() => mover(entrada, -1)}>
                        ↑
                      </button>
                      <button type="button" className={botao} aria-label={`Descer ${entrada.organization}`}
                              onClick={() => mover(entrada, 1)}>
                        ↓
                      </button>
                      <button
                        type="button"
                        className={botao}
                        aria-expanded={aberta === entrada.id}
                        onClick={() => {
                          setACriar(false);
                          setAberta(aberta === entrada.id ? null : entrada.id);
                        }}
                      >
                        {aberta === entrada.id ? "Fechar" : "Editar"}
                      </button>
                      <button type="button" className={`${botao} text-fault`} onClick={() => remover(entrada)}>
                        Apagar
                      </button>
                    </div>
                  </div>

                  {aberta === entrada.id && (
                    <ExperienceForm
                      entrada={entrada}
                      token={token}
                      onSaved={() => {
                        setAberta(null);
                        recurso.recarregar();
                      }}
                      onCancel={() => setAberta(null)}
                    />
                  )}
                </li>
              ))}
              <li className="border-t border-hairline" />
            </ul>
          </section>
        );
      })}
    </div>
  );
}
