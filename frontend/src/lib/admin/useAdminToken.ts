"use client";

import { useSyncExternalStore } from "react";

const CHAVE = "cardosos-admin-token";
const EVENTO = "cardosos-admin-token-mudou";

/**
 * O token de administração vive no sessionStorage — sai quando o separador fecha, e nunca
 * chega ao servidor.
 *
 * Lê-se com useSyncExternalStore e não com um efeito que escreve no estado: o
 * sessionStorage não existe durante a renderização no servidor, e a alternativa ingénua
 * (ler no efeito e chamar setState) faz o React renderizar duas vezes por nada — é a
 * regra `react-hooks/set-state-in-effect` que o linter apanha. O `getServerSnapshot`
 * devolve null, que é a verdade no servidor: lá ninguém tem sessão iniciada.
 */

function subscrever(aoMudar: () => void) {
  // `storage` cobre outra aba a terminar sessão; o evento próprio cobre esta.
  window.addEventListener("storage", aoMudar);
  window.addEventListener(EVENTO, aoMudar);
  return () => {
    window.removeEventListener("storage", aoMudar);
    window.removeEventListener(EVENTO, aoMudar);
  };
}

function lerDoBrowser() {
  return sessionStorage.getItem(CHAVE);
}

function lerDoServidor(): string | null {
  return null;
}

export function useAdminToken(): string | null {
  return useSyncExternalStore(subscrever, lerDoBrowser, lerDoServidor);
}

export function guardarToken(token: string) {
  sessionStorage.setItem(CHAVE, token);
  window.dispatchEvent(new Event(EVENTO));
}

export function esquecerToken() {
  sessionStorage.removeItem(CHAVE);
  window.dispatchEvent(new Event(EVENTO));
}
