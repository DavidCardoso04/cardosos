package com.cardosos.integrations.web;

import com.cardosos.auth.internal.SecurityConfig;
import com.cardosos.integrations.sync.BackgroundSyncRunner;
import com.cardosos.integrations.sync.SyncSource;
import com.cardosos.integrations.sync.TriggerType;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

// @Import(SecurityConfig.class) obrigatório: sem a cadeia real, o @WebMvcTest deixa tudo
// passar e um teste de autorização fica verde sem testar nada.
@WebMvcTest(SyncAdminController.class)
@Import(SecurityConfig.class)
class SyncAdminControllerTest {

    @Autowired
    MockMvc mockMvc;

    @MockitoBean
    BackgroundSyncRunner runner;

    @MockitoBean
    JwtDecoder jwtDecoder;

    @Test
    void rejectsWithoutToken() throws Exception {
        mockMvc.perform(post("/api/v1/admin/sync/github")).andExpect(status().isUnauthorized());

        // Sincronizar de fora seria um botão para gastar o limite da API do GitHub.
        verifyNoInteractions(runner);
    }

    @Test
    void adminTriggersTheSync() throws Exception {
        when(runner.trigger(SyncSource.WAKATIME, TriggerType.MANUAL)).thenReturn(true);

        mockMvc.perform(post("/api/v1/admin/sync/wakatime").with(jwt().authorities(() -> "ROLE_ADMIN")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.started").value(true));

        // MANUAL e nao WEBHOOK: o botao do painel ficava registado no sync_log como se
        // fosse um push do GitHub.
        verify(runner).trigger(SyncSource.WAKATIME, TriggerType.MANUAL);
    }

    @Test
    void saysSoWhenOneIsAlreadyRunning() throws Exception {
        when(runner.trigger(SyncSource.GITHUB, TriggerType.MANUAL)).thenReturn(false);

        mockMvc.perform(post("/api/v1/admin/sync/github").with(jwt().authorities(() -> "ROLE_ADMIN")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.started").value(false));
    }

    @Test
    void unknownSourceIs404() throws Exception {
        mockMvc.perform(post("/api/v1/admin/sync/myspace").with(jwt().authorities(() -> "ROLE_ADMIN")))
                .andExpect(status().isNotFound());
    }
}
