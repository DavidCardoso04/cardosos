package com.cardosos.portfolio.web;

import com.cardosos.portfolio.domain.ProfileFixture;
import com.cardosos.portfolio.domain.ProfileRepository;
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

@WebMvcTest(ProfileController.class)
class ProfileControllerTest {

    @Autowired
    MockMvc mockMvc;

    @MockitoBean
    ProfileRepository perfis;

    @Test
    void returnsPortugueseByDefault() throws Exception {
        when(perfis.carregar()).thenReturn(Optional.of(ProfileFixture.perfilDeTeste()));

        mockMvc.perform(get("/api/v1/profile"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.base").value("Lisboa, Portugal"))
                .andExpect(jsonPath("$.data.role").value("Suporte Aplicacional"))
                .andExpect(jsonPath("$.data.motivations[0]").value("Gosto de sistemas que se aguentam."))
                .andExpect(jsonPath("$.data.motivations[1]").value("Prefiro código que se lê."))
                .andExpect(jsonPath("$.data.beyondCode").value("música e corrida"));
    }

    @Test
    void returnsEnglishWhenAsked() throws Exception {
        when(perfis.carregar()).thenReturn(Optional.of(ProfileFixture.perfilDeTeste()));

        mockMvc.perform(get("/api/v1/profile?locale=en"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.base").value("Lisbon, Portugal"))
                .andExpect(jsonPath("$.data.availability").value("Open to offers"))
                .andExpect(jsonPath("$.data.motivations[0]").value("Gosto de sistemas que se aguentam."))
                .andExpect(jsonPath("$.data.beyondCode").value("música e corrida"));
    }

    /** Sem linha na tabela, o site tem de saber que nao conseguiu ler — nao inventar. */
    @Test
    void answers404WhenThereIsNoProfile() throws Exception {
        when(perfis.carregar()).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/v1/profile"))
                .andExpect(status().isNotFound());
    }
}
