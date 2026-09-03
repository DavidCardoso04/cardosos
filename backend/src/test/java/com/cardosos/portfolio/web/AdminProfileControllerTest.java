package com.cardosos.portfolio.web;

import com.cardosos.auth.internal.SecurityConfig;
import com.cardosos.portfolio.domain.Profile;
import com.cardosos.portfolio.domain.ProfileFixture;
import com.cardosos.portfolio.domain.ProfileRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

// @Import obrigatorio: sem a cadeia de filtros real, o @WebMvcTest deixa tudo passar e os
// testes de autorizacao devolvem 200 sem testarem nada.
@WebMvcTest(AdminProfileController.class)
@Import(SecurityConfig.class)
class AdminProfileControllerTest {

    @Autowired
    MockMvc mockMvc;

    @MockitoBean
    ProfileRepository perfis;

    @MockitoBean
    JwtDecoder jwtDecoder;

    @Test
    void rejectsPatchWithoutToken() throws Exception {
        mockMvc.perform(patch("/api/v1/admin/profile")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"basePt\":\"Porto\"}"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void rejectsPatchWithoutAdminRole() throws Exception {
        mockMvc.perform(patch("/api/v1/admin/profile")
                        .with(jwt().authorities(() -> "ROLE_VISITANTE"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"basePt\":\"Porto\"}"))
                .andExpect(status().isForbidden());
    }

    /** Campo enviado muda; os outros dezanove ficam como estavam. */
    @Test
    void savesOnlyTheFieldSent() throws Exception {
        Profile perfil = ProfileFixture.perfilDeTeste();
        when(perfis.carregar()).thenReturn(Optional.of(perfil));

        mockMvc.perform(patch("/api/v1/admin/profile")
                        .with(jwt().authorities(() -> "ROLE_ADMIN"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"availabilityPt\":\"Indisponivel ate janeiro\"}"))
                .andExpect(status().isOk());

        assertThat(perfil.getAvailabilityPt()).isEqualTo("Indisponivel ate janeiro");
        assertThat(perfil.getBasePt()).isEqualTo("Lisboa, Portugal");
        assertThat(perfil.getMotivationsPt()).isEqualTo(
                "Gosto de sistemas que se aguentam.\nPrefiro código que se lê.");
    }

    /** Cadeia em branco nos opcionais limpa; nos obrigatorios nao. */
    @Test
    void blankOptionalFieldClearsStoredText() throws Exception {
        Profile perfil = ProfileFixture.perfilDeTeste();
        when(perfis.carregar()).thenReturn(Optional.of(perfil));

        mockMvc.perform(patch("/api/v1/admin/profile")
                        .with(jwt().authorities(() -> "ROLE_ADMIN"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"beyondCodePt\":\"\",\"motivationsPt\":\"\"}"))
                .andExpect(status().isOk());

        assertThat(perfil.getBeyondCodePt()).isNull();
        assertThat(perfil.getMotivationsPt()).isNull();
        assertThat(perfil.getBasePt()).isEqualTo("Lisboa, Portugal");
    }
}
