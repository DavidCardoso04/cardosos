package com.cardosos.portfolio.web;

import com.cardosos.auth.internal.SecurityConfig;
import com.cardosos.portfolio.domain.Project;
import com.cardosos.portfolio.domain.ProjectEditorial;
import com.cardosos.portfolio.domain.ProjectRepository;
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
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

// @Import obrigatório: sem a cadeia de filtros real, o @WebMvcTest deixa tudo passar e
// os testes de autorização devolvem 200 sem testarem nada.
@WebMvcTest(AdminPortfolioController.class)
@Import(SecurityConfig.class)
class AdminPortfolioControllerTest {

    @Autowired
    MockMvc mockMvc;

    @MockitoBean
    ProjectRepository projects;

    @MockitoBean
    JwtDecoder jwtDecoder;

    @Test
    void rejectsRequestWithoutToken() throws Exception {
        mockMvc.perform(get("/api/v1/admin/projects"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void rejectsTokenWithoutAdminRole() throws Exception {
        mockMvc.perform(get("/api/v1/admin/projects")
                        .with(jwt().authorities(() -> "ROLE_VISITANTE")))
                .andExpect(status().isForbidden());
    }

    @Test
    void allowsRequestWithAdminRole() throws Exception {
        mockMvc.perform(get("/api/v1/admin/projects")
                        .with(jwt().authorities(() -> "ROLE_ADMIN")))
                .andExpect(status().isOk());
    }

    /**
     * A regressao que motivou este trabalho: o endpoint procurava com
     * findBySlugAndHiddenFalse, portanto esconder um projeto era uma viagem so de ida.
     */
    @Test
    void editsAHiddenProject() throws Exception {
        Project escondido = new Project(10L, "escondido");
        escondido.applyEditorial(new ProjectEditorial(null, true, null, null, null, null, null, null));
        when(projects.findBySlug("escondido")).thenReturn(Optional.of(escondido));

        mockMvc.perform(patch("/api/v1/admin/projects/escondido")
                        .with(jwt().authorities(() -> "ROLE_ADMIN"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"hidden\":false}"))
                .andExpect(status().isOk());

        assertThat(escondido.isHidden()).isFalse();
    }

    @Test
    void rejectsUnknownStatus() throws Exception {
        mockMvc.perform(patch("/api/v1/admin/projects/cardosos")
                        .with(jwt().authorities(() -> "ROLE_ADMIN"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"QUASE_PRONTO\"}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void patchAlsoRequiresAdmin() throws Exception {
        mockMvc.perform(patch("/api/v1/admin/projects/cardosos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"featured\":true}"))
                .andExpect(status().isUnauthorized());
    }
}
