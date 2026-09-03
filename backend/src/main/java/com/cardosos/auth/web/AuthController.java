package com.cardosos.auth.web;

import com.cardosos.auth.domain.AdminUser;
import com.cardosos.auth.domain.AdminUserRepository;
import com.cardosos.auth.domain.RefreshToken;
import com.cardosos.auth.domain.RefreshTokenRepository;
import com.cardosos.auth.internal.JwtService;
import com.cardosos.auth.web.dto.LoginRequest;
import com.cardosos.auth.web.dto.RefreshRequest;
import com.cardosos.auth.web.dto.TokenResponse;
import com.cardosos.shared.ratelimit.PersistentRateLimiter;
import com.cardosos.shared.web.ClientIp;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.time.Duration;
import java.time.Instant;

@RestController
@RequestMapping("/api/v1/auth")
class AuthController {

    /** Hash BCrypt válido mas de uma password impossível — ver a nota em login(). */
    private static final String DUMMY_HASH = "$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy";

    /**
     * 10 tentativas por hora e por IP. Havia exatamente zero: o /login e permitAll e
     * ficava a aceitar tentativas ate acertar. Dez chegam para quem se enganou a
     * escrever, e nao chegam para percorrer um dicionario.
     */
    private static final int MAX_TENTATIVAS = 10;
    private static final Duration JANELA = Duration.ofHours(1);

    private final AdminUserRepository users;
    private final RefreshTokenRepository refreshTokens;
    private final JwtService jwt;
    private final PasswordEncoder passwordEncoder;
    private final PersistentRateLimiter rateLimiter;
    private final ClientIp clientIp;

    AuthController(AdminUserRepository users, RefreshTokenRepository refreshTokens,
                   JwtService jwt, PasswordEncoder passwordEncoder,
                   PersistentRateLimiter rateLimiter, ClientIp clientIp) {
        this.users = users;
        this.refreshTokens = refreshTokens;
        this.jwt = jwt;
        this.passwordEncoder = passwordEncoder;
        this.rateLimiter = rateLimiter;
        this.clientIp = clientIp;
    }

    @PostMapping("/login")
    @Transactional
    TokenResponse login(@Valid @RequestBody LoginRequest request, HttpServletRequest http) {
        if (!rateLimiter.tryAcquireCommitted("login:" + clientIp.hashedFrom(http), MAX_TENTATIVAS, JANELA)) {
            throw new ResponseStatusException(HttpStatus.TOO_MANY_REQUESTS,
                    "Demasiadas tentativas. Tenta daqui a uma hora.");
        }

        AdminUser user = users.findByEmail(request.email()).orElse(null);

        // Verificar sempre a password, mesmo sem utilizador, contra um hash descartável:
        // sem isto, o tempo de resposta diria a um atacante se o email existe.
        String hash = user != null ? user.getPasswordHash() : DUMMY_HASH;
        boolean matches = passwordEncoder.matches(request.password(), hash);

        if (user == null || !matches) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Credenciais inválidas");
        }

        user.markLoggedIn();
        return issueTokens(user);
    }

    @PostMapping("/refresh")
    @Transactional
    TokenResponse refresh(@Valid @RequestBody RefreshRequest request) {
        Instant now = Instant.now();
        RefreshToken stored = refreshTokens.findByTokenHash(jwt.hashRefreshToken(request.refreshToken()))
                .orElseThrow(AuthController::refreshInvalido);

        // Um token ja revogado a ser apresentado outra vez so tem duas explicacoes: o
        // cliente legitimo repetiu o pedido, ou alguem copiou o token e o legitimo ja o
        // rodou. Nao se distinguem; a resposta segura e fechar a familia inteira e
        // obrigar a novo login.
        if (stored.getRevokedAt() != null) {
            refreshTokens.revokeAllOf(stored.getUserId(), now);
            throw refreshInvalido();
        }
        if (!stored.isUsable(now)) {
            throw refreshInvalido();
        }

        AdminUser user = users.findById(stored.getUserId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Utilizador inexistente"));

        // Rotação: o token usado é revogado e sai um novo. O UPDATE condicional e o que
        // garante que, de dois pedidos simultaneos com o mesmo token, so um recebe par novo.
        if (refreshTokens.revokeIfActive(stored.getId(), now) != 1) {
            throw refreshInvalido();
        }
        return issueTokens(user);
    }

    private static ResponseStatusException refreshInvalido() {
        return new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Refresh token inválido");
    }

    private TokenResponse issueTokens(AdminUser user) {
        String refresh = jwt.generateRefreshToken();
        refreshTokens.save(new RefreshToken(user.getId(), jwt.hashRefreshToken(refresh),
                Instant.now().plus(jwt.refreshTtl())));
        String access = jwt.issueAccessToken(user);
        return new TokenResponse(access, refresh, jwt.accessTtl().toSeconds());
    }
}
