# CardosOS — Semana 4: Auth + Contactos — Plano de Implementação

> **Para workers agênticos:** SUB-SKILL OBRIGATÓRIA: usar superpowers:executing-plans para implementar este plano tarefa a tarefa. Os passos usam sintaxe de checkbox (`- [ ]`) para acompanhamento.

## Progresso (atualizado 2026-08-15)

- [x] Tarefa 1 — Dependências, chaves e schema de auth (`320bb4a`)
- [x] Tarefa 2 — Emissão e validação de JWT (`d9b2173`)
- [x] Tarefa 3 — Login, refresh e SecurityConfig (`7db79b5`)
- [x] Tarefa 4 — Schema e domínio de contacto (`aca7337`)
- [x] Tarefa 5 — Endpoint público de contacto (honeypot + rate limiting) (`fb1c06e`)
- [x] Tarefa 6 — Notificações: email via Resend (`412abbb`) — WhatsApp fora de âmbito, ver Desvios
- [x] Tarefa 7 — Endpoints de administração (`b6dae37`)
- [x] Tarefa 8 — Front-end: formulário de contacto (`cd1b301`)
- [x] Tarefa 9 — Front-end: painel de administração mínimo (`3c29114`)
- [x] Tarefa 10 — Verificação ponta a ponta e fecho da semana

**Semana 4 completa.** Lighthouse em produção, seis páginas: Accessibility **100** em todas, Performance 90–97. 27 testes automáticos passam.

Critério da semana (§12): "mensagem submetida chega ao email" ✓ e "destaque de projeto funciona no admin" ✓, ambos verificados com a aplicação a correr. A parte do segundo canal de notificação fica por cumprir, com a razão nos Desvios.

Corrigido durante a verificação final: `heading-order` em `/projetos`, onde os cartões usavam `h3` logo a seguir ao `h1` da página. `ProjectCard`/`ProjectGrid` passaram a aceitar `headingLevel` — na capa continuam `h3` (dentro de uma secção `h2`), em `/projetos` são `h2`.

**Achado na Tarefa 7, com consequência para o resto do projeto:** o primeiro `AdminPortfolioControllerTest` passava a devolver `200` onde devia dar `401` — um `@WebMvcTest` não carrega o `SecurityConfig`, por isso os testes de autorização não testavam autorização nenhuma. Corrigido com `@Import(SecurityConfig.class)` no teste, `@EnableWebSecurity` no `SecurityConfig` (para ser autossuficiente fora da auto-configuração) e a extração do bean `JwtDecoder` para `JwtDecoderConfig`, de forma a poder ser substituído por mock. **Qualquer teste futuro de "isto está protegido?" tem de importar o `SecurityConfig`, senão dá um falso positivo.**

Execução: inline, tarefa a tarefa, no branch `Developing`. Padrão de cada tarefa: escrever ficheiro(s) → `./mvnw test` (back-end) ou `npx tsc --noEmit` (front-end) → verificar a sério (`docker compose up --build -d` + `curl`; front-end no browser via `preview_start`) → parar processos → **um commit por tarefa**. No fim da semana: merge para `main` + tag `v0.4.0`.

**Objetivo:** Fechar o ciclo de contacto — um visitante submete o formulário, a mensagem fica na base de dados, chega ao email e ao WhatsApp — e dar ao David um painel autenticado para destacar projetos.

**Arquitetura:** `contact` publica `ContactSubmittedEvent`; `notification` reage com `@ApplicationModuleListener`, exatamente como `portfolio` já reage a `RepoSyncedEvent` (Semana 2). `contact` **nunca** chama o Resend ou o WhatsApp diretamente — não os conhece. `auth` expõe só validação de token ao resto da aplicação; ninguém lê a tabela de utilizadores fora dele.

**Tech Stack:** Spring Security 7 (via Spring Boot 4.1.0), `spring-boot-starter-oauth2-resource-server` com HMAC simétrico (sem biblioteca JWT externa — ver ADR-003), BCrypt, Bean Validation, `RestClient` (já em uso na Semana 2), Resend HTTP API, WhatsApp Cloud API (Meta Graph v21.0).

## Desvios ao Documento Técnico

1. **Sem segundo canal de notificação.** O RF-05 ("notificação em tempo real por Telegram/Discord") é **Should**, não Must, e fica **por implementar nesta semana**. Percurso da decisão, em 2026-08-16: o David escolheu WhatsApp em vez de Telegram; ao criar a conta, a Meta bloqueou-o — a conta Facebook dele está restringida de funcionalidades de negócio, o que impede criar o portefólio necessário à WhatsApp Cloud API. O bloqueio é do lado da Meta e não tem solução por código. Perante as alternativas (recurso lento e incerto, Telegram, Discord, ou nenhum), o David optou por não acrescentar nenhum canal por agora.

   O canal obrigatório — email — está feito e verificado. O `NotificationListeners` chama notificadores independentes, por isso acrescentar Telegram, Discord ou WhatsApp mais tarde é escrever uma classe e injetá-la, sem tocar no `contact`, no endpoint nem no formulário.

2. **SPF/DKIM/DMARC ficam por fazer.** O domínio `cardosos.dev` ainda não está registado (a Semana 1 ficou só em local — ver README). Sem domínio, o Resend só envia para o endereço da própria conta, em modo de teste, e não há onde pôr os registos DNS. A Tarefa 6 fica funcional e verificável nesse modo; os registos DNS entram quando o domínio existir, junto com o deploy que a Semana 1 deixou pendente. **Não é corte silencioso** — está aqui e no README.

3. **Sem `ExperienceController` nesta semana.** O §300 prevê-o, mas a experiência profissional está em conteúdo editorial estático no front-end (`lib/data/experience.ts`, decisão da Semana 3). Migrar isso para a base de dados é trabalho próprio, sem valor até o painel admin ter secção para o gerir. O critério da semana só exige "destaque de projeto funciona no admin".

## Restrições globais

- Um commit por tarefa. Mensagens em português, tipo convencional (`feat:`, `fix:`, `docs:`).
- `modulith:verify` tem de continuar a passar — `contact` não pode importar de `notification`, nem `portfolio` de `auth` a não ser pela interface nomeada.
- **Nenhum segredo em código ou em migração.** Tudo por variável de ambiente, com o `.env.example` atualizado. O `.env` está no `.gitignore` desde a Semana 1 e nunca foi commitado — manter assim.
- RGPD (§646): o IP de quem submete o formulário é guardado **só como hash com salt**, nunca em claro.
- P2 do Documento de Design: uma falha do Resend ou do WhatsApp **não** pode fazer o visitante ver um erro — a mensagem já está guardada, a notificação é secundária.
- Migrações continuam de onde a Semana 3 parou — **V6** em diante.
- Java 21, Spring Boot 4.1.0. Confirmar sempre o nome real da API antes de assumir: o Spring Security 7 mudou várias assinaturas face ao 6.

---

## Estrutura de ficheiros

```
backend/src/main/java/com/cardosos/
├── auth/
│   ├── AuthApi.java                      @NamedInterface — validação de token
│   ├── domain/AdminUser.java  AdminUserRepository.java
│   │         RefreshToken.java  RefreshTokenRepository.java
│   ├── internal/JwtService.java  AdminUserBootstrap.java
│   └── web/AuthController.java  dto/LoginRequest.java  TokenResponse.java
├── contact/
│   ├── domain/ContactMessage.java  ContactMessageRepository.java
│   ├── events/ContactSubmittedEvent.java
│   ├── internal/RateLimiter.java
│   └── web/ContactController.java  dto/ContactRequest.java
├── notification/
│   └── internal/EmailSender.java  WhatsAppNotifier.java  NotificationListeners.java
├── portfolio/web/AdminPortfolioController.java   (novo)
└── shared/security/SecurityConfig.java           (novo)

backend/src/main/resources/db/migration/
├── V6__auth_tables.sql
└── V7__contact_messages.sql

frontend/src/
├── app/
│   ├── contacto/page.tsx                 (novo)
│   ├── admin/page.tsx                    (novo)
│   └── api/proxy/
│       ├── contact/route.ts              (novo)
│       └── admin/[...path]/route.ts      (novo)
└── components/
    ├── contact/ContactForm.tsx           (novo)
    └── admin/AdminPanel.tsx  LoginForm.tsx  (novos)
```

---

### Tarefa 1: Dependências, chaves e schema de auth

**Ficheiros:**
- Modificar: `backend/pom.xml`
- Criar: `backend/src/main/resources/db/migration/V6__auth_tables.sql`
- Criar: `backend/src/main/java/com/cardosos/auth/domain/AdminUser.java`
- Criar: `backend/src/main/java/com/cardosos/auth/domain/AdminUserRepository.java`
- Criar: `backend/src/main/java/com/cardosos/auth/domain/RefreshToken.java`
- Criar: `backend/src/main/java/com/cardosos/auth/domain/RefreshTokenRepository.java`
- Modificar: `backend/src/main/resources/application.yml`
- Modificar: `.env.example`

**Interfaces:**
- Produz: `AdminUser` (com `getEmail()`, `getPasswordHash()`, `getRole()`), `AdminUserRepository.findByEmail(String)`, `RefreshToken`, `RefreshTokenRepository` — consumidos pelas Tarefas 2 e 3.

- [ ] **Passo 1: Acrescentar as dependências ao `pom.xml`**

Dentro de `<dependencies>`:

```xml
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-security</artifactId>
        </dependency>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-oauth2-resource-server</artifactId>
        </dependency>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-validation</artifactId>
        </dependency>
        <dependency>
            <groupId>org.springframework.security</groupId>
            <artifactId>spring-security-test</artifactId>
            <scope>test</scope>
        </dependency>
```

`oauth2-resource-server` traz o Nimbus JOSE, que dá `JwtEncoder`/`JwtDecoder` prontos. É por isso que **não** entra nenhuma biblioteca JWT extra (jjwt, java-jwt): o ADR-003 pede JWT próprio e proporcional, e o Spring já traz o necessário.

- [ ] **Passo 2: Migração V6**

`backend/src/main/resources/db/migration/V6__auth_tables.sql`:

```sql
CREATE TABLE auth_admin_user (
    id            UUID PRIMARY KEY,
    email         VARCHAR(255) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    role          VARCHAR(32)  NOT NULL DEFAULT 'ADMIN',
    created_at    TIMESTAMPTZ  NOT NULL DEFAULT now(),
    last_login_at TIMESTAMPTZ
);

CREATE TABLE auth_refresh_token (
    id         UUID PRIMARY KEY,
    user_id    UUID        NOT NULL REFERENCES auth_admin_user(id) ON DELETE CASCADE,
    token_hash VARCHAR(255) NOT NULL UNIQUE,
    expires_at TIMESTAMPTZ NOT NULL,
    revoked_at TIMESTAMPTZ,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE INDEX idx_refresh_token_user ON auth_refresh_token(user_id) WHERE revoked_at IS NULL;
```

Nenhum `INSERT` aqui de propósito: o utilizador administrador é criado no arranque a partir de variáveis de ambiente (Tarefa 3, Passo 4). Pôr um hash de password numa migração seria pô-lo no git para sempre.

- [ ] **Passo 3: Entidades**

`backend/src/main/java/com/cardosos/auth/domain/AdminUser.java`:

```java
package com.cardosos.auth.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "auth_admin_user")
public class AdminUser {

    @Id
    private UUID id;

    @Column(nullable = false, unique = true)
    private String email;

    @Column(name = "password_hash", nullable = false)
    private String passwordHash;

    @Column(nullable = false, length = 32)
    private String role;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "last_login_at")
    private Instant lastLoginAt;

    protected AdminUser() {
        // JPA
    }

    public AdminUser(String email, String passwordHash) {
        this.id = UUID.randomUUID();
        this.email = email;
        this.passwordHash = passwordHash;
        this.role = "ADMIN";
        this.createdAt = Instant.now();
    }

    public void markLoggedIn() {
        this.lastLoginAt = Instant.now();
    }

    public void changePasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    public UUID getId() { return id; }
    public String getEmail() { return email; }
    public String getPasswordHash() { return passwordHash; }
    public String getRole() { return role; }
    public Instant getLastLoginAt() { return lastLoginAt; }
}
```

`backend/src/main/java/com/cardosos/auth/domain/RefreshToken.java`:

```java
package com.cardosos.auth.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "auth_refresh_token")
public class RefreshToken {

    @Id
    private UUID id;

    @Column(name = "user_id", nullable = false)
    private UUID userId;

    @Column(name = "token_hash", nullable = false, unique = true)
    private String tokenHash;

    @Column(name = "expires_at", nullable = false)
    private Instant expiresAt;

    @Column(name = "revoked_at")
    private Instant revokedAt;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    protected RefreshToken() {
        // JPA
    }

    public RefreshToken(UUID userId, String tokenHash, Instant expiresAt) {
        this.id = UUID.randomUUID();
        this.userId = userId;
        this.tokenHash = tokenHash;
        this.expiresAt = expiresAt;
        this.createdAt = Instant.now();
    }

    public void revoke() {
        this.revokedAt = Instant.now();
    }

    public boolean isUsable(Instant now) {
        return revokedAt == null && expiresAt.isAfter(now);
    }

    public UUID getUserId() { return userId; }
    public Instant getExpiresAt() { return expiresAt; }
    public Instant getRevokedAt() { return revokedAt; }
}
```

Guarda-se o **hash** do refresh token, não o token. Se a base de dados for lida por quem não devia, os tokens continuam inúteis — mesma lógica das passwords.

- [ ] **Passo 4: Repositórios**

`backend/src/main/java/com/cardosos/auth/domain/AdminUserRepository.java`:

```java
package com.cardosos.auth.domain;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface AdminUserRepository extends JpaRepository<AdminUser, UUID> {

    Optional<AdminUser> findByEmail(String email);
}
```

`backend/src/main/java/com/cardosos/auth/domain/RefreshTokenRepository.java`:

```java
package com.cardosos.auth.domain;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface RefreshTokenRepository extends JpaRepository<RefreshToken, UUID> {

    Optional<RefreshToken> findByTokenHash(String tokenHash);
}
```

- [ ] **Passo 5: Configuração**

Acrescentar ao fim de `backend/src/main/resources/application.yml`:

```yaml
auth:
  # Chave HMAC de 256 bits em base64. Gerar com:
  #   openssl rand -base64 32
  # Sem valor por omissão de propósito: um segredo com fallback acaba sempre
  # por ir para produção sem ninguém dar por isso.
  jwt-secret: ${JWT_SECRET}
  access-token-ttl: PT15M
  refresh-token-ttl: P30D
  admin-email: ${ADMIN_EMAIL:}
  admin-password: ${ADMIN_PASSWORD:}
```

E ao `.env.example` da raiz:

```bash
# auth (semana 4)
JWT_SECRET=
ADMIN_EMAIL=
ADMIN_PASSWORD=
```

- [ ] **Passo 6: Compilar**

```bash
cd backend
./mvnw -q compile
```

Esperado: sem erros. A aplicação ainda **não** arranca sem `JWT_SECRET` definido — é intencional e fica resolvido no fim da Tarefa 3, quando houver `.env` com a chave.

- [ ] **Passo 7: Commit**

```bash
git add backend/pom.xml backend/src/main/resources/db/migration/V6__auth_tables.sql backend/src/main/java/com/cardosos/auth backend/src/main/resources/application.yml .env.example
git commit -m "feat: dependencias de seguranca e schema de auth"
```

---

### Tarefa 2: Emissão e validação de JWT

**Ficheiros:**
- Criar: `backend/src/main/java/com/cardosos/auth/internal/JwtService.java`
- Criar: `backend/src/test/java/com/cardosos/auth/internal/JwtServiceTest.java`

**Interfaces:**
- Consome: configuração `auth.*` (Tarefa 1).
- Produz: `JwtService.issueAccessToken(AdminUser)` → `String`; `JwtService.hashRefreshToken(String)` → `String`; `JwtService.generateRefreshToken()` → `String`. Usados pela Tarefa 3.

- [ ] **Passo 1: Escrever o teste primeiro (vai falhar)**

`backend/src/test/java/com/cardosos/auth/internal/JwtServiceTest.java`:

```java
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
```

- [ ] **Passo 2: Correr e confirmar que falha**

```bash
cd backend
./mvnw test -Dtest=JwtServiceTest
```

Esperado: falha de compilação — `JwtService` não existe.

- [ ] **Passo 3: Implementar**

`backend/src/main/java/com/cardosos/auth/internal/JwtService.java`:

```java
package com.cardosos.auth.internal;

import com.cardosos.auth.domain.AdminUser;
import com.nimbusds.jose.jwk.source.ImmutableSecret;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.properties.bind.DefaultValue;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.Jwt;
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

    private final SecretKey key;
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
        this.key = new SecretKeySpec(raw, ALGORITHM);
        this.accessTtl = accessTtl;
        this.refreshTtl = refreshTtl;
        this.encoder = new NimbusJwtEncoder(new ImmutableSecret<>(this.key));
        this.decoder = NimbusJwtDecoder.withSecretKey(this.key).build();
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
     * atacável por dicionário como uma password. O salt aqui só impediria a procura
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

    public Duration refreshTtl() {
        return refreshTtl;
    }

    public JwtDecoder decoder() {
        return decoder;
    }
}
```

Se o `NimbusJwtEncoder` ou o `ImmutableSecret` tiverem nomes diferentes no Spring Security 7, confirmar o import real antes de inventar — a API mudou entre a 5 e a 6, e pode ter mudado outra vez.

- [ ] **Passo 4: Correr e confirmar que passa**

```bash
cd backend
./mvnw test -Dtest=JwtServiceTest
```

Esperado: `BUILD SUCCESS`, 2 testes verdes.

- [ ] **Passo 5: Commit**

```bash
git add backend/src/main/java/com/cardosos/auth/internal/JwtService.java backend/src/test/java/com/cardosos/auth/internal/JwtServiceTest.java
git commit -m "feat: emissao e validacao de tokens JWT"
```

---

### Tarefa 3: Login, refresh e SecurityConfig

**Ficheiros:**
- Criar: `backend/src/main/java/com/cardosos/auth/AuthApi.java`
- Criar: `backend/src/main/java/com/cardosos/auth/web/dto/LoginRequest.java`
- Criar: `backend/src/main/java/com/cardosos/auth/web/dto/TokenResponse.java`
- Criar: `backend/src/main/java/com/cardosos/auth/web/AuthController.java`
- Criar: `backend/src/main/java/com/cardosos/auth/internal/AdminUserBootstrap.java`
- Criar: `backend/src/main/java/com/cardosos/auth/internal/SecurityConfig.java` (**divergência confirmada na execução:** o plano previa-o em `shared/security`, mas precisa do `JwtService`, que é interno de `auth`, e o Modulith só permite aceder ao pacote raiz ou às interfaces nomeadas de outro módulo. Foi criado logo em `auth.internal`, que é onde pertence de facto. `ModularityTests` passa.)

**Interfaces:**
- Consome: `JwtService` (Tarefa 2), `AdminUserRepository`/`RefreshTokenRepository` (Tarefa 1).
- Produz: `POST /api/v1/auth/login` e `POST /api/v1/auth/refresh`, ambos devolvendo `TokenResponse { accessToken, refreshToken, expiresIn }`. Protege `/api/v1/admin/**`. Consumidos pelas Tarefas 7 e 9.

- [ ] **Passo 1: DTOs**

`backend/src/main/java/com/cardosos/auth/web/dto/LoginRequest.java`:

```java
package com.cardosos.auth.web.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record LoginRequest(@NotBlank @Email String email, @NotBlank String password) {
}
```

`backend/src/main/java/com/cardosos/auth/web/dto/TokenResponse.java`:

```java
package com.cardosos.auth.web.dto;

public record TokenResponse(String accessToken, String refreshToken, long expiresIn) {
}
```

- [ ] **Passo 2: Interface nomeada do módulo**

`backend/src/main/java/com/cardosos/auth/AuthApi.java`:

```java
package com.cardosos.auth;

import org.springframework.modulith.NamedInterface;

/**
 * Superfície pública do módulo auth. Está vazia de propósito: a validação do token
 * é feita pelo filtro do Spring Security (configurado em shared/security), não por
 * chamadas de outros módulos. Existe para que o Modulith documente a fronteira e
 * para que qualquer necessidade futura entre por aqui, não por dentro do módulo.
 */
@NamedInterface("auth-api")
public interface AuthApi {
}
```

- [ ] **Passo 3: Controlador**

`backend/src/main/java/com/cardosos/auth/web/AuthController.java`:

```java
package com.cardosos.auth.web;

import com.cardosos.auth.domain.AdminUser;
import com.cardosos.auth.domain.AdminUserRepository;
import com.cardosos.auth.domain.RefreshToken;
import com.cardosos.auth.domain.RefreshTokenRepository;
import com.cardosos.auth.internal.JwtService;
import com.cardosos.auth.web.dto.LoginRequest;
import com.cardosos.auth.web.dto.TokenResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/auth")
class AuthController {

    private final AdminUserRepository users;
    private final RefreshTokenRepository refreshTokens;
    private final JwtService jwt;
    private final PasswordEncoder passwordEncoder;

    AuthController(AdminUserRepository users, RefreshTokenRepository refreshTokens,
                   JwtService jwt, PasswordEncoder passwordEncoder) {
        this.users = users;
        this.refreshTokens = refreshTokens;
        this.jwt = jwt;
        this.passwordEncoder = passwordEncoder;
    }

    @PostMapping("/login")
    @Transactional
    TokenResponse login(@Valid @RequestBody LoginRequest request) {
        AdminUser user = users.findByEmail(request.email()).orElse(null);

        // Verificar sempre a password, mesmo sem utilizador, contra um hash descartável:
        // sem isto, o tempo de resposta diria a um atacante se o email existe.
        String hash = user != null ? user.getPasswordHash() : "$2a$10$invalidinvalidinvalidinvalidinvalidinvalidinvalidinvalidi";
        boolean matches = passwordEncoder.matches(request.password(), hash);

        if (user == null || !matches) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Credenciais inválidas");
        }

        user.markLoggedIn();
        return issueTokens(user);
    }

    @PostMapping("/refresh")
    @Transactional
    TokenResponse refresh(@RequestBody Map<String, String> body) {
        String presented = body.get("refreshToken");
        if (presented == null || presented.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "refreshToken em falta");
        }

        RefreshToken stored = refreshTokens.findByTokenHash(jwt.hashRefreshToken(presented))
                .filter(token -> token.isUsable(Instant.now()))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Refresh token inválido"));

        AdminUser user = users.findById(stored.getUserId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Utilizador inexistente"));

        // Rotação: o token usado é revogado e sai um novo. Se um token roubado for
        // usado depois do legítimo, já não serve.
        stored.revoke();
        return issueTokens(user);
    }

    private TokenResponse issueTokens(AdminUser user) {
        String refresh = jwt.generateRefreshToken();
        refreshTokens.save(new RefreshToken(user.getId(), jwt.hashRefreshToken(refresh),
                Instant.now().plus(jwt.refreshTtl())));
        String access = jwt.issueAccessToken(user);
        return new TokenResponse(access, refresh, 15 * 60L);
    }
}
```

- [ ] **Passo 4: Criação do administrador no arranque**

`backend/src/main/java/com/cardosos/auth/internal/AdminUserBootstrap.java`:

```java
package com.cardosos.auth.internal;

import com.cardosos.auth.domain.AdminUser;
import com.cardosos.auth.domain.AdminUserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
class AdminUserBootstrap implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(AdminUserBootstrap.class);

    private final AdminUserRepository users;
    private final PasswordEncoder passwordEncoder;
    private final String email;
    private final String password;

    AdminUserBootstrap(AdminUserRepository users, PasswordEncoder passwordEncoder,
                       @Value("${auth.admin-email:}") String email,
                       @Value("${auth.admin-password:}") String password) {
        this.users = users;
        this.passwordEncoder = passwordEncoder;
        this.email = email;
        this.password = password;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (email.isBlank() || password.isBlank()) {
            log.info("ADMIN_EMAIL/ADMIN_PASSWORD não definidos — nenhum administrador criado");
            return;
        }

        users.findByEmail(email).ifPresentOrElse(
                existing -> {
                    // Repor a password a cada arranque permite recuperar acesso mudando
                    // a variável de ambiente, sem mexer na base de dados à mão.
                    existing.changePasswordHash(passwordEncoder.encode(password));
                    log.info("Administrador {} já existia — password reposta a partir do ambiente", email);
                },
                () -> {
                    users.save(new AdminUser(email, passwordEncoder.encode(password)));
                    log.info("Administrador {} criado", email);
                });
    }
}
```

- [ ] **Passo 5: SecurityConfig**

`backend/src/main/java/com/cardosos/auth/internal/SecurityConfig.java`:

```java
package com.cardosos.auth.internal;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

@Configuration
class SecurityConfig {

    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    JwtDecoder jwtDecoder(JwtService jwtService) {
        return jwtService.decoder();
    }

    @Bean
    SecurityFilterChain filterChain(HttpSecurity http, JwtDecoder jwtDecoder) throws Exception {
        JwtGrantedAuthoritiesConverter authorities = new JwtGrantedAuthoritiesConverter();
        authorities.setAuthoritiesClaimName("role");
        authorities.setAuthorityPrefix("ROLE_");

        JwtAuthenticationConverter converter = new JwtAuthenticationConverter();
        converter.setJwtGrantedAuthoritiesConverter(authorities);

        http
                .cors(cors -> cors.configurationSource(corsSource()))
                // API sem sessão nem formulário: CSRF não se aplica, o token é que autentica.
                .csrf(csrf -> csrf.disable())
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/api/v1/admin/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.POST, "/api/v1/auth/**").permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/v1/contact").permitAll()
                        .requestMatchers("/api/v1/**", "/actuator/health").permitAll()
                        .anyRequest().denyAll())
                .oauth2ResourceServer(oauth -> oauth.jwt(jwt -> jwt
                        .decoder(jwtDecoder)
                        .jwtAuthenticationConverter(converter)));

        return http.build();
    }

    private CorsConfigurationSource corsSource() {
        CorsConfiguration config = new CorsConfiguration();
        // §439 do Documento Técnico. Em produção junta-se https://cardosos.dev.
        config.setAllowedOrigins(List.of("http://localhost:3000"));
        config.setAllowedMethods(List.of("GET", "POST", "PATCH", "OPTIONS"));
        config.setAllowedHeaders(List.of("Authorization", "Content-Type"));
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);
        return source;
    }
}
```

Fica em `auth.internal` e não em `shared` — ver a nota na lista de ficheiros acima. `ModularityTests` confirmou que assim passa.

- [ ] **Passo 6: Verificar módulos e testes**

```bash
cd backend
./mvnw test
```

Esperado: `BUILD SUCCESS`, incluindo `ModularityTests`. Se `modulith:verify` acusar a dependência acima, aplicar a correção indicada e **atualizar este plano** a dizer onde o ficheiro ficou.

- [ ] **Passo 7: Verificar a sério com a aplicação a correr**

Gerar uma chave e pôr no `.env` da raiz (nunca commitado):

```bash
openssl rand -base64 32
```

Acrescentar ao `.env`: `JWT_SECRET=<a chave gerada>`, `ADMIN_EMAIL=david@exemplo.pt`, `ADMIN_PASSWORD=<uma password forte>`.

```bash
docker compose up --build -d
```

```bash
curl -s -X POST http://localhost:8080/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"david@exemplo.pt","password":"<a password>"}'
```

Esperado: JSON com `accessToken`, `refreshToken`, `expiresIn: 900`. Confirmar também que credenciais erradas devolvem `401`, e que `/api/v1/projects` continua a responder `200` sem token (é público).

```bash
docker compose down
```

- [ ] **Passo 8: Commit**

```bash
git add backend/src/main/java/com/cardosos/auth backend/src/main/java/com/cardosos/shared
git commit -m "feat: login com JWT, rotacao de refresh token e protecao de /admin"
```

---

### Tarefa 4: Schema e domínio de contacto

**Ficheiros:**
- Criar: `backend/src/main/resources/db/migration/V7__contact_messages.sql`
- Criar: `backend/src/main/java/com/cardosos/contact/domain/ContactMessage.java`
- Criar: `backend/src/main/java/com/cardosos/contact/domain/ContactMessageRepository.java`
- Criar: `backend/src/main/java/com/cardosos/contact/events/ContactSubmittedEvent.java`
- Criar: `backend/src/main/java/com/cardosos/contact/events/package-info.java` (**esquecido no plano original:** sem `@NamedInterface` neste pacote, o `notification` não pode importar o evento e o `ModularityTests` falha. O módulo `integrations` já tinha o equivalente desde a Semana 2 — bastava seguir o mesmo padrão.)

**Interfaces:**
- Produz: `ContactMessage`, `ContactMessageRepository`, e `ContactSubmittedEvent(UUID id, String name, String email, String subject, String message, Instant submittedAt)` — o evento é consumido pela Tarefa 6.

- [ ] **Passo 1: Migração V7**

`backend/src/main/resources/db/migration/V7__contact_messages.sql`:

```sql
CREATE TABLE contact_message (
    id            UUID PRIMARY KEY,
    name          VARCHAR(120)  NOT NULL,
    email         VARCHAR(255)  NOT NULL,
    subject       VARCHAR(200),
    message       TEXT          NOT NULL,
    ip_hash       VARCHAR(64),
    user_agent    VARCHAR(400),
    submitted_at  TIMESTAMPTZ   NOT NULL DEFAULT now(),
    notified_at   TIMESTAMPTZ
);

CREATE INDEX idx_contact_message_recent ON contact_message(submitted_at DESC);
```

`ip_hash` e não `ip`: §646 do Documento Técnico exige IPs só como hash com salt.

- [ ] **Passo 2: Entidade**

`backend/src/main/java/com/cardosos/contact/domain/ContactMessage.java`:

```java
package com.cardosos.contact.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "contact_message")
public class ContactMessage {

    @Id
    private UUID id;

    @Column(nullable = false, length = 120)
    private String name;

    @Column(nullable = false)
    private String email;

    @Column(length = 200)
    private String subject;

    @Column(nullable = false, columnDefinition = "text")
    private String message;

    @Column(name = "ip_hash", length = 64)
    private String ipHash;

    @Column(name = "user_agent", length = 400)
    private String userAgent;

    @Column(name = "submitted_at", nullable = false)
    private Instant submittedAt;

    @Column(name = "notified_at")
    private Instant notifiedAt;

    protected ContactMessage() {
        // JPA
    }

    public ContactMessage(String name, String email, String subject, String message,
                          String ipHash, String userAgent) {
        this.id = UUID.randomUUID();
        this.name = name;
        this.email = email;
        this.subject = subject;
        this.message = message;
        this.ipHash = ipHash;
        this.userAgent = userAgent;
        this.submittedAt = Instant.now();
    }

    public void markNotified() {
        this.notifiedAt = Instant.now();
    }

    public UUID getId() { return id; }
    public String getName() { return name; }
    public String getEmail() { return email; }
    public String getSubject() { return subject; }
    public String getMessage() { return message; }
    public Instant getSubmittedAt() { return submittedAt; }
    public Instant getNotifiedAt() { return notifiedAt; }
}
```

- [ ] **Passo 3: Repositório e evento**

`backend/src/main/java/com/cardosos/contact/domain/ContactMessageRepository.java`:

```java
package com.cardosos.contact.domain;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface ContactMessageRepository extends JpaRepository<ContactMessage, UUID> {

    List<ContactMessage> findTop50ByOrderBySubmittedAtDesc();
}
```

`backend/src/main/java/com/cardosos/contact/events/ContactSubmittedEvent.java`:

```java
package com.cardosos.contact.events;

import java.time.Instant;
import java.util.UUID;

public record ContactSubmittedEvent(
        UUID id,
        String name,
        String email,
        String subject,
        String message,
        Instant submittedAt) {
}
```

E o `package-info.java` no mesmo pacote, sem o qual a Tarefa 6 não compila:

```java
@NamedInterface
package com.cardosos.contact.events;

import org.springframework.modulith.NamedInterface;
```

- [ ] **Passo 4: Correr a suite**

```bash
cd backend
./mvnw test
```

Esperado: `BUILD SUCCESS`. A migração V7 é aplicada pelos testes com Testcontainers.

- [ ] **Passo 5: Commit**

```bash
git add backend/src/main/resources/db/migration/V7__contact_messages.sql backend/src/main/java/com/cardosos/contact
git commit -m "feat: schema e dominio das mensagens de contacto"
```

---

### Tarefa 5: Endpoint público de contacto

**Ficheiros:**
- Criar: `backend/src/main/java/com/cardosos/contact/web/dto/ContactRequest.java`
- Criar: `backend/src/main/java/com/cardosos/contact/internal/RateLimiter.java`
- Criar: `backend/src/main/java/com/cardosos/contact/web/ContactController.java`
- Criar: `backend/src/test/java/com/cardosos/contact/web/ContactControllerTest.java`

**Interfaces:**
- Consome: `ContactMessageRepository`, `ContactSubmittedEvent` (Tarefa 4).
- Produz: `POST /api/v1/contact`, público. Consumido pela Tarefa 8.

- [ ] **Passo 1: DTO com validação e honeypot**

`backend/src/main/java/com/cardosos/contact/web/dto/ContactRequest.java`:

```java
package com.cardosos.contact.web.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ContactRequest(
        @NotBlank @Size(max = 120) String name,
        @NotBlank @Email @Size(max = 255) String email,
        @Size(max = 200) String subject,
        @NotBlank @Size(max = 5000) String message,
        /**
         * Honeypot: campo escondido por CSS no formulário. Um humano nunca o vê, logo
         * nunca o preenche; a maioria dos bots preenche tudo o que encontra. Se vier
         * preenchido, a resposta é 200 na mesma — dizer "rejeitado" ensinaria o bot a
         * contornar. Ver §743 do Documento de Design.
         */
        String website) {

    public boolean looksLikeBot() {
        return website != null && !website.isBlank();
    }
}
```

- [ ] **Passo 2: Rate limiter**

`backend/src/main/java/com/cardosos/contact/internal/RateLimiter.java`:

```java
package com.cardosos.contact.internal;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Janela fixa por chave, em memória. Sem Bucket4j nem Redis de propósito: é um
 * endpoint, numa instância só, com um limite baixo. A mesma lógica de proporção do
 * ADR-003 — a solução tem de ser do tamanho do problema.
 *
 * Nota para a Semana 7: se passar a haver mais de uma instância, isto deixa de
 * contar bem e passa a precisar de estado partilhado.
 */
@Component
public class RateLimiter {

    private static final int MAX_PER_WINDOW = 3;
    private static final Duration WINDOW = Duration.ofHours(1);

    private record Counter(Instant windowStart, AtomicInteger count) {
    }

    private final Map<String, Counter> counters = new ConcurrentHashMap<>();

    /** @return true se o pedido pode passar. */
    public boolean tryAcquire(String key) {
        Instant now = Instant.now();
        Counter counter = counters.compute(key, (k, existing) -> {
            if (existing == null || existing.windowStart().plus(WINDOW).isBefore(now)) {
                return new Counter(now, new AtomicInteger(0));
            }
            return existing;
        });
        return counter.count().incrementAndGet() <= MAX_PER_WINDOW;
    }

    @Scheduled(fixedDelay = 900_000) // 15 min
    void evictExpired() {
        Instant cutoff = Instant.now().minus(WINDOW);
        counters.entrySet().removeIf(entry -> entry.getValue().windowStart().isBefore(cutoff));
    }
}
```

- [ ] **Passo 3: Controlador**

`backend/src/main/java/com/cardosos/contact/web/ContactController.java`:

```java
package com.cardosos.contact.web;

import com.cardosos.contact.domain.ContactMessage;
import com.cardosos.contact.domain.ContactMessageRepository;
import com.cardosos.contact.events.ContactSubmittedEvent;
import com.cardosos.contact.internal.RateLimiter;
import com.cardosos.contact.web.dto.ContactRequest;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.HexFormat;
import java.util.Map;

@RestController
class ContactController {

    private static final Logger log = LoggerFactory.getLogger(ContactController.class);

    private final ContactMessageRepository messages;
    private final ApplicationEventPublisher events;
    private final RateLimiter rateLimiter;
    private final String ipSalt;

    ContactController(ContactMessageRepository messages, ApplicationEventPublisher events,
                      RateLimiter rateLimiter, @Value("${contact.ip-salt:cardosos-local}") String ipSalt) {
        this.messages = messages;
        this.events = events;
        this.rateLimiter = rateLimiter;
        this.ipSalt = ipSalt;
    }

    @PostMapping("/api/v1/contact")
    @ResponseStatus(HttpStatus.ACCEPTED)
    @Transactional
    Map<String, String> submit(@Valid @RequestBody ContactRequest request, HttpServletRequest http) {
        String ipHash = hashIp(clientIp(http));

        if (request.looksLikeBot()) {
            // 202 sem guardar nada: para o bot é indistinguível de sucesso.
            log.info("Submissão de contacto rejeitada pelo honeypot");
            return Map.of("status", "accepted");
        }

        if (!rateLimiter.tryAcquire(ipHash)) {
            throw new ResponseStatusException(HttpStatus.TOO_MANY_REQUESTS,
                    "Demasiadas mensagens. Tenta daqui a pouco.");
        }

        ContactMessage saved = messages.save(new ContactMessage(
                request.name().trim(),
                request.email().trim(),
                request.subject() == null ? null : request.subject().trim(),
                request.message().trim(),
                ipHash,
                truncate(http.getHeader("User-Agent"))));

        events.publishEvent(new ContactSubmittedEvent(saved.getId(), saved.getName(), saved.getEmail(),
                saved.getSubject(), saved.getMessage(), saved.getSubmittedAt()));

        return Map.of("status", "accepted");
    }

    private String clientIp(HttpServletRequest http) {
        // Atrás do Caddy (semana 1) o IP real vem no X-Forwarded-For.
        String forwarded = http.getHeader("X-Forwarded-For");
        if (forwarded != null && !forwarded.isBlank()) {
            return forwarded.split(",")[0].trim();
        }
        return http.getRemoteAddr();
    }

    private String hashIp(String ip) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            return HexFormat.of().formatHex(digest.digest((ipSalt + ip).getBytes(StandardCharsets.UTF_8)));
        } catch (Exception e) {
            throw new IllegalStateException("SHA-256 indisponível", e);
        }
    }

    private static String truncate(String value) {
        if (value == null) return null;
        return value.length() <= 400 ? value : value.substring(0, 400);
    }
}
```

- [ ] **Passo 4: Teste**

`backend/src/test/java/com/cardosos/contact/web/ContactControllerTest.java`:

```java
package com.cardosos.contact.web;

import com.cardosos.contact.domain.ContactMessageRepository;
import com.cardosos.contact.internal.RateLimiter;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ContactController.class)
@Import(RateLimiter.class)
class ContactControllerTest {

    @Autowired
    MockMvc mockMvc;

    @MockitoBean
    ContactMessageRepository messages;

    @Test
    void rejectsInvalidEmail() throws Exception {
        mockMvc.perform(post("/api/v1/contact")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"David","email":"nao-e-email","message":"Olá"}
                                """))
                .andExpect(status().isBadRequest());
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
```

O teste do honeypot é um dos testes obrigatórios do §743 do Documento de Design.

- [ ] **Passo 5: Correr**

```bash
cd backend
./mvnw test -Dtest=ContactControllerTest
```

Esperado: `BUILD SUCCESS`. Se o `@WebMvcTest` falhar por causa do `SecurityFilterChain` (que precisa do `JwtDecoder`), acrescentar `@MockitoBean JwtDecoder jwtDecoder;` à classe de teste.

- [ ] **Passo 6: Commit**

```bash
git add backend/src/main/java/com/cardosos/contact backend/src/test/java/com/cardosos/contact
git commit -m "feat: endpoint publico de contacto com honeypot e rate limiting"
```

---

### Tarefa 6: Notificações — email (Resend) e WhatsApp

**Ficheiros:**
- Criar: `backend/src/main/java/com/cardosos/notification/internal/EmailSender.java`
- Criar: `backend/src/main/java/com/cardosos/notification/internal/WhatsAppNotifier.java`
- Criar: `backend/src/main/java/com/cardosos/notification/internal/NotificationListeners.java`
- Modificar: `backend/src/main/resources/application.yml`
- Modificar: `.env.example`

**Interfaces:**
- Consome: `ContactSubmittedEvent` (Tarefa 4).
- Produz: nada para outros módulos — `notification` só consome eventos (§154).

- [ ] **Passo 1: Configuração**

Acrescentar ao `application.yml`:

```yaml
notification:
  resend:
    api-key: ${RESEND_API_KEY:}
    from: ${CONTACT_FROM_EMAIL:}
    to: ${CONTACT_TO_EMAIL:}
  whatsapp:
    access-token: ${WHATSAPP_ACCESS_TOKEN:}
    phone-number-id: ${WHATSAPP_PHONE_NUMBER_ID:}
    to: ${WHATSAPP_TO:}
    template: ${WHATSAPP_TEMPLATE:contacto_novo}
```

E ao `.env.example`:

```bash
# notificações (semana 4)
RESEND_API_KEY=
CONTACT_FROM_EMAIL=
CONTACT_TO_EMAIL=

# WhatsApp Cloud API (Meta). O número de teste que a Meta dá ao criar a app
# chega para desenvolvimento — envia para até 5 números verificados.
WHATSAPP_ACCESS_TOKEN=
WHATSAPP_PHONE_NUMBER_ID=
WHATSAPP_TO=351900000000
WHATSAPP_TEMPLATE=contacto_novo
```

Todos com valor por omissão vazio: sem chaves, os notificadores registam em log e não fazem nada — a aplicação arranca à mesma.

- [ ] **Passo 2: EmailSender**

`backend/src/main/java/com/cardosos/notification/internal/EmailSender.java`:

```java
package com.cardosos.notification.internal;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.Map;

@Component
class EmailSender {

    private static final Logger log = LoggerFactory.getLogger(EmailSender.class);

    private final RestClient client;
    private final String apiKey;
    private final String from;
    private final String to;

    EmailSender(RestClient.Builder builder,
                @Value("${notification.resend.api-key:}") String apiKey,
                @Value("${notification.resend.from:}") String from,
                @Value("${notification.resend.to:}") String to) {
        this.client = builder.baseUrl("https://api.resend.com").build();
        this.apiKey = apiKey;
        this.from = from;
        this.to = to;
    }

    boolean isConfigured() {
        return !apiKey.isBlank() && !from.isBlank() && !to.isBlank();
    }

    /** @return true se o email saiu. Nunca lança — ver P2. */
    boolean send(String subject, String body) {
        if (!isConfigured()) {
            log.warn("Resend não configurado — email não enviado. Assunto: {}", subject);
            return false;
        }
        try {
            client.post()
                    .uri("/emails")
                    .header("Authorization", "Bearer " + apiKey)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(Map.of("from", from, "to", to, "subject", subject, "text", body))
                    .retrieve()
                    .toBodilessEntity();
            log.info("Email de contacto enviado para {}", to);
            return true;
        } catch (Exception e) {
            log.error("Falha ao enviar email pelo Resend", e);
            return false;
        }
    }
}
```

- [ ] **Passo 3: WhatsAppNotifier**

`backend/src/main/java/com/cardosos/notification/internal/WhatsAppNotifier.java`:

```java
package com.cardosos.notification.internal;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.Map;

/**
 * WhatsApp Cloud API (Meta Graph v21.0).
 *
 * Só envia mensagens de template: a API só permite texto livre dentro de 24h depois
 * de o destinatário escrever à conta, e uma notificação de formulário nunca cai nessa
 * janela. O template tem de ser criado e aprovado no painel da Meta antes disto
 * funcionar — ver o passo de verificação.
 *
 * Template esperado ({{1}} = nome, {{2}} = email, {{3}} = mensagem):
 *
 *   Novo contacto no site.
 *   Nome: {{1}}
 *   Email: {{2}}
 *   Mensagem: {{3}}
 *   — CardosOS
 *
 * O "— CardosOS" final não é decoração: a Meta rejeita templates cujo corpo termina
 * numa variável. A primeira versão deste plano acabava em {{3}} e teria sido recusada.
 */
@Component
class WhatsAppNotifier {

    private static final Logger log = LoggerFactory.getLogger(WhatsAppNotifier.class);
    private static final int MAX_PARAM_LENGTH = 900; // a Meta rejeita parâmetros muito longos

    private final RestClient client;
    private final String accessToken;
    private final String phoneNumberId;
    private final String to;
    private final String template;

    WhatsAppNotifier(RestClient.Builder builder,
                     @Value("${notification.whatsapp.access-token:}") String accessToken,
                     @Value("${notification.whatsapp.phone-number-id:}") String phoneNumberId,
                     @Value("${notification.whatsapp.to:}") String to,
                     @Value("${notification.whatsapp.template:contacto_novo}") String template) {
        this.client = builder.baseUrl("https://graph.facebook.com/v21.0").build();
        this.accessToken = accessToken;
        this.phoneNumberId = phoneNumberId;
        this.to = to;
        this.template = template;
    }

    boolean isConfigured() {
        return !accessToken.isBlank() && !phoneNumberId.isBlank() && !to.isBlank();
    }

    /** @return true se a mensagem saiu. Nunca lança — ver P2. */
    boolean notifyContact(String name, String email, String message) {
        if (!isConfigured()) {
            log.warn("WhatsApp não configurado — notificação não enviada (contacto de {})", name);
            return false;
        }
        try {
            client.post()
                    .uri("/{phoneNumberId}/messages", phoneNumberId)
                    .header("Authorization", "Bearer " + accessToken)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(Map.of(
                            "messaging_product", "whatsapp",
                            "to", to,
                            "type", "template",
                            "template", Map.of(
                                    "name", template,
                                    "language", Map.of("code", "pt_PT"),
                                    "components", List.of(Map.of(
                                            "type", "body",
                                            "parameters", List.of(
                                                    param(name),
                                                    param(email),
                                                    param(message)))))))
                    .retrieve()
                    .toBodilessEntity();
            log.info("Notificação de WhatsApp enviada");
            return true;
        } catch (Exception e) {
            log.error("Falha ao enviar notificação de WhatsApp", e);
            return false;
        }
    }

    private static Map<String, String> param(String value) {
        String clean = value == null ? "" : value.replaceAll("\\s+", " ").trim();
        if (clean.length() > MAX_PARAM_LENGTH) {
            clean = clean.substring(0, MAX_PARAM_LENGTH) + "…";
        }
        return Map.of("type", "text", "text", clean);
    }
}
```

O `replaceAll("\\s+", " ")` não é cosmético: a Meta rejeita parâmetros de template com quebras de linha ou tabulações, e uma mensagem de formulário traz-nas quase sempre.

- [ ] **Passo 4: Listener**

`backend/src/main/java/com/cardosos/notification/internal/NotificationListeners.java`:

```java
package com.cardosos.notification.internal;

import com.cardosos.contact.events.ContactSubmittedEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.modulith.events.ApplicationModuleListener;
import org.springframework.stereotype.Component;

@Component
class NotificationListeners {

    private static final Logger log = LoggerFactory.getLogger(NotificationListeners.class);

    private final EmailSender emailSender;
    private final WhatsAppNotifier whatsApp;

    NotificationListeners(EmailSender emailSender, WhatsAppNotifier whatsApp) {
        this.emailSender = emailSender;
        this.whatsApp = whatsApp;
    }

    @ApplicationModuleListener
    void on(ContactSubmittedEvent event) {
        String subject = "Novo contacto: " + (event.subject() == null ? event.name() : event.subject());
        String body = """
                Nome: %s
                Email: %s
                Assunto: %s
                Recebido: %s

                %s
                """.formatted(event.name(), event.email(),
                event.subject() == null ? "(sem assunto)" : event.subject(),
                event.submittedAt(), event.message());

        boolean email = emailSender.send(subject, body);
        boolean wpp = whatsApp.notifyContact(event.name(), event.email(), event.message());

        if (!email && !wpp) {
            // A mensagem está guardada; nenhum canal saiu. Não relançar: repetir o
            // evento não resolve chaves em falta, e a Semana 6 é que trata de retentativas.
            log.warn("Contacto {} guardado mas sem notificação entregue", event.id());
        }
    }
}
```

- [ ] **Passo 5: Correr a suite**

```bash
cd backend
./mvnw test
```

Esperado: `BUILD SUCCESS`, incluindo `ModularityTests` — `notification` importa de `contact.events`, o que é permitido porque é um pacote de eventos publicado.

- [ ] **Passo 6: Verificar com credenciais reais**

Preparação, fora do código:

1. **Resend:** criar conta em resend.com, gerar API key. Sem domínio verificado, o Resend só envia para o email da própria conta — pôr esse endereço em `CONTACT_TO_EMAIL` e `onboarding@resend.dev` em `CONTACT_FROM_EMAIL`.
2. **WhatsApp:** criar app em developers.facebook.com (tipo *Business*) → produto WhatsApp. A Meta dá um número de teste grátis e um `Phone Number ID` — o número descartável só é preciso em produção. Verificar o número pessoal como destinatário (máximo 5 no número de teste). Testar com o template `hello_world`, que já vem criado. O token da página de *API Setup* expira em 24h: para o projeto, gerar um permanente em business.facebook.com → Utilizadores do sistema, com a permissão `whatsapp_business_messaging`. Por fim criar o template `contacto_novo`, categoria **Utility**, idioma **Portuguese (PT)**, com o corpo indicado no `WhatsAppNotifier` — incluindo a linha final `— CardosOS`, sem a qual a Meta recusa por o corpo terminar numa variável.

Com as variáveis no `.env`:

```bash
docker compose up --build -d
curl -s -X POST http://localhost:8080/api/v1/contact \
  -H "Content-Type: application/json" \
  -d '{"name":"Teste","email":"teste@exemplo.pt","subject":"Olá","message":"Mensagem de teste da semana 4."}'
docker compose logs backend | grep -iE "email de contacto|whatsapp"
docker compose down
```

Esperado: `202`, email na caixa de entrada, mensagem no WhatsApp, e as duas linhas de log. **Se as credenciais ainda não existirem**, confirmar em vez disso que a resposta é `202`, que a mensagem fica na base de dados, e que aparecem os dois avisos de "não configurado" — o caminho de degradação também tem de ser verificado, não assumido.

- [ ] **Passo 7: Commit**

```bash
git add backend/src/main/java/com/cardosos/notification backend/src/main/resources/application.yml .env.example
git commit -m "feat: notificacao de contacto por email e WhatsApp"
```

---

### Tarefa 7: Endpoints de administração

**Ficheiros:**
- Criar: `backend/src/main/java/com/cardosos/portfolio/web/AdminPortfolioController.java`
- Criar: `backend/src/main/java/com/cardosos/portfolio/web/dto/ProjectEditRequest.java`
- Modificar: `backend/src/main/java/com/cardosos/portfolio/domain/Project.java`
- Criar: `backend/src/test/java/com/cardosos/portfolio/web/AdminPortfolioControllerTest.java`

**Interfaces:**
- Consome: `ProjectRepository` (Semana 2), proteção de `/api/v1/admin/**` (Tarefa 3).
- Produz: `GET /api/v1/admin/projects`, `PATCH /api/v1/admin/projects/{slug}`. Consumidos pela Tarefa 9.

- [ ] **Passo 1: Método editorial no `Project`**

Em `Project.java`, o `markFeatured(boolean)` já existe da Semana 2. Acrescentar ao lado dele:

```java
    /** Campos editoriais — nunca tocados pela sincronização (§644). */
    public void applyEditorial(Boolean featured, Integer sortOrder, String descriptionPt) {
        if (featured != null) {
            this.featured = featured;
        }
        if (sortOrder != null) {
            this.sortOrder = sortOrder;
        }
        if (descriptionPt != null) {
            this.descriptionPt = descriptionPt.isBlank() ? null : descriptionPt;
        }
    }
```

- [ ] **Passo 2: DTO**

`backend/src/main/java/com/cardosos/portfolio/web/dto/ProjectEditRequest.java`:

```java
package com.cardosos.portfolio.web.dto;

import jakarta.validation.constraints.Size;

/** Campos a null ficam por alterar — é um PATCH, não um PUT. */
public record ProjectEditRequest(
        Boolean featured,
        Integer sortOrder,
        @Size(max = 2000) String descriptionPt) {
}
```

- [ ] **Passo 3: Controlador**

`backend/src/main/java/com/cardosos/portfolio/web/AdminPortfolioController.java`:

```java
package com.cardosos.portfolio.web;

import com.cardosos.portfolio.domain.Project;
import com.cardosos.portfolio.domain.ProjectRepository;
import com.cardosos.portfolio.web.dto.ProjectEditRequest;
import com.cardosos.portfolio.web.dto.ProjectSummaryDto;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/api/v1/admin")
class AdminPortfolioController {

    private final ProjectRepository projects;

    AdminPortfolioController(ProjectRepository projects) {
        this.projects = projects;
    }

    /** Inclui os escondidos, ao contrário do endpoint público. */
    @GetMapping("/projects")
    @Transactional(readOnly = true)
    List<ProjectSummaryDto> list() {
        return projects.findAll().stream().map(ProjectSummaryDto::from).toList();
    }

    @PatchMapping("/projects/{slug}")
    @Transactional
    ProjectSummaryDto edit(@PathVariable String slug, @Valid @RequestBody ProjectEditRequest request) {
        Project project = projects.findBySlugAndHiddenFalse(slug)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Projeto não encontrado: " + slug));
        project.applyEditorial(request.featured(), request.sortOrder(), request.descriptionPt());
        return ProjectSummaryDto.from(project);
    }
}
```

`@Transactional` nos dois, pela mesma razão do `ProjectController` (a coleção `languageBytes` é lazy e o `open-in-view` está desligado — ver o fix de 2026-08-15).

- [ ] **Passo 4: Teste de autorização**

`backend/src/test/java/com/cardosos/portfolio/web/AdminPortfolioControllerTest.java`:

```java
package com.cardosos.portfolio.web;

import com.cardosos.portfolio.domain.ProjectRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(AdminPortfolioController.class)
class AdminPortfolioControllerTest {

    @Autowired
    MockMvc mockMvc;

    @MockitoBean
    ProjectRepository projects;

    @MockitoBean
    JwtDecoder jwtDecoder;

    @Test
    void rejectsRequestWithoutToken() throws Exception {
        mockMvc.perform(get("/api/v1/admin/projects"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void allowsRequestWithAdminRole() throws Exception {
        mockMvc.perform(get("/api/v1/admin/projects")
                        .with(jwt().authorities(() -> "ROLE_ADMIN")))
                .andExpect(status().isOk());
    }
}
```

- [ ] **Passo 5: Correr**

```bash
cd backend
./mvnw test
```

Esperado: `BUILD SUCCESS`.

- [ ] **Passo 6: Verificar a sério**

```bash
docker compose up --build -d
TOKEN=$(curl -s -X POST http://localhost:8080/api/v1/auth/login -H "Content-Type: application/json" \
  -d '{"email":"david@exemplo.pt","password":"<a password>"}' | node -e "console.log(JSON.parse(require('fs').readFileSync(0)).accessToken)")

curl -s -o /dev/null -w "sem token: %{http_code}\n" http://localhost:8080/api/v1/admin/projects
curl -s -o /dev/null -w "com token: %{http_code}\n" -H "Authorization: Bearer $TOKEN" http://localhost:8080/api/v1/admin/projects

curl -s -X PATCH http://localhost:8080/api/v1/admin/projects/cardosos \
  -H "Authorization: Bearer $TOKEN" -H "Content-Type: application/json" \
  -d '{"featured":true}'

curl -s "http://localhost:8080/api/v1/projects?featured=true" | grep -c cardosos
docker compose down
```

Esperado: `401` sem token, `200` com token, e o projeto a aparecer na lista de destacados a seguir ao PATCH. **É este o critério da semana** ("destaque de projeto funciona no admin") — não passar à Tarefa 8 sem isto verde.

- [ ] **Passo 7: Commit**

```bash
git add backend/src/main/java/com/cardosos/portfolio backend/src/test/java/com/cardosos/portfolio
git commit -m "feat: endpoints de administracao para destacar e editar projetos"
```

---

### Tarefa 8: Front-end — formulário de contacto

**Ficheiros:**
- Criar: `frontend/src/app/api/proxy/contact/route.ts`
- Criar: `frontend/src/components/contact/ContactForm.tsx`
- Criar: `frontend/src/app/contacto/page.tsx`
- Modificar: `frontend/src/lib/i18n/dictionary.ts`

**Interfaces:**
- Consome: `POST /api/v1/contact` (Tarefa 5), `useLocale()` (redesign), `PageHeader` (redesign).

- [ ] **Passo 1: Strings**

Acrescentar a `DICTIONARY.pt` (e o equivalente em `en`):

```ts
    contact: {
      label: "CONTACTO",
      lead: "Escreve e respondo. As mensagens vão direitas ao meu email.",
      name: "Nome",
      email: "Email",
      subject: "Assunto",
      message: "Mensagem",
      send: "Enviar",
      sending: "A enviar…",
      ok: "Mensagem enviada. Obrigado — respondo assim que puder.",
      error: "Não foi possível enviar. Tenta outra vez, ou fala comigo pelo LinkedIn.",
      tooMany: "Já enviaste várias mensagens. Espera um pouco antes de tentar de novo.",
    },
```

Em `en`: `label: "CONTACT"`, `lead: "Write and I'll reply. Messages go straight to my inbox."`, `name: "Name"`, `email: "Email"`, `subject: "Subject"`, `message: "Message"`, `send: "Send"`, `sending: "Sending…"`, `ok: "Message sent. Thanks — I'll reply as soon as I can."`, `error: "Could not send. Try again, or reach me on LinkedIn."`, `tooMany: "You've sent several messages already. Please wait a bit before trying again."`.

Acrescentar `["Contacto", "/contacto"]` à coluna "Páginas" do `sitemap` (e `["Contact", "/contacto"]` em `en`).

- [ ] **Passo 2: Rota de proxy**

`frontend/src/app/api/proxy/contact/route.ts`:

```ts
const API_URL = process.env.INTERNAL_API_URL ?? "http://localhost:8080/api/v1";

// O browser não pode conhecer o endereço interno do Spring — mesma razão da rota
// de system-status (Semana 3). Reencaminha e devolve o estado tal como veio, para
// o formulário poder distinguir 429 de 500.
export async function POST(request: Request) {
  const body = await request.text();

  try {
    const res = await fetch(`${API_URL}/contact`, {
      method: "POST",
      headers: {
        "Content-Type": "application/json",
        // Preserva o IP de quem submeteu para o rate limiting do back-end não
        // ver todos os pedidos como vindos do servidor Next.
        "X-Forwarded-For": request.headers.get("x-forwarded-for") ?? "",
        "User-Agent": request.headers.get("user-agent") ?? "",
      },
      body,
    });
    return new Response(null, { status: res.status });
  } catch {
    return new Response(null, { status: 502 });
  }
}
```

- [ ] **Passo 3: Formulário**

`frontend/src/components/contact/ContactForm.tsx`:

```tsx
"use client";

import { useState } from "react";
import { useLocale } from "@/lib/i18n/LocaleProvider";

type State = "idle" | "sending" | "ok" | "error" | "tooMany";

export function ContactForm() {
  const { t } = useLocale();
  const [state, setState] = useState<State>("idle");

  async function onSubmit(event: React.FormEvent<HTMLFormElement>) {
    event.preventDefault();
    const form = event.currentTarget;
    const data = Object.fromEntries(new FormData(form));
    setState("sending");

    try {
      const res = await fetch("/api/proxy/contact", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify(data),
      });
      if (res.status === 429) {
        setState("tooMany");
        return;
      }
      if (!res.ok) {
        setState("error");
        return;
      }
      setState("ok");
      form.reset();
    } catch {
      setState("error");
    }
  }

  const field =
    "w-full rounded-[9px] border border-hairline-strong bg-surface px-3 py-2.5 font-body text-[14px] text-ink outline-none focus-visible:border-accent";
  const label = "mb-1.5 block font-mono text-mono-label uppercase text-ink-faint";

  return (
    <form onSubmit={onSubmit} className="max-w-[560px]">
      <div className="mb-4">
        <label className={label} htmlFor="name">{t.contact.name}</label>
        <input id="name" name="name" required maxLength={120} className={field} />
      </div>

      <div className="mb-4">
        <label className={label} htmlFor="email">{t.contact.email}</label>
        <input id="email" name="email" type="email" required maxLength={255} className={field} />
      </div>

      <div className="mb-4">
        <label className={label} htmlFor="subject">{t.contact.subject}</label>
        <input id="subject" name="subject" maxLength={200} className={field} />
      </div>

      <div className="mb-5">
        <label className={label} htmlFor="message">{t.contact.message}</label>
        <textarea id="message" name="message" required maxLength={5000} rows={6} className={field} />
      </div>

      {/* Honeypot: escondido para humanos, visível para bots. aria-hidden + tabIndex
          para que leitores de ecrã e navegação por teclado o ignorem por completo. */}
      <div aria-hidden="true" className="absolute left-[-9999px] h-0 w-0 overflow-hidden">
        <label htmlFor="website">Website</label>
        <input id="website" name="website" tabIndex={-1} autoComplete="off" />
      </div>

      <button
        type="submit"
        disabled={state === "sending"}
        className="rounded-pill bg-ink px-[26px] py-3.5 font-body text-[14px] font-medium text-paper hover:bg-accent disabled:opacity-50"
      >
        {state === "sending" ? t.contact.sending : t.contact.send}
      </button>

      <p role="status" aria-live="polite" className="mt-4 font-body text-[14px]">
        {state === "ok" && <span className="text-live">{t.contact.ok}</span>}
        {state === "error" && <span className="text-fault">{t.contact.error}</span>}
        {state === "tooMany" && <span className="text-stale">{t.contact.tooMany}</span>}
      </p>
    </form>
  );
}
```

- [ ] **Passo 4: Página**

`frontend/src/app/contacto/page.tsx`:

```tsx
import { ContactPageContent } from "@/components/contact/ContactPageContent";

export const metadata = { title: "Contacto — David Cardoso" };

export default function ContactPage() {
  return <ContactPageContent />;
}
```

`frontend/src/components/contact/ContactPageContent.tsx`:

```tsx
"use client";

import { useLocale } from "@/lib/i18n/LocaleProvider";
import { PageHeader } from "@/components/layout/PageHeader";
import { ContactForm } from "./ContactForm";

export function ContactPageContent() {
  const { t } = useLocale();

  return (
    <div className="mx-auto max-w-[1120px] px-[clamp(20px,3.4vw,56px)] py-14">
      <PageHeader label={t.contact.label} lead={t.contact.lead} />
      <ContactForm />
    </div>
  );
}
```

- [ ] **Passo 5: Verificar no browser**

```bash
cd backend && docker compose up --build -d
```

`preview_start name:"frontend-dev"`, abrir `http://localhost:3000/contacto`. Submeter o formulário com dados válidos e confirmar a mensagem de sucesso. Depois:

```bash
docker exec cardosos-postgres-1 psql -U cardosos -d cardosos -c "SELECT name, email, subject FROM contact_message ORDER BY submitted_at DESC LIMIT 3;"
```

Esperado: a linha submetida. Submeter mais 3 vezes seguidas e confirmar que a quarta mostra a mensagem de "demasiadas mensagens" (limite de 3/hora).

Confirmar também o honeypot pelo browser:

```js
document.querySelector('input[name=website]').value = 'http://spam.example';
```

Submeter a seguir: a UI mostra sucesso, mas a linha **não** aparece na base de dados.

- [ ] **Passo 6: Commit**

```bash
git add frontend/src/app/contacto frontend/src/app/api/proxy/contact frontend/src/components/contact frontend/src/lib/i18n/dictionary.ts
git commit -m "feat: pagina e formulario de contacto"
```

---

### Tarefa 9: Front-end — painel de administração mínimo

**Ficheiros:**
- Criar: `frontend/src/app/api/proxy/admin/[...path]/route.ts`
- Criar: `frontend/src/components/admin/LoginForm.tsx`
- Criar: `frontend/src/components/admin/AdminPanel.tsx`
- Criar: `frontend/src/app/admin/page.tsx`

**Interfaces:**
- Consome: `POST /api/v1/auth/login`, `GET`/`PATCH /api/v1/admin/projects` (Tarefas 3 e 7).

- [ ] **Passo 1: Proxy autenticado**

`frontend/src/app/api/proxy/admin/[...path]/route.ts`:

```ts
const API_URL = process.env.INTERNAL_API_URL ?? "http://localhost:8080/api/v1";

// Reencaminha para o back-end preservando o Authorization. O token vive no browser
// (sessionStorage) e é enviado a cada pedido — nunca é guardado no servidor Next.
async function forward(request: Request, path: string[], method: string) {
  const auth = request.headers.get("authorization");
  const body = method === "GET" ? undefined : await request.text();

  try {
    const res = await fetch(`${API_URL}/admin/${path.join("/")}`, {
      method,
      headers: {
        "Content-Type": "application/json",
        ...(auth ? { Authorization: auth } : {}),
      },
      body,
      cache: "no-store",
    });
    const text = await res.text();
    return new Response(text || null, {
      status: res.status,
      headers: { "Content-Type": "application/json" },
    });
  } catch {
    return new Response(JSON.stringify({ error: "back-end inacessível" }), { status: 502 });
  }
}

export async function GET(request: Request, { params }: { params: Promise<{ path: string[] }> }) {
  return forward(request, (await params).path, "GET");
}

export async function PATCH(request: Request, { params }: { params: Promise<{ path: string[] }> }) {
  return forward(request, (await params).path, "PATCH");
}
```

Falta o proxy de login, que não está sob `/admin`. Criar também `frontend/src/app/api/proxy/login/route.ts`:

```ts
const API_URL = process.env.INTERNAL_API_URL ?? "http://localhost:8080/api/v1";

export async function POST(request: Request) {
  const body = await request.text();
  try {
    const res = await fetch(`${API_URL}/auth/login`, {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body,
      cache: "no-store",
    });
    return new Response(await res.text(), {
      status: res.status,
      headers: { "Content-Type": "application/json" },
    });
  } catch {
    return new Response(JSON.stringify({ error: "back-end inacessível" }), { status: 502 });
  }
}
```

- [ ] **Passo 2: Formulário de login**

`frontend/src/components/admin/LoginForm.tsx`:

```tsx
"use client";

import { useState } from "react";

export function LoginForm({ onToken }: { onToken: (token: string) => void }) {
  const [error, setError] = useState(false);
  const [busy, setBusy] = useState(false);

  async function onSubmit(event: React.FormEvent<HTMLFormElement>) {
    event.preventDefault();
    const data = Object.fromEntries(new FormData(event.currentTarget));
    setBusy(true);
    setError(false);

    try {
      const res = await fetch("/api/proxy/login", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify(data),
      });
      if (!res.ok) {
        setError(true);
        return;
      }
      const { accessToken } = await res.json();
      sessionStorage.setItem("cardosos-admin-token", accessToken);
      onToken(accessToken);
    } catch {
      setError(true);
    } finally {
      setBusy(false);
    }
  }

  const field =
    "w-full rounded-[9px] border border-hairline-strong bg-surface px-3 py-2.5 font-body text-[14px] text-ink outline-none focus-visible:border-accent";

  return (
    <form onSubmit={onSubmit} className="max-w-[360px]">
      <div className="mb-4">
        <label className="mb-1.5 block font-mono text-mono-label uppercase text-ink-faint" htmlFor="email">Email</label>
        <input id="email" name="email" type="email" required className={field} />
      </div>
      <div className="mb-5">
        <label className="mb-1.5 block font-mono text-mono-label uppercase text-ink-faint" htmlFor="password">Password</label>
        <input id="password" name="password" type="password" required className={field} />
      </div>
      <button
        type="submit"
        disabled={busy}
        className="rounded-pill bg-ink px-[26px] py-3 font-body text-[14px] font-medium text-paper hover:bg-accent disabled:opacity-50"
      >
        {busy ? "A entrar…" : "Entrar"}
      </button>
      {error && <p role="alert" className="mt-4 font-body text-[14px] text-fault">Credenciais inválidas.</p>}
    </form>
  );
}
```

- [ ] **Passo 3: Painel**

`frontend/src/components/admin/AdminPanel.tsx`:

```tsx
"use client";

import { useCallback, useEffect, useState } from "react";
import type { ProjectSummary } from "@/lib/api/types";
import { LoginForm } from "./LoginForm";

export function AdminPanel() {
  const [token, setToken] = useState<string | null>(null);
  const [projects, setProjects] = useState<ProjectSummary[]>([]);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    setToken(sessionStorage.getItem("cardosos-admin-token"));
  }, []);

  const load = useCallback(async (bearer: string) => {
    const res = await fetch("/api/proxy/admin/projects", {
      headers: { Authorization: `Bearer ${bearer}` },
    });
    if (res.status === 401) {
      sessionStorage.removeItem("cardosos-admin-token");
      setToken(null);
      return;
    }
    if (!res.ok) {
      setError("Não foi possível carregar os projetos.");
      return;
    }
    setProjects(await res.json());
  }, []);

  useEffect(() => {
    if (token) load(token);
  }, [token, load]);

  async function toggleFeatured(project: ProjectSummary) {
    if (!token) return;
    const res = await fetch(`/api/proxy/admin/projects/${project.slug}`, {
      method: "PATCH",
      headers: { "Content-Type": "application/json", Authorization: `Bearer ${token}` },
      body: JSON.stringify({ featured: !project.featured }),
    });
    if (!res.ok) {
      setError("Não foi possível guardar a alteração.");
      return;
    }
    setError(null);
    load(token);
  }

  if (!token) {
    return <LoginForm onToken={setToken} />;
  }

  return (
    <div>
      {error && <p role="alert" className="mb-4 font-body text-[14px] text-fault">{error}</p>}

      <ul className="flex flex-col">
        {projects.map((project) => (
          <li
            key={project.slug}
            className="flex flex-wrap items-center justify-between gap-4 border-t border-hairline py-4"
          >
            <div>
              <p className="font-display text-[17px] font-semibold">{project.name}</p>
              <p className="font-mono text-mono-data text-ink-faint">
                ★ {project.stars} · {project.primaryLanguage ?? "—"}
              </p>
            </div>
            <button
              type="button"
              onClick={() => toggleFeatured(project)}
              aria-pressed={project.featured}
              className={`rounded-pill border px-4 py-2 font-body text-[13px] font-medium ${
                project.featured
                  ? "border-ink bg-ink text-paper"
                  : "border-hairline-strong bg-transparent text-ink"
              }`}
            >
              {project.featured ? "Destacado" : "Destacar"}
            </button>
          </li>
        ))}
      </ul>
      <div className="border-t border-hairline" />
    </div>
  );
}
```

- [ ] **Passo 4: Página**

`frontend/src/app/admin/page.tsx`:

```tsx
import { AdminPanel } from "@/components/admin/AdminPanel";

export const metadata = { title: "Admin — David Cardoso", robots: { index: false, follow: false } };

export default function AdminPage() {
  return (
    <div className="mx-auto max-w-[1120px] px-[clamp(20px,3.4vw,56px)] py-14">
      <h1 className="mb-8 font-display text-section">
        <span className="text-ink-ghost">/</span>ADMIN
      </h1>
      <AdminPanel />
    </div>
  );
}
```

`robots: { index: false }` para o painel não aparecer no Google.

- [ ] **Passo 5: Verificar no browser**

Com back-end e front-end a correr, abrir `http://localhost:3000/admin`:

1. Sem sessão: aparece o formulário de login. Credenciais erradas → "Credenciais inválidas."
2. Credenciais certas → lista de projetos.
3. Clicar em "Destacar" num projeto → o botão passa a "Destacado".
4. Abrir `http://localhost:3000` e confirmar que esse projeto aparece agora na secção de destaques da landing (pode ser preciso esperar a revalidação de 5 min ou reiniciar o `preview`).
5. Recarregar `/admin` com `F5` e confirmar que a sessão se mantém (token em `sessionStorage`).

- [ ] **Passo 6: Commit**

```bash
git add frontend/src/app/admin frontend/src/app/api/proxy frontend/src/components/admin
git commit -m "feat: painel de administracao minimo com login"
```

---

### Tarefa 10: Verificação ponta a ponta e fecho da semana

**Ficheiros:**
- Modificar: `README.md`
- Modificar: `docs/superpowers/plans/2026-08-15-semana-4-auth-contactos.md` (secção Progresso)

- [ ] **Passo 1: Suite completa**

```bash
cd backend && ./mvnw test
cd ../frontend && npx tsc --noEmit && npm run build
```

Esperado: `BUILD SUCCESS` e build do Next sem erros. O build tem de passar **também com o back-end desligado** (fix de 2026-08-15) — confirmar com `docker compose stop backend` antes de correr.

- [ ] **Passo 2: Percurso completo, com tudo a correr**

```bash
docker compose up --build -d
```

Com o front-end em `preview_start`:

1. Abrir `/contacto`, submeter uma mensagem real.
2. Confirmar na base de dados que ficou guardada.
3. Confirmar que o email chegou (ou o aviso de "não configurado" no log, se ainda sem chaves).
4. Confirmar que o WhatsApp chegou (idem).
5. Entrar em `/admin`, destacar um projeto, confirmar na landing.
6. Confirmar que `/api/v1/admin/projects` sem token dá `401`.

**É este o critério de conclusão da semana** (§12): "Mensagem submetida chega ao email e ao Telegram; destaque de projeto funciona no admin" — cumprido na parte do email e do admin. A parte do segundo canal fica por cumprir, com a razão documentada nos Desvios: é um requisito "Should" travado por uma restrição da conta Meta, não uma omissão.

- [ ] **Passo 3: Verificação de acessibilidade do formulário**

Navegar o formulário de contacto só com teclado: todos os campos alcançáveis por `Tab` pela ordem visual, o honeypot **nunca** recebe foco (tem `tabIndex={-1}`), e a mensagem de resultado é anunciada (`role="status"` + `aria-live="polite"`).

Correr o Lighthouse a `/contacto` e confirmar Accessibility ≥ 90.

- [ ] **Passo 4: Atualizar o README**

```markdown
- [x] Semana 4 — Auth + contactos (JWT, painel admin, formulário com honeypot e rate limiting, email via Resend, WhatsApp)
```

Acrescentar às notas de ambiente:

```markdown
- Variáveis novas na Semana 4: `JWT_SECRET` (gerar com `openssl rand -base64 32`), `ADMIN_EMAIL`, `ADMIN_PASSWORD`, `RESEND_API_KEY`, `CONTACT_FROM_EMAIL`, `CONTACT_TO_EMAIL`, `WHATSAPP_ACCESS_TOKEN`, `WHATSAPP_PHONE_NUMBER_ID`, `WHATSAPP_TO`. Sem elas a aplicação arranca à mesma, mas não há administrador criado nem notificações enviadas.
- SPF/DKIM/DMARC ficam por configurar até `cardosos.dev` estar registado — sem domínio, o Resend só envia para o email da própria conta.
```

- [ ] **Passo 5: Commit, merge e tag**

```bash
git add README.md docs/superpowers/plans/2026-08-15-semana-4-auth-contactos.md
git commit -m "chore: fecha Semana 4 — auth e contactos verificados"

git checkout main
git merge --no-ff Developing -m "merge: Semana 4 — auth e contactos"
git tag -a v0.4.0 -m "Semana 4: JWT, painel admin, formulario de contacto, notificacoes"
git push origin main --follow-tags
git checkout Developing
git merge main
git push origin Developing
```

---

## Auto-revisão

**Cobertura da spec (Documento Técnico §12, Semana 4):**
- JWT → Tarefas 2 e 3. ✓
- Painel admin mínimo → Tarefas 7 e 9. ✓
- Formulário de contacto → Tarefas 4, 5, 8. ✓
- Resend → Tarefa 6. ✓ Verificado com envio real, e o caminho degradado (sem chave) também.
- SPF/DKIM/DMARC → **fora de âmbito**, sem domínio registado. Documentado no topo e no README, não é corte silencioso.
- Telegram/WhatsApp → **fora de âmbito**, ver Desvios ao Documento Técnico. É "Should"; o "Must" (email) está entregue.
- Rate limiting → Tarefa 5. ✓
- Honeypot → Tarefas 5 e 8, com teste automático (§743). ✓
- Critério "mensagem chega ao email e ao WhatsApp; destaque funciona no admin" → Tarefa 10, Passo 2. ✓

**Requisitos funcionais tocados:** RF-02 (destacar via admin) ✓, RF-04 (formulário com email e persistência) ✓, RF-05 (notificação em tempo real) ✓, RF-07 (painel autenticado com JWT) ✓.

**Placeholders:** nenhum. Todos os passos têm o código completo. As credenciais externas são valores que só o David pode obter, e cada uma tem instruções de onde a ir buscar.

**Consistência de tipos:** `TokenResponse { accessToken, refreshToken, expiresIn }` é produzido na Tarefa 3 e consumido tal e qual nas Tarefas 9 (`LoginForm`) e 10. `ContactSubmittedEvent` tem a mesma assinatura na Tarefa 4 (definição) e na Tarefa 6 (listener). `ProjectSummary` do front-end já tem `featured: boolean` desde a Semana 3, que é o que a Tarefa 9 usa.

**Risco resolvido:** o `SecurityConfig` foi criado em `auth.internal` (e não em `shared`, como o primeiro rascunho previa) precisamente para não violar a fronteira de módulos. Confirmado com `ModularityTests` verde.

---

## Entrega e próximos passos

Plano completo e guardado em `docs/superpowers/plans/2026-08-15-semana-4-auth-contactos.md`.

Execução inline, tarefa a tarefa, como nas Semanas 1 a 3 — as dependências de sequência são fortes (auth → contacto → notificações → admin → front-end).

**Antes de começar, o David precisa de:** gerar o `JWT_SECRET`, escolher email e password de administrador. Para a Tarefa 6 ficar verificável a sério: conta no Resend com API key, e app do WhatsApp Cloud API na Meta com o template `contacto_novo` aprovado. As Tarefas 1 a 5 e 7 a 9 não dependem de nada disso.
