package com.cardosos.portfolio.web;

import com.cardosos.portfolio.domain.Project;
import com.cardosos.portfolio.domain.ProjectEditorial;
import com.cardosos.portfolio.domain.ProjectRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ProjectController.class)
class ProjectControllerTest {

    @Autowired
    MockMvc mockMvc;

    @MockitoBean
    ProjectRepository projectRepository;

    @Test
    void listsVisibleProjectsWrappedInEnvelope() throws Exception {
        Project project = new Project(1L, "cardosos");
        project.applySyncSnapshot("CardosOS", "desc", null, "https://github.com/x/cardosos", "Java",
                12, 3, Instant.parse("2026-08-01T21:14:03Z"), Instant.now(), Map.of("Java", 6000L), null, null);

        when(projectRepository.findByHiddenFalseOrderBySortOrderAscPushedAtDesc()).thenReturn(List.of(project));

        mockMvc.perform(get("/api/v1/projects"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].slug").value("cardosos"))
                .andExpect(jsonPath("$.data[0].languages[0].name").value("Java"))
                .andExpect(jsonPath("$.meta.source").value("GITHUB"));
    }

    @Test
    void returns404ForUnknownSlug() throws Exception {
        when(projectRepository.findBySlugAndHiddenFalse(eq("nao-existe"))).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/v1/projects/nao-existe"))
                .andExpect(status().isNotFound());
    }

    @Test
    void englishLocaleReturnsEnglishDescription() throws Exception {
        Project projeto = new Project(20L, "bilingue");
        projeto.applyEditorial(new ProjectEditorial(null, null, null, null,
                "descrição em português", "description in english", null, null));
        when(projectRepository.findByHiddenFalseOrderBySortOrderAscPushedAtDesc())
                .thenReturn(List.of(projeto));

        mockMvc.perform(get("/api/v1/projects?locale=en"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].description").value("description in english"));
    }

    @Test
    void fallsBackToPortugueseWhenEnglishIsMissing() throws Exception {
        Project projeto = new Project(21L, "so-pt");
        projeto.applyEditorial(new ProjectEditorial(null, null, null, null,
                "só em português", null, null, null));
        when(projectRepository.findByHiddenFalseOrderBySortOrderAscPushedAtDesc())
                .thenReturn(List.of(projeto));

        mockMvc.perform(get("/api/v1/projects?locale=en"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].description").value("só em português"));
    }
}
