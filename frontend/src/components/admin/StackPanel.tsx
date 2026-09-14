"use client";

import { useState, type FormEvent } from "react";
import type { StackCategory, StackItemAdmin } from "@/lib/api/types";
import { adminFetch, reordenar, type AdminResource } from "@/lib/admin/adminApi";
import {
  Alerta,
  CabecalhoSeccao,
  Campo,
  Esqueleto,
  Etiqueta,
  IconeDescer,
  IconeEstrela,
  IconeLixo,
  IconeMais,
  IconeOlho,
  IconeSubir,
  Vazio,
  botaoIcone,
  botaoIconeAtivo,
  botaoIconePerigo,
  botaoPrimario,
  campo,
  campoCompacto,
} from "./ui";

const CATEGORIAS: { valor: StackCategory; texto: string }[] = [
  { valor: "LANGUAGE", texto: "Linguagens" },
  { valor: "FRAMEWORK", texto: "Frameworks" },
  { valor: "DATABASE", texto: "Bases de dados" },
  { valor: "TOOL", texto: "Ferramentas" },
  { valor: "CLOUD", texto: "Cloud" },
];

const NOME_DA_CATEGORIA = Object.fromEntries(CATEGORIAS.map((c) => [c.valor, c.texto])) as Record<StackCategory, string>;

/**
 * Agrupa como a capa, que usa Object.groupBy: cada categoria pela ordem em que aparece
 * pela primeira vez, e os itens dentro dela pela ordem da API.
 */
function agrupar(itens: StackItemAdmin[]) {
  const grupos = new Map<StackCategory, StackItemAdmin[]>();
  for (const item of itens) {
    grupos.set(item.category, [...(grupos.get(item.category) ?? []), item]);
  }
  return [...grupos.entries()].map(([categoria, doGrupo]) => ({ categoria, itens: doGrupo }));
}

export function StackPanel({ token, recurso }: { token: string; recurso: AdminResource<StackItemAdmin[]> }) {
  const [nome, setNome] = useState("");
  const [categoria, setCategoria] = useState<StackCategory>("LANGUAGE");
  // Uma linha de cada vez: dois cliques rapidos em ↑ enviavam duas gravacoes com a ordem antiga.
  const [ocupado, setOcupado] = useState<string | null>(null);
  const grupos = recurso.dados ? agrupar(recurso.dados) : null;
  // Os grupos seguidos: trocar dois vizinhos da mesma categoria e trocar dois vizinhos desta lista.
  const seguidos = grupos?.flatMap((g) => g.itens) ?? [];

  async function acrescentar(evento: FormEvent<HTMLFormElement>) {
    evento.preventDefault();
    const nomeLimpo = nome.trim();
    if (!nomeLimpo || ocupado) return;
    setOcupado("novo");
    // Para o fim: com o sortOrder 0 por omissao, um item novo saltava para o topo da categoria.
    const ultimaOrdem = Math.max(-1, ...(recurso.dados ?? []).map((item) => item.sortOrder));
    const res = await adminFetch(token, "stack", {
      method: "POST",
      body: { name: nomeLimpo, category: categoria, sortOrder: ultimaOrdem + 1 },
    });
    setOcupado(null);
    if (!res.ok) {
      recurso.setErro(res.status === 409 ? `"${nomeLimpo}" já está na stack.` : "Não foi possível acrescentar.");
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

  async function mover(item: StackItemAdmin, delta: -1 | 1) {
    if (ocupado) return;
    setOcupado(item.id);
    const ok = await reordenar(token, seguidos, seguidos.indexOf(item), delta, (i) => i.sortOrder, (i) => `stack/${i.id}`);
    setOcupado(null);
    recurso.setErro(ok ? null : "Não foi possível guardar a ordem.");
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
      <CabecalhoSeccao
        titulo="Stack"
        descricao="As tecnologias da capa, agrupadas como no site. As destacadas aparecem a preto, e as escondidas ficam de fora."
        acoes={
          recurso.dados && (
            <Etiqueta>
              {recurso.dados.filter((i) => i.visible).length} de {recurso.dados.length} no site
            </Etiqueta>
          )
        }
      />

      <form
        onSubmit={acrescentar}
        className="mb-8 flex flex-wrap items-end gap-3 rounded-card border border-hairline bg-surface px-5 py-4"
      >
        <Campo rotulo="Nova tecnologia" className="min-w-[200px] flex-1">
          <input className={campo} required maxLength={64} placeholder="Kafka" value={nome} onChange={(e) => setNome(e.target.value)} />
        </Campo>
        <Campo rotulo="Categoria" className="w-full sm:w-[200px]">
          <select className={campo} value={categoria} onChange={(e) => setCategoria(e.target.value as StackCategory)}>
            {CATEGORIAS.map((c) => (
              <option key={c.valor} value={c.valor}>
                {c.texto}
              </option>
            ))}
          </select>
        </Campo>
        <button type="submit" disabled={ocupado !== null} className={botaoPrimario}>
          <IconeMais />
          Acrescentar
        </button>
      </form>

      {recurso.erro && (
        <div className="mb-4">
          <Alerta>{recurso.erro}</Alerta>
        </div>
      )}

      {!grupos ? (
        !recurso.erro && <Esqueleto linhas={4} />
      ) : grupos.length === 0 ? (
        <Vazio>Ainda não há tecnologias na stack.</Vazio>
      ) : (
        <div className="grid items-start gap-5 lg:grid-cols-2">
          {grupos.map(({ categoria: nomeDaCategoria, itens }) => (
            <section key={nomeDaCategoria} className="rounded-card border border-hairline bg-surface">
              <h3 className="flex items-center justify-between border-b border-hairline px-5 py-3.5 font-mono text-mono-label uppercase tracking-[0.13em] text-ink-faint">
                {NOME_DA_CATEGORIA[nomeDaCategoria]}
                <span>{itens.length}</span>
              </h3>
              <ol>
                {itens.map((item, indice) => (
                  <li
                    key={item.id}
                    className="flex flex-wrap items-center gap-x-3 gap-y-2 border-t border-hairline px-5 py-3 first:border-t-0"
                  >
                    <span
                      className={`flex min-w-0 flex-1 flex-wrap items-center gap-2 font-body text-[15px] font-medium ${
                        item.visible ? "text-ink" : "text-ink-faint"
                      }`}
                    >
                      {item.name}
                      {!item.visible && <Etiqueta>escondida</Etiqueta>}
                    </span>
                    <select
                      aria-label={`Categoria de ${item.name}`}
                      className={campoCompacto}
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
                    <div className="flex items-center gap-1.5">
                      <button
                        type="button"
                        disabled={ocupado !== null}
                        aria-pressed={item.featured}
                        aria-label={`Destacar ${item.name}`}
                        title={item.featured ? "Tirar destaque" : "Destacar"}
                        onClick={() => editar(item, { featured: !item.featured })}
                        className={item.featured ? botaoIconeAtivo : botaoIcone}
                      >
                        <IconeEstrela cheia={item.featured} />
                      </button>
                      <button
                        type="button"
                        disabled={ocupado !== null}
                        aria-pressed={!item.visible}
                        aria-label={`Esconder ${item.name}`}
                        title={item.visible ? "Esconder do site" : "Mostrar no site"}
                        onClick={() => editar(item, { visible: !item.visible })}
                        className={item.visible ? botaoIcone : botaoIconeAtivo}
                      >
                        <IconeOlho fechado={!item.visible} />
                      </button>
                      <div className="flex">
                        <button
                          type="button"
                          disabled={ocupado !== null || indice === 0}
                          aria-label={`Subir ${item.name}`}
                          onClick={() => mover(item, -1)}
                          className={`${botaoIcone} rounded-r-none`}
                        >
                          <IconeSubir />
                        </button>
                        <button
                          type="button"
                          disabled={ocupado !== null || indice === itens.length - 1}
                          aria-label={`Descer ${item.name}`}
                          onClick={() => mover(item, 1)}
                          className={`${botaoIcone} -ml-px rounded-l-none`}
                        >
                          <IconeDescer />
                        </button>
                      </div>
                      <button
                        type="button"
                        disabled={ocupado !== null}
                        aria-label={`Apagar ${item.name}`}
                        title="Apagar"
                        onClick={() => remover(item)}
                        className={botaoIconePerigo}
                      >
                        <IconeLixo />
                      </button>
                    </div>
                  </li>
                ))}
              </ol>
            </section>
          ))}
        </div>
      )}
    </div>
  );
}
