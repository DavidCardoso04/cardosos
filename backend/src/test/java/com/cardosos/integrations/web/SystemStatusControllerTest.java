package com.cardosos.integrations.web;

import com.cardosos.integrations.domain.IntegrationSyncLog;
import com.cardosos.integrations.domain.IntegrationSyncLogRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;
import java.util.Optional;

import static org.hamcrest.Matchers.hasSize;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(SystemStatusController.class)
class SystemStatusControllerTest {

    @Autowired
    MockMvc mockMvc;

    @MockitoBean
    IntegrationSyncLogRepository syncLogRepository;

    @Test
    void returnsFaultForSourcesNeverSynced() throws Exception {
        when(syncLogRepository.findFirstBySourceAndStatusOrderByStartedAtDesc(any(), eq("SUCCESS")))
                .thenReturn(Optional.empty());

        mockMvc.perform(get("/api/v1/system/status"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.sources", hasSize(2)))
                .andExpect(jsonPath("$.sources[0].source").value("GITHUB"))
                .andExpect(jsonPath("$.sources[0].state").value("fault"));
    }

    @Test
    void returnsLiveForSourceSyncedWithinExpectedInterval() throws Exception {
        IntegrationSyncLog log = new IntegrationSyncLog("GITHUB", "SCHEDULED");
        log.markSuccess(12, 500);

        when(syncLogRepository.findFirstBySourceAndStatusOrderByStartedAtDesc(any(), eq("SUCCESS")))
                .thenReturn(Optional.empty());
        when(syncLogRepository.findFirstBySourceAndStatusOrderByStartedAtDesc(eq("GITHUB"), eq("SUCCESS")))
                .thenReturn(Optional.of(log));

        mockMvc.perform(get("/api/v1/system/status"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.sources[0].source").value("GITHUB"))
                .andExpect(jsonPath("$.sources[0].state").value("live"))
                .andExpect(jsonPath("$.sources[0].syncedAt").exists());
    }
}
