package com.cardosos.integrations.oauth;

/**
 * Os dois servicos com autorizacao manual. As diferencas entre eles cabem aqui:
 *
 *  - o Spotify manda as credenciais no cabecalho Basic; o Strava manda-as no corpo;
 *  - o Strava devolve um refresh token NOVO a cada renovacao e invalida o anterior.
 */
public enum OAuthProvider {
    SPOTIFY, STRAVA;

    public static OAuthProvider from(String valor) {
        return valueOf(valor.toUpperCase());
    }
}
