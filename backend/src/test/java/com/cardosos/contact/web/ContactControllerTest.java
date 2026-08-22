package com.cardosos.contact.web;

import com.cardosos.contact.domain.ContactMessageRepository;
import com.cardosos.contact.internal.RateLimiter;
import com.cardosos.shared.ratelimit.PersistentRateLimiter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ContactController.class)
@Import(RateLimiter.class)
class ContactControllerTest {

    @Autowired
    MockMvc mockMvc;

    @MockitoBean
    ContactMessageRepository messages;

    @MockitoBean
    JwtDecoder jwtDecoder;

    // O RateLimiter real delega na contagem em base de dados desde a Semana 7, e num
    // @WebMvcTest nao ha JdbcClient. O limite em si e testado no PersistentRateLimiterTest.
    @MockitoBean
    PersistentRateLimiter persistentRateLimiter;

    @BeforeEach
    void deixarPassar() {
        when(persistentRateLimiter.tryAcquire(anyString(), anyInt(), any())).thenReturn(true);
    }

    @Test
    void rejectsInvalidEmail() throws Exception {
        mockMvc.perform(post("/api/v1/contact")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"David","email":"nao-e-email","message":"Olá"}
                                """))
                .andExpect(status().isBadRequest());

        verify(messages, never()).save(any());
    }

    @Test
    void honeypotSubmissionIsAcceptedButNotPersisted() throws Exception {
        mockMvc.perform(post("/api/v1/contact")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"Bot","email":"bot@exemplo.pt","message":"spam","website":"http://spam.example"}
                                """))
                .andExpect(status().isAccepted());

        verify(messages, never()).save(any());
    }
}
