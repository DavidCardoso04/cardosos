package com.cardosos.auth.internal;

import com.cardosos.auth.domain.AdminUser;
import com.nimbusds.jose.jwk.source.ImmutableSecret;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.HexFormat;

@Component
public class JwtService {

    private static final String ALGORITHM = "HmacSHA256";
    private static final SecureRandom RANDOM = new SecureRandom();

    private final Duration accessTtl;
    private final Duration refreshTtl;
    private final JwtEncoder encoder;
    private final JwtDecoder decoder;

    public JwtService(@Value("${auth.jwt-secret}") String secret,
                      @Value("${auth.access-token-ttl}") Duration accessTtl,
                      @Value("${auth.refresh-token-ttl}") Duration refreshTtl) {
        byte[] raw = Base64.getDecoder().decode(secret);
        if (raw.length < 32) {
            throw new IllegalStateException("auth.jwt-secret tem de ter pelo menos 32 bytes (256 bits) em base64");
        }
        SecretKey key = new SecretKeySpec(raw, ALGORITHM);
        this.accessTtl = accessTtl;
        this.refreshTtl = refreshTtl;
        this.encoder = new NimbusJwtEncoder(new ImmutableSecret<>(key));
        this.decoder = NimbusJwtDecoder.withSecretKey(key).build();
    }

    public String issueAccessToken(AdminUser user) {
        Instant now = Instant.now();
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer("cardosos")
                .subject(user.getId().toString())
                .issuedAt(now)
                .expiresAt(now.plus(accessTtl))
                .claim("email", user.getEmail())
                .claim("role", user.getRole())
                .build();
        JwsHeader header = JwsHeader.with(() -> "HS256").build();
        return encoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();
    }

    /** Token opaco, aleatório — o refresh não precisa de transportar claims. */
    public String generateRefreshToken() {
        byte[] bytes = new byte[32];
        RANDOM.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    /**
     * SHA-256 sem salt de propósito: o token já é 32 bytes aleatórios, portanto não é
     * atacável por dicionário como uma password. Um salt aqui só impediria a procura
     * por hash, que é exatamente o que precisamos de fazer para o validar.
     */
    public String hashRefreshToken(String token) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            return HexFormat.of().formatHex(digest.digest(token.getBytes(StandardCharsets.UTF_8)));
        } catch (Exception e) {
            throw new IllegalStateException("SHA-256 indisponível", e);
        }
    }

    public Duration accessTtl() {
        return accessTtl;
    }

    public Duration refreshTtl() {
        return refreshTtl;
    }

    public JwtDecoder decoder() {
        return decoder;
    }
}
