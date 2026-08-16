package com.cardosos.auth.internal;

import com.cardosos.auth.domain.AdminUser;
import org.junit.jupiter.api.Test;
import org.springframework.security.oauth2.jwt.JwtDecoder;

import java.time.Duration;

import static org.assertj.core.api.Assertions.assertThat;

class JwtServiceTest {

    // chave de teste, 32 bytes em base64 — nunca usada fora dos testes
    private static final String SECRET = "dGVzdGUtc2VjcmV0by1kZS0zMi1ieXRlcy0xMjM0NTY=";

    private final JwtService jwtService = new JwtService(SECRET, Duration.ofMinutes(15), Duration.ofDays(30));

    @Test
    void accessTokenCarriesSubjectAndRole() {
        AdminUser user = new AdminUser("david@exemplo.pt", "irrelevante");

        String token = jwtService.issueAccessToken(user);
        JwtDecoder decoder = jwtService.decoder();

        var jwt = decoder.decode(token);
        assertThat(jwt.getSubject()).isEqualTo(user.getId().toString());
        assertThat(jwt.getClaimAsString("email")).isEqualTo("david@exemplo.pt");
        assertThat(jwt.getClaimAsString("role")).isEqualTo("ADMIN");
        assertThat(jwt.getExpiresAt()).isAfter(jwt.getIssuedAt());
    }

    @Test
    void refreshTokensAreRandomAndHashedDeterministically() {
        String a = jwtService.generateRefreshToken();
        String b = jwtService.generateRefreshToken();

        assertThat(a).isNotEqualTo(b);
        assertThat(jwtService.hashRefreshToken(a)).isEqualTo(jwtService.hashRefreshToken(a));
        assertThat(jwtService.hashRefreshToken(a)).isNotEqualTo(jwtService.hashRefreshToken(b));
        assertThat(jwtService.hashRefreshToken(a)).isNotEqualTo(a);
    }
}
