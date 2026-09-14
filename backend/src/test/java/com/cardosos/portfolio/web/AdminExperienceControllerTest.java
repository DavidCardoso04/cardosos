package com.cardosos.portfolio.web;

import com.cardosos.auth.internal.SecurityConfig;
import com.cardosos.portfolio.domain.Experience;
import com.cardosos.portfolio.domain.ExperienceKind;
import com.cardosos.portfolio.domain.ExperienceRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

// @Import obrigatorio: sem a cadeia de filtros real o @WebMvcTest deixa tudo passar.
@WebMvcTest(AdminExperienceController.class)
@Import(SecurityConfig.class)
class AdminExperienceControllerTest {

    @Autowired
    MockMvc mockMvc;

    @MockitoBean
    ExperienceRepository experiencias;

    @MockitoBean
    JwtDecoder jwtDecoder;

    @Test
    void createsAnEntry() throws Exception {
        when(experiencias.save(any(Experience.class))).thenAnswer(i -> i.getArgument(0));

        mockMvc.perform(post("/api/v1/admin/experience")
                        .with(jwt().authorities(() -> "ROLE_ADMIN"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"kind":"CERTIFICATION","organization":"Oracle","role":"Java SE 17",
                                 "startDate":"2026-03-01","credentialId":"OCP-123"}"""))
                .andExpect(status().isCreated());
    }

    @Test
    void rejectsCredentialFieldsOnAJob() throws Exception {
        mockMvc.perform(post("/api/v1/admin/experience")
                        .with(jwt().authorities(() -> "ROLE_ADMIN"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"kind":"WORK","organization":"Haitong","role":"Suporte",
                                 "startDate":"2025-10-01","credentialId":"OCP-123"}"""))
                .andExpect(status().isBadRequest());
    }

    @Test
    void rejectsEndBeforeStart() throws Exception {
        mockMvc.perform(post("/api/v1/admin/experience")
                        .with(jwt().authorities(() -> "ROLE_ADMIN"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"kind":"WORK","organization":"Haitong","role":"Suporte",
                                 "startDate":"2025-10-01","endDate":"2024-01-01"}"""))
                .andExpect(status().isBadRequest());
    }

    @Test
    void rejectsCreateWithoutRequiredFields() throws Exception {
        mockMvc.perform(post("/api/v1/admin/experience")
                        .with(jwt().authorities(() -> "ROLE_ADMIN"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"kind\":\"WORK\"}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void editsAnEntry() throws Exception {
        Experience entrada = new Experience(ExperienceKind.WORK, "Haitong", "Suporte",
                LocalDate.of(2025, 10, 1));
        UUID id = entrada.getId();
        when(experiencias.findById(id)).thenReturn(Optional.of(entrada));

        mockMvc.perform(patch("/api/v1/admin/experience/" + id)
                        .with(jwt().authorities(() -> "ROLE_ADMIN"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"role\":\"IT Development & Application Support\"}"))
                .andExpect(status().isOk());

        assertThat(entrada.getRole()).isEqualTo("IT Development & Application Support");
        assertThat(entrada.getOrganization()).isEqualTo("Haitong");
    }

    /**
     * Um PATCH com endDate a null deixa a data como esta, e era isso que o painel mandava ao
     * apagar o campo: a data de fim nunca saia. Limpar pede um campo proprio.
     */
    @Test
    void clearsTheEndDate() throws Exception {
        Experience entrada = new Experience(ExperienceKind.WORK, "Infinite Digital", "Estagio",
                LocalDate.of(2024, 11, 1));
        when(experiencias.findById(entrada.getId())).thenReturn(Optional.of(entrada));

        mockMvc.perform(patch("/api/v1/admin/experience/" + entrada.getId())
                        .with(jwt().authorities(() -> "ROLE_ADMIN"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"endDate\":\"2025-04-01\"}"))
                .andExpect(status().isOk());
        assertThat(entrada.getEndDate()).isEqualTo(LocalDate.of(2025, 4, 1));

        mockMvc.perform(patch("/api/v1/admin/experience/" + entrada.getId())
                        .with(jwt().authorities(() -> "ROLE_ADMIN"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"endDate\":null,\"role\":\"Suporte\"}"))
                .andExpect(status().isOk());
        assertThat(entrada.getEndDate()).isEqualTo(LocalDate.of(2025, 4, 1));

        mockMvc.perform(patch("/api/v1/admin/experience/" + entrada.getId())
                        .with(jwt().authorities(() -> "ROLE_ADMIN"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"endDate\":null,\"clearEndDate\":true}"))
                .andExpect(status().isOk());
        assertThat(entrada.getEndDate()).isNull();
        assertThat(entrada.isCurrent()).isTrue();
    }

    @Test
    void clearsTheExpiryOfACertification() throws Exception {
        Experience entrada = new Experience(ExperienceKind.CERTIFICATION, "Oracle", "Java SE 17",
                LocalDate.of(2026, 3, 1));
        when(experiencias.findById(entrada.getId())).thenReturn(Optional.of(entrada));

        mockMvc.perform(patch("/api/v1/admin/experience/" + entrada.getId())
                        .with(jwt().authorities(() -> "ROLE_ADMIN"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"expiresAt\":\"2029-03-01\"}"))
                .andExpect(status().isOk());
        assertThat(entrada.getExpiresAt()).isEqualTo(LocalDate.of(2029, 3, 1));

        mockMvc.perform(patch("/api/v1/admin/experience/" + entrada.getId())
                        .with(jwt().authorities(() -> "ROLE_ADMIN"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"expiresAt\":null,\"clearExpiresAt\":true}"))
                .andExpect(status().isOk());
        assertThat(entrada.getExpiresAt()).isNull();
    }

    @Test
    void deletesAnEntry() throws Exception {
        Experience entrada = new Experience(ExperienceKind.EDUCATION, "EPAD", "Tecnico",
                LocalDate.of(2019, 9, 1));
        when(experiencias.findById(entrada.getId())).thenReturn(Optional.of(entrada));

        mockMvc.perform(delete("/api/v1/admin/experience/" + entrada.getId())
                        .with(jwt().authorities(() -> "ROLE_ADMIN")))
                .andExpect(status().isNoContent());
    }

    @Test
    void requiresAdmin() throws Exception {
        mockMvc.perform(post("/api/v1/admin/experience")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"kind\":\"WORK\"}"))
                .andExpect(status().isUnauthorized());
    }
}
