package com.cardosos.integrations.web;

import com.cardosos.integrations.domain.IntegrationSnapshot;
import com.cardosos.integrations.domain.IntegrationSnapshotRepository;
import tools.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Optional;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(StatsController.class)
class StatsControllerTest {

    @Autowired
    MockMvc mockMvc;

    @Autowired
    ObjectMapper objectMapper;

    @MockitoBean
    IntegrationSnapshotRepository snapshotRepository;

    @Test
    void returnsContributionCalendarFromCurrentSnapshot() throws Exception {
        String rawJson = """
                {"totalContributions": 42, "weeks": []}
                """;
        when(snapshotRepository.findFirstBySourceAndKindAndCurrentTrue("GITHUB", "CONTRIBUTIONS"))
                .thenReturn(Optional.of(new IntegrationSnapshot("GITHUB", "CONTRIBUTIONS", rawJson)));

        mockMvc.perform(get("/api/v1/stats/github"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.totalContributions").value(42))
                .andExpect(jsonPath("$.meta.source").value("GITHUB"));
    }

    @Test
    void returns404WhenNeverSynced() throws Exception {
        when(snapshotRepository.findFirstBySourceAndKindAndCurrentTrue("GITHUB", "CONTRIBUTIONS"))
                .thenReturn(Optional.empty());

        mockMvc.perform(get("/api/v1/stats/github"))
                .andExpect(status().isNotFound());
    }
}
