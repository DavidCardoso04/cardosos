"use client";

import { useState } from "react";
import type { StackCategory, StackItemAdmin } from "@/lib/api/types";
import { adminFetch, useAdminResource } from "@/lib/admin/adminApi";
import { alerta, botao, botaoPrimario, campo, rotulo } from "./ui";

const CATEGORIAS: { valor: StackCategory; texto: string }[] = [
  { valor: "LANGUAGE", texto: "Linguagens" },
  { valor: "FRAMEWORK", texto: "Frameworks" },
  { valor: "DATABASE", texto: "Bases de dados" },
  { valor: "TOOL", texto: "Ferramentas" },
  { valor: "CLOUD", texto: "Cloud" },
];

export function StackPanel({ token }: { token: string }) {
  const recurso = useAdminResource<StackItemAdmin[]>(token, "stack", "Não foi possível carregar a stack.");
  const itens = recurso.dados ?? [];
  const [nome, setNome] = useState("");
  const [categoria, setCategoria] = useState<StackCategory>("LANGUAGE");
  // Uma linha de cada vez: dois cliques rapidos em ↑ enviavam duas vezes sortOrder-1 com
  // o valor antigo, e o item andava uma posicao em vez de duas.
  const [ocupado, setOcupado] = useState<string | null>(null);

  async function acrescentar() {
    if (!nome.trim() || ocupado) return;
    setOcupado("novo");
    const res = await adminFetch(token, "stack", {
      method: "POST",
      body: { name: nome.trim(), category: categoria },
    });
    setOcupado(null);
    if (!res.ok) {
      recurso.setErro(res.status === 409 ? `"${nome.trim()}" já está na stack.` : "Não foi possível acrescentar.");
      return;
    }
    setNome("");
    recurso.setErro(null);
    recurso.recarregar();
  }

  async function editar(item: StackItemAdmin, mudanca: Partial<StackItemAdmin>) {
    if (ocupado) return;
    setOcupado(item.id);
    const res = await adminFetch(token, `stack/${item.id}`, { method: "PATCH", body: mudanca });
    setOcupado(null);
    if (!res.ok) {
      recurso.setErro("Não foi possível guardar.");
      return;
    }
    recurso.setErro(null);
    recurso.recarregar();
  }

  async function remover(item: StackItemAdmin) {
    // Apagar não tem volta: a linha desaparece da base de dados.
    if (ocupado || !window.confirm(`Apagar "${item.name}" da stack?`)) return;
    setOcupado(item.id);
    const res = await adminFetch(token, `stack/${item.id}`, { method: "DELETE" });
    setOcupado(null);
    if (!res.ok) {
      recurso.setErro("Não foi possível apagar.");
      return;
    }
    recurso.setErro(null);
    recurso.recarregar();
  }

  return (
    <div>
      <div className="mb-6 flex flex-wrap items-end gap-2">
        <label>
          <span className={rotulo}>Tecnologia</span>
          <input
            className={campo}
            value={nome}
            maxLength={64}
            placeholder="Kafka"
            onChange={(e) => setNome(e.target.value)}
          />
        </label>
        <label>
          <span className={rotulo}>Categoria</span>
          <select className={campo} value={categoria} onChange={(e) => setCategoria(e.target.value as StackCategory)}>
            {CATEGORIAS.map((c) => (
              <option key={c.valor} value={c.valor}>
                {c.texto}
              </option>
            ))}
          </select>
        </label>
        <button type="button" onClick={acrescentar} disabled={ocupado !== null} className={botaoPrimario}>
          Acrescentar
        </button>
      </div>

      {recurso.erro && (
        <p role="alert" className={`mb-4 ${alerta}`}>
          {recurso.erro}
        </p>
      )}

      <ul className="flex flex-col">
        {itens.map((item) => (
          <li key={item.id} className="flex flex-wrap items-center justify-between gap-3 border-t border-hairline py-3">
            <div className="flex flex-wrap items-center gap-2">
              <span className="font-body text-[15px] font-medium">{item.name}</span>
              <select
                className={`${campo} w-auto py-1`}
                value={item.category}
                disabled={ocupado !== null}
                onChange={(e) => editar(item, { category: e.target.value as StackCategory })}
              >
                {CATEGORIAS.map((c) => (
                  <option key={c.valor} value={c.valor}>
                    {c.texto}
                  </option>
                ))}
              </select>
              {item.featured && <span className="font-mono text-mono-data text-ink">destaque</span>}
              {!item.visible && <span className="font-mono text-mono-data text-ink-faint">escondido</span>}
            </div>

            <div className="flex gap-2">
              <button type="button" className={botao} disabled={ocupado !== null} aria-label={`Subir ${item.name}`}
                      onClick={() => editar(item, { sortOrder: item.sortOrder - 1 })}>
                ↑
              </button>
              <button type="button" className={botao} disabled={ocupado !== null} aria-label={`Descer ${item.name}`}
                      onClick={() => editar(item, { sortOrder: item.sortOrder + 1 })}>
                ↓
              </button>
              <button type="button" className={botao} disabled={ocupado !== null} aria-pressed={item.featured}
                      onClick={() => editar(item, { featured: !item.featured })}>
                {item.featured ? "Tirar destaque" : "Destacar"}
              </button>
              <button type="button" className={botao} disabled={ocupado !== null} aria-pressed={!item.visible}
                      onClick={() => editar(item, { visible: !item.visible })}>
                {item.visible ? "Esconder" : "Mostrar"}
              </button>
              <button type="button" className={`${botao} text-fault`} disabled={ocupado !== null} onClick={() => remover(item)}>
                Apagar
              </button>
            </div>
          </li>
        ))}
      </ul>
      <div className="border-t border-hairline" />
    </div>
  );
}
