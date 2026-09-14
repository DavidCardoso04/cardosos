"use client";

import { useCallback, useEffect, useState } from "react";
import { esquecerToken } from "./useAdminToken";

/**
 * Resultado de um pedido ao painel. `status: 0` e "nem chegou a haver resposta" — rede
 * em baixo, servidor do Next a reiniciar, separador offline.
 */
export type AdminResult<T> =
  | { ok: true; status: number; data: T }
  | { ok: false; status: number; text: string };

/**
 * Um unico caminho para todos os pedidos do painel de administracao.
 *
 * Nunca lanca — e a mesma regra do apiFetch do site publico. Ate 2026-09-03 cada painel
 * fazia o seu `await fetch()` sem try/catch: uma falha de rede rejeitava a promise, o
 * React engolia-a, e o botao ficava em "A guardar…" para sempre sem erro nenhum.
 *
 * Um 401/403 termina a sessao aqui, para todos os paineis. Antes so o AdminPanel o fazia;
 * os outros mostravam "nao foi possivel carregar" com um token expirado.
 */
export async function adminFetch<T = unknown>(
  token: string,
  path: string,
  init: { method?: "GET" | "POST" | "PATCH" | "DELETE"; body?: unknown } = {},
): Promise<AdminResult<T>> {
  const method = init.method ?? "GET";
  try {
    const res = await fetch(`/api/proxy/admin/${path}`, {
      method,
      headers: {
        Authorization: `Bearer ${token}`,
        ...(init.body !== undefined ? { "Content-Type": "application/json" } : {}),
      },
      body: init.body !== undefined ? JSON.stringify(init.body) : undefined,
      cache: "no-store",
    });

    if (res.status === 401 || res.status === 403) {
      esquecerToken();
      return { ok: false, status: res.status, text: "" };
    }

    const text = await res.text();
    if (!res.ok) {
      return { ok: false, status: res.status, text };
    }
    return { ok: true, status: res.status, data: (text ? JSON.parse(text) : undefined) as T };
  } catch {
    return { ok: false, status: 0, text: "" };
  }
}

/** O que um separador recebe de uma leitura: os dados, o erro e as formas de os mudar. */
export type AdminResource<T> = {
  dados: T | null;
  erro: string | null;
  setErro: (erro: string | null) => void;
  /** Troca os dados pelos que o servidor devolveu numa gravação, sem pedir outra vez. */
  setDados: (dados: T) => void;
  recarregar: () => void;
};

/**
 * Leitura de um recurso do painel com guarda de cancelamento e recarregamento.
 *
 * Substitui o par "carregar() + primeiraLeitura()" que existia copiado em cada painel:
 * o primeiro para recarregar depois de uma accao, o segundo dentro do efeito para poder
 * ser cancelado. Aqui ha um so caminho — recarregar() incrementa um contador de que o
 * efeito depende, e o efeito e sempre cancelavel.
 */
export function useAdminResource<T>(token: string, path: string, mensagemDeErro: string): AdminResource<T> {
  const [dados, setDados] = useState<T | null>(null);
  const [erro, setErro] = useState<string | null>(null);
  const [versao, setVersao] = useState(0);

  const recarregar = useCallback(() => setVersao((v) => v + 1), []);

  useEffect(() => {
    let cancelado = false;
    adminFetch<T>(token, path).then((resultado) => {
      if (cancelado) return;
      if (resultado.ok) {
        setDados(resultado.data);
        setErro(null);
      } else if (resultado.status !== 401 && resultado.status !== 403) {
        setErro(mensagemDeErro);
      }
    });
    return () => {
      cancelado = true;
    };
  }, [token, path, versao, mensagemDeErro]);

  return { dados, erro, setErro, setDados, recarregar };
}

/**
 * Troca um item com o vizinho e grava as posicoes que mudaram.
 *
 * Ate 2026-09-14 os botoes somavam ou subtraiam 1 ao sortOrder, e isso nao movia nada com
 * valores repetidos ou vazios: tres projetos sem ordem ficavam empatados, e "descer" o
 * primeiro de 0 para 1 nao o passava para tras de um vizinho sem ordem. Aqui a lista
 * mostrada passa a ser a ordem gravada, 0, 1, 2...
 */
export async function reordenar<T>(
  token: string,
  itens: T[],
  indice: number,
  delta: -1 | 1,
  ordem: (item: T) => number | null,
  caminho: (item: T) => string,
): Promise<boolean> {
  const alvo = indice + delta;
  if (alvo < 0 || alvo >= itens.length) return true;

  const nova = [...itens];
  [nova[indice], nova[alvo]] = [nova[alvo], nova[indice]];

  for (const [posicao, item] of nova.entries()) {
    if (ordem(item) === posicao) continue;
    const resultado = await adminFetch(token, caminho(item), { method: "PATCH", body: { sortOrder: posicao } });
    if (!resultado.ok) return false;
  }
  return true;
}
