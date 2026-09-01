package com.cardosos.portfolio.web;

import com.cardosos.auth.internal.SecurityConfig;
import com.cardosos.portfolio.domain.StackCategory;
import com.cardosos.portfolio.domain.TechStack;
import com.cardosos.portfolio.domain.TechStackRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Optional;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

// @Import obrigatorio: sem a cadeia de filtros real o @WebMvcTest deixa tudo passar.
@WebMvcTest(AdminStackController.class)
@Import(SecurityConfig.class)
class AdminStackControllerTest {

    @Autowired
    MockMvc mockMvc;

    @MockitoBean
    TechStackRepository stack;

    @MockitoBean
    JwtDecoder jwtDecoder;

    @Test
    void createsAnItem() throws Exception {
        when(stack.existsByNameIgnoreCase("Kafka")).thenReturn(false);
        when(stack.save(any(TechStack.class))).thenAnswer(i -> i.getArgument(0));

        mockMvc.perform(post("/api/v1/admin/stack")
                        .with(jwt().authorities(() -> "ROLE_ADMIN"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Kafka\",\"category\":\"TOOL\"}"))
                .andExpect(status().isCreated());
    }

    /** Categoria fora das cinco aparecia no site como cabecalho sem traducao. */
    @Test
    void rejectsUnknownCategory() throws Exception {
        mockMvc.perform(post("/api/v1/admin/stack")
                        .with(jwt().authorities(() -> "ROLE_ADMIN"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Kafka\",\"category\":\"MENSAGERIA\"}"))
                .andExpect(status().isBadRequest());
    }

    /** O nome e unico na base de dados: sem verificacao era 500 em vez de 409. */
    @Test
    void rejectsDuplicateName() throws Exception {
        when(stack.existsByNameIgnoreCase("Java")).thenReturn(true);

        mockMvc.perform(post("/api/v1/admin/stack")
                        .with(jwt().authorities(() -> "ROLE_ADMIN"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Java\",\"category\":\"LANGUAGE\"}"))
                .andExpect(status().isConflict());
    }

    @Test
    void deletesAnItem() throws Exception {
        UUID id = UUID.randomUUID();
        when(stack.findById(id)).thenReturn(Optional.of(new TechStack("Kafka", StackCategory.TOOL, 0, true)));

        mockMvc.perform(delete("/api/v1/admin/stack/" + id)
                        .with(jwt().authorities(() -> "ROLE_ADMIN")))
                .andExpect(status().isNoContent());
    }

    @Test
    void requiresAdminToDelete() throws Exception {
        mockMvc.perform(delete("/api/v1/admin/stack/" + UUID.randomUUID()))
                .andExpect(status().isUnauthorized());
    }
}
