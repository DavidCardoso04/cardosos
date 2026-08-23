package com.cardosos.integrations.web;

import com.cardosos.auth.internal.SecurityConfig;
import com.cardosos.integrations.oauth.OAuthProvider;
import com.cardosos.integrations.oauth.OAuthTokenClient;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Um endpoint que troca códigos OAuth por tokens tem de estar fechado. É o mesmo cuidado
 * do AdminPortfolioControllerTest, e pela mesma razão: sem @Import(SecurityConfig.class)
 * o @WebMvcTest deixa tudo passar e o teste ficava verde sem testar nada.
 */
@WebMvcTest(OAuthAdminController.class)
@Import(SecurityConfig.class)
@TestPropertySource(properties = {
        "spotify.authorize-url=https://accounts.spotify.com/authorize",
        "strava.authorize-url=https://www.strava.com/oauth/authorize",
})
class OAuthAdminControllerTest {

    @Autowired
    MockMvc mockMvc;

    @MockitoBean
    OAuthTokenClient tokenClient;

    @MockitoBean
    JwtDecoder jwtDecoder;

    @Test
    void rejectsAuthorizeUrlWithoutToken() throws Exception {
        mockMvc.perform(get("/api/v1/admin/oauth/spotify/authorize-url"))
                .andExpect(status().isUnauthorized());

        verifyNoInteractions(tokenClient);
    }

    @Test
    void rejectsExchangeWithoutToken() throws Exception {
        mockMvc.perform(post("/api/v1/admin/oauth/spotify/exchange")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"code\":\"roubado\"}"))
                .andExpect(status().isUnauthorized());

        // O 401 sozinho não prova que nada foi processado.
        verifyNoInteractions(tokenClient);
    }

    @Test
    void rejectsTokenWithoutAdminRole() throws Exception {
        mockMvc.perform(get("/api/v1/admin/oauth/spotify/authorize-url")
                        .with(jwt().authorities(() -> "ROLE_VISITANTE")))
                .andExpect(status().isForbidden());
    }

    @Test
    void adminGetsTheAuthorizeUrl() throws Exception {
        when(tokenClient.authorizeUrl(org.mockito.ArgumentMatchers.eq(OAuthProvider.SPOTIFY),
                anyString(), anyString(), anyString()))
                .thenReturn("https://accounts.spotify.com/authorize?client_id=x");

        mockMvc.perform(get("/api/v1/admin/oauth/spotify/authorize-url")
                        .with(jwt().authorities(() -> "ROLE_ADMIN")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.url").value("https://accounts.spotify.com/authorize?client_id=x"));
    }

    @Test
    void adminExchangesTheCode() throws Exception {
        mockMvc.perform(post("/api/v1/admin/oauth/strava/exchange")
                        .with(jwt().authorities(() -> "ROLE_ADMIN"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"code\":\"codigo-do-redirect\"}"))
                .andExpect(status().isNoContent());

        verify(tokenClient).exchangeCode(OAuthProvider.STRAVA, "codigo-do-redirect");
    }

    @Test
    void unknownProviderIs404() throws Exception {
        mockMvc.perform(get("/api/v1/admin/oauth/deezer/authorize-url")
                        .with(jwt().authorities(() -> "ROLE_ADMIN")))
                .andExpect(status().isNotFound());
    }
}
