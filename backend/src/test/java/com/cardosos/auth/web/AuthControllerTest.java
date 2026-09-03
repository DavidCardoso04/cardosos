package com.cardosos.auth.web;

import com.cardosos.auth.domain.AdminUser;
import com.cardosos.auth.domain.AdminUserRepository;
import com.cardosos.auth.domain.RefreshToken;
import com.cardosos.auth.domain.RefreshTokenRepository;
import com.cardosos.auth.internal.JwtService;
import com.cardosos.auth.internal.SecurityConfig;
import com.cardosos.shared.ratelimit.PersistentRateLimiter;
import com.cardosos.shared.web.ClientIp;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * O login e o refresh nao tinham teste nenhum. Sao o unico ponto do sistema onde uma
 * password e verificada, e passam a estar cobertos.
 */
@WebMvcTest(AuthController.class)
// O JwtService e um @Component e um @WebMvcTest nao o apanha sozinho. Vai o real,
// nao um mock: assim os tokens devolvidos sao assinados a serio.
@Import({SecurityConfig.class, ClientIp.class, JwtService.class})
class AuthControllerTest {

    private static final String EMAIL = "admin@exemplo.pt";
    private static final String PASSWORD = "uma-password-que-serve";

    @Autowired
    MockMvc mockMvc;

    @MockitoBean AdminUserRepository users;
    @MockitoBean RefreshTokenRepository refreshTokens;
    @MockitoBean PersistentRateLimiter rateLimiter;
    @MockitoBean JwtDecoder jwtDecoder;

    @BeforeEach
    void prepararAdmin() {
        AdminUser admin = new AdminUser(EMAIL, new BCryptPasswordEncoder().encode(PASSWORD));
        when(users.findByEmail(EMAIL)).thenReturn(Optional.of(admin));
        when(users.findById(any())).thenReturn(Optional.of(admin));
        when(rateLimiter.tryAcquireCommitted(anyString(), anyInt(), any())).thenReturn(true);
        when(refreshTokens.save(any())).thenAnswer(i -> i.getArgument(0));
    }

    private String credenciais(String email, String password) {
        return "{\"email\":\"" + email + "\",\"password\":\"" + password + "\"}";
    }

    @Test
    void devolveTokensComCredenciaisCertas() throws Exception {
        mockMvc.perform(post("/api/v1/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content(credenciais(EMAIL, PASSWORD)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accessToken").isNotEmpty())
                .andExpect(jsonPath("$.refreshToken").isNotEmpty());
    }

    @Test
    void recusaPasswordErrada() throws Exception {
        mockMvc.perform(post("/api/v1/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content(credenciais(EMAIL, "errada")))
                .andExpect(status().isUnauthorized());

        verify(refreshTokens, never()).save(any());
    }

    /** Email inexistente e password errada tem de dar a mesma resposta. */
    @Test
    void recusaEmailInexistenteDaMesmaManeira() throws Exception {
        when(users.findByEmail("ninguem@exemplo.pt")).thenReturn(Optional.empty());

        mockMvc.perform(post("/api/v1/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content(credenciais("ninguem@exemplo.pt", PASSWORD)))
                .andExpect(status().isUnauthorized());
    }

    /**
     * O que faltava por completo ate 2026-09-01: sem isto o /login aceitava tentativas
     * sem fim, e e um endpoint permitAll na internet.
     */
    @Test
    void bloqueiaDepoisDeDemasiadasTentativas() throws Exception {
        when(rateLimiter.tryAcquireCommitted(anyString(), anyInt(), any())).thenReturn(false);

        mockMvc.perform(post("/api/v1/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content(credenciais(EMAIL, PASSWORD)))
                .andExpect(status().isTooManyRequests());

        // Nem chega a verificar a password: o limite corta antes.
        verify(users, never()).findByEmail(anyString());
    }

    @Test
    void recusaRefreshTokenDesconhecido() throws Exception {
        when(refreshTokens.findByTokenHash(anyString())).thenReturn(Optional.empty());

        mockMvc.perform(post("/api/v1/auth/refresh").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"refreshToken\":\"nao-existe\"}"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void rodaORefreshTokenQuandoValido() throws Exception {
        RefreshToken ativo = new RefreshToken(UUID.randomUUID(), "hash", Instant.now().plusSeconds(3600));
        when(refreshTokens.findByTokenHash(anyString())).thenReturn(Optional.of(ativo));
        when(refreshTokens.revokeIfActive(any(), any())).thenReturn(1);

        mockMvc.perform(post("/api/v1/auth/refresh").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"refreshToken\":\"valido\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accessToken").isNotEmpty())
                .andExpect(jsonPath("$.refreshToken").isNotEmpty());

        verify(refreshTokens).save(any());
    }

    /**
     * Dois pedidos simultaneos com o mesmo token: o primeiro revoga (1 linha), o segundo
     * encontra a linha ja revogada (0 linhas) e nao pode receber par novo.
     */
    @Test
    void soUmDeDoisRefreshSimultaneosRecebeTokens() throws Exception {
        RefreshToken ativo = new RefreshToken(UUID.randomUUID(), "hash", Instant.now().plusSeconds(3600));
        when(refreshTokens.findByTokenHash(anyString())).thenReturn(Optional.of(ativo));
        when(refreshTokens.revokeIfActive(any(), any())).thenReturn(0);

        mockMvc.perform(post("/api/v1/auth/refresh").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"refreshToken\":\"em-disputa\"}"))
                .andExpect(status().isUnauthorized());

        verify(refreshTokens, never()).save(any());
    }

    /** Um token ja revogado a voltar e sinal de roubo: fecha a familia inteira. */
    @Test
    void recusaRefreshTokenJaRevogadoERevogaOsRestantes() throws Exception {
        UUID userId = UUID.randomUUID();
        RefreshToken revogado = new RefreshToken(userId, "hash", Instant.now().plusSeconds(3600));
        revogado.revoke();
        when(refreshTokens.findByTokenHash(anyString())).thenReturn(Optional.of(revogado));

        mockMvc.perform(post("/api/v1/auth/refresh").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"refreshToken\":\"ja-usado\"}"))
                .andExpect(status().isUnauthorized());

        verify(refreshTokens).revokeAllOf(eq(userId), any());
        verify(refreshTokens, never()).save(any());
    }

    @Test
    void recusaRefreshTokenExpirado() throws Exception {
        RefreshToken expirado = new RefreshToken(UUID.randomUUID(), "hash", Instant.now().minusSeconds(1));
        when(refreshTokens.findByTokenHash(anyString())).thenReturn(Optional.of(expirado));

        mockMvc.perform(post("/api/v1/auth/refresh").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"refreshToken\":\"velho\"}"))
                .andExpect(status().isUnauthorized());

        verify(refreshTokens, never()).revokeAllOf(any(), any());
    }

    @Test
    void exigeRefreshTokenNoCorpo() throws Exception {
        mockMvc.perform(post("/api/v1/auth/refresh").contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest());
    }
}
