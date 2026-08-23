package com.cardosos.integrations.oauth;

/**
 * Servicos com autorizacao manual, feita uma unica vez (§7.4).
 *
 * O Strava esteve aqui e saiu a 2026-08-23: a API deles passou a exigir subscricao paga
 * para o acesso que este site precisaria. Fica um enum de um so valor de proposito — a
 * forma serve para o proximo servico que entre, sem reescrever o fluxo.
 */
public enum OAuthProvider {
    SPOTIFY;

    public static OAuthProvider from(String valor) {
        return valueOf(valor.toUpperCase());
    }
}
