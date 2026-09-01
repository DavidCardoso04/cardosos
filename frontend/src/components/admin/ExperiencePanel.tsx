"use client";

import { useCallback, useEffect, useState } from "react";
import type { ExperienceAdmin, ExperienceKind } from "@/lib/api/types";
import { ExperienceForm } from "./ExperienceForm";

const GRUPOS: { titulo: string; tipos: ExperienceKind[] }[] = [
  { titulo: "Percurso profissional", tipos: ["WORK", "INTERNSHIP"] },
  { titulo: "Formação", tipos: ["EDUCATION"] },
  { titulo: "Certificações", tipos: ["CERTIFICATION"] },
];

const botao = "rounded-pill border border-hairline-strong px-3 py-2 font-body text-[13px]";

export function ExperiencePanel({ token }: { token: string }) {
  const [entradas, setEntradas] = useState<ExperienceAdmin[]>([]);
  const [aberta, setAberta] = useState<string | null>(null);
  const [aCriar, setACriar] = useState(false);
  const [erro, setErro] = useState<string | null>(null);

  const carregar = useCallback(async () => {
    const res = await fetch("/api/proxy/admin/experience", {
      headers: { Authorization: `Bearer ${token}` },
    });
    if (!res.ok) {
      setErro("Não foi possível carregar o percurso.");
      return;
    }
    setErro(null);
    setEntradas(await res.json());
  }, [token]);

  // Guarda de cancelamento: se o separador fechar a meio do pedido, a resposta que chega
  // depois nao escreve num componente desmontado.
  useEffect(() => {
    let cancelado = false;

    async function primeiraLeitura() {
      const res = await fetch("/api/proxy/admin/experience", {
        headers: { Authorization: `Bearer ${token}` },
      });
      if (cancelado) return;
      if (!res.ok) {
        setErro("Não foi possível carregar o percurso.");
        return;
      }
      const dados = await res.json();
      if (cancelado) return;
      setErro(null);
      setEntradas(dados);
    }

    primeiraLeitura();
    return () => {
      cancelado = true;
    };
  }, [token]);

  async function mover(entrada: ExperienceAdmin, delta: number) {
    const res = await fetch(`/api/proxy/admin/experience/${entrada.id}`, {
      method: "PATCH",
      headers: { "Content-Type": "application/json", Authorization: `Bearer ${token}` },
      body: JSON.stringify({ sortOrder: entrada.sortOrder + delta }),
    });
    if (!res.ok) {
      setErro("Não foi possível guardar a ordem.");
      return;
    }
    carregar();
  }

  async function remover(entrada: ExperienceAdmin) {
    // Apagar leva com ela as descrições nos dois idiomas, e não há lixeira.
    if (!window.confirm(`Apagar "${entrada.organization} — ${entrada.role}"?`)) return;
    const res = await fetch(`/api/proxy/admin/experience/${entrada.id}`, {
      method: "DELETE",
      headers: { Authorization: `Bearer ${token}` },
    });
    if (!res.ok) {
      setErro("Não foi possível apagar.");
      return;
    }
    carregar();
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
          className="rounded-pill border border-ink bg-ink px-4 py-2 font-body text-[13px] font-medium text-paper"
        >
          Acrescentar entrada
        </button>
      </div>

      {erro && (
        <p role="alert" className="mb-4 font-body text-[14px] text-fault">
          {erro}
        </p>
      )}

      {aCriar && (
        <ExperienceForm
          entrada={null}
          token={token}
          onSaved={() => {
            setACriar(false);
            carregar();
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
                        carregar();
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
