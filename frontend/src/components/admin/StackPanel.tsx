"use client";

import { useCallback, useEffect, useState } from "react";
import type { StackCategory, StackItemAdmin } from "@/lib/api/types";

const CATEGORIAS: { valor: StackCategory; texto: string }[] = [
  { valor: "LANGUAGE", texto: "Linguagens" },
  { valor: "FRAMEWORK", texto: "Frameworks" },
  { valor: "DATABASE", texto: "Bases de dados" },
  { valor: "TOOL", texto: "Ferramentas" },
  { valor: "CLOUD", texto: "Cloud" },
];

const campo =
  "rounded-chip border border-hairline-strong bg-surface px-3 py-2 font-body text-[14px] text-ink";
const botao = "rounded-pill border border-hairline-strong px-3 py-2 font-body text-[13px]";

export function StackPanel({ token }: { token: string }) {
  const [itens, setItens] = useState<StackItemAdmin[]>([]);
  const [nome, setNome] = useState("");
  const [categoria, setCategoria] = useState<StackCategory>("LANGUAGE");
  const [erro, setErro] = useState<string | null>(null);

  const carregar = useCallback(async () => {
    const res = await fetch("/api/proxy/admin/stack", {
      headers: { Authorization: `Bearer ${token}` },
    });
    if (!res.ok) {
      setErro("Não foi possível carregar a stack.");
      return;
    }
    setErro(null);
    setItens(await res.json());
  }, [token]);

  // Guarda de cancelamento: se o separador fechar a meio do pedido, a resposta que chega
  // depois nao escreve num componente desmontado.
  useEffect(() => {
    let cancelado = false;

    async function primeiraLeitura() {
      const res = await fetch("/api/proxy/admin/stack", {
        headers: { Authorization: `Bearer ${token}` },
      });
      if (cancelado) return;
      if (!res.ok) {
        setErro("Não foi possível carregar a stack.");
        return;
      }
      const dados = await res.json();
      if (cancelado) return;
      setErro(null);
      setItens(dados);
    }

    primeiraLeitura();
    return () => {
      cancelado = true;
    };
  }, [token]);

  async function acrescentar() {
    if (!nome.trim()) return;
    const res = await fetch("/api/proxy/admin/stack", {
      method: "POST",
      headers: { "Content-Type": "application/json", Authorization: `Bearer ${token}` },
      body: JSON.stringify({ name: nome.trim(), category: categoria }),
    });
    if (res.status === 409) {
      setErro(`"${nome.trim()}" já está na stack.`);
      return;
    }
    if (!res.ok) {
      setErro("Não foi possível acrescentar.");
      return;
    }
    setNome("");
    setErro(null);
    carregar();
  }

  async function editar(item: StackItemAdmin, mudanca: Partial<StackItemAdmin>) {
    const res = await fetch(`/api/proxy/admin/stack/${item.id}`, {
      method: "PATCH",
      headers: { "Content-Type": "application/json", Authorization: `Bearer ${token}` },
      body: JSON.stringify(mudanca),
    });
    if (!res.ok) {
      setErro("Não foi possível guardar.");
      return;
    }
    setErro(null);
    carregar();
  }

  async function remover(item: StackItemAdmin) {
    // Apagar não tem volta: a linha desaparece da base de dados.
    if (!window.confirm(`Apagar "${item.name}" da stack?`)) return;
    const res = await fetch(`/api/proxy/admin/stack/${item.id}`, {
      method: "DELETE",
      headers: { Authorization: `Bearer ${token}` },
    });
    if (!res.ok) {
      setErro("Não foi possível apagar.");
      return;
    }
    setErro(null);
    carregar();
  }

  return (
    <div>
      <div className="mb-6 flex flex-wrap items-end gap-2">
        <label>
          <span className="mb-1 block font-mono text-mono-label uppercase tracking-[0.13em] text-ink-faint">
            Tecnologia
          </span>
          <input
            className={campo}
            value={nome}
            maxLength={64}
            placeholder="Kafka"
            onChange={(e) => setNome(e.target.value)}
          />
        </label>
        <label>
          <span className="mb-1 block font-mono text-mono-label uppercase tracking-[0.13em] text-ink-faint">
            Categoria
          </span>
          <select className={campo} value={categoria} onChange={(e) => setCategoria(e.target.value as StackCategory)}>
            {CATEGORIAS.map((c) => (
              <option key={c.valor} value={c.valor}>
                {c.texto}
              </option>
            ))}
          </select>
        </label>
        <button
          type="button"
          onClick={acrescentar}
          className="rounded-pill border border-ink bg-ink px-4 py-2 font-body text-[13px] font-medium text-paper"
        >
          Acrescentar
        </button>
      </div>

      {erro && (
        <p role="alert" className="mb-4 font-body text-[14px] text-fault">
          {erro}
        </p>
      )}

      <ul className="flex flex-col">
        {itens.map((item) => (
          <li key={item.id} className="flex flex-wrap items-center justify-between gap-3 border-t border-hairline py-3">
            <div className="flex flex-wrap items-center gap-2">
              <span className="font-body text-[15px] font-medium">{item.name}</span>
              <select
                className={`${campo} py-1`}
                value={item.category}
                onChange={(e) => editar(item, { category: e.target.value as StackCategory })}
              >
                {CATEGORIAS.map((c) => (
                  <option key={c.valor} value={c.valor}>
                    {c.texto}
                  </option>
                ))}
              </select>
              {item.featured && <span className="font-mono text-mono-data text-accent">destaque</span>}
              {!item.visible && <span className="font-mono text-mono-data text-ink-faint">escondido</span>}
            </div>

            <div className="flex gap-2">
              <button type="button" className={botao} aria-label={`Subir ${item.name}`}
                      onClick={() => editar(item, { sortOrder: item.sortOrder - 1 })}>
                ↑
              </button>
              <button type="button" className={botao} aria-label={`Descer ${item.name}`}
                      onClick={() => editar(item, { sortOrder: item.sortOrder + 1 })}>
                ↓
              </button>
              <button type="button" className={botao} aria-pressed={item.featured}
                      onClick={() => editar(item, { featured: !item.featured })}>
                {item.featured ? "Tirar destaque" : "Destacar"}
              </button>
              <button type="button" className={botao} aria-pressed={!item.visible}
                      onClick={() => editar(item, { visible: !item.visible })}>
                {item.visible ? "Esconder" : "Mostrar"}
              </button>
              <button type="button" className={`${botao} text-fault`} onClick={() => remover(item)}>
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
