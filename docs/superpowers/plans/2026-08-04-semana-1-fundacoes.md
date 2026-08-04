# CardosOS — Semana 1: Fundações — Plano de Implementação

> **Para workers agênticos:** SUB-SKILL OBRIGATÓRIA: usar superpowers:subagent-driven-development (recomendado) ou superpowers:executing-plans para implementar este plano tarefa a tarefa. Os passos usam sintaxe de checkbox (`- [ ]`) para acompanhamento.

**Objetivo:** Criar o esqueleto do CardosOS — back-end Spring Modulith com módulos vazios, front-end Next.js mínimo, Postgres com Flyway a funcionar, tudo a correr localmente via Docker Compose.

**Arquitetura:** Monorepo com `backend/` (Spring Boot 4 + Spring Modulith, Maven) e `frontend/` (Next.js App Router). Comunicação por HTTP apenas — o front-end nunca acede à base de dados diretamente. Módulos do back-end (`shared`, `auth`, `portfolio`, `integrations`, `chat`, `contact`, `notification`) existem como pacotes com fronteiras verificadas pelo Spring Modulith, mas ficam vazios esta semana — exceto `integrations`, que ganha um endpoint mínimo `GET /api/v1/system/status` porque é o critério de conclusão da semana.

**Tech Stack:** Java 21, Spring Boot 4.1.0, Spring Modulith 2.1.0, PostgreSQL 17, Flyway, Maven; Next.js (App Router) + TypeScript + Tailwind CSS v4 + shadcn/ui; Docker Compose.

## Nota sobre versões

O Documento Técnico especifica "Spring Boot 3.4+" e "Next.js 15+". A verificação feita nesta sessão (agosto 2026) mostra que o Spring Boot 3.4 está **em fim de vida** e a linha atual suportada é **4.1.0** (Spring Modulith 2.1.0 já assume Spring Boot 4 como baseline). O Next.js está em **16.2.x** como Active LTS, com 15.5.x apenas em manutenção. Ambos os requisitos do documento ("3.4+", "15+") são satisfeitos por estas versões mais recentes, e começar já na linha suportada evita uma migração forçada nas próximas semanas. Este plano usa as versões atuais.

## Nota sobre âmbito de infraestrutura

O critério de "pronto" da Semana 1 no Documento Técnico inclui "VPS provisionada, Caddy com HTTPS" e "`https://cardosos.dev` mostra uma página". Isso implica criar conta na Hetzner, pagar um servidor e comprar/configurar um domínio — ações financeiras e de conta que não posso executar por ti. Este plano entrega tudo o que é código (incluindo o `Caddyfile` e o runbook exato de provisionamento, copiados do Documento Técnico §10), com o critério de conclusão adaptado para o ambiente local. O Tarefa 8 lista os passos manuais que tens de correr tu próprio quando decidires avançar para produção.

## Restrições globais

- Idioma do código: identificadores em inglês, comentários (quando existirem) e texto voltado ao utilizador em português europeu — consistente com os documentos de spec.
- `groupId` Maven: `com.cardosos`. Pacote base: `com.cardosos`.
- Módulos do Spring Modulith são pacotes diretamente abaixo de `com.cardosos`: `shared` (aberto — kernel), `auth`, `portfolio`, `integrations`, `chat`, `contact`, `notification`.
- Convenção de pacotes por módulo: `web/` e `domain/` são a superfície pública; `internal/` é bloqueado a outros módulos pelo Modulith (regra a partir da Semana 2, quando `internal/` começar a ser usado).
- Mensagens de commit: Conventional Commits (`feat:`, `chore:`, `test:`, `fix:`).
- `spring.jpa.open-in-view` desligado desde o início (evita o antipadrão do Open Session In View).
- Toda a tabela futura segue prefixo por módulo (`auth_`, `portfolio_`, etc.) — não há tabelas esta semana, mas a convenção fica registada em `application.yml`/migrações para a Semana 2 seguir.
- Pré-requisito para correr os testes de integração e o Docker Compose: **Docker Desktop tem de estar aberto e o daemon a correr.** Nesta máquina o Docker está instalado (29.6.2) mas o daemon estava parado na verificação inicial — arrancar o Docker Desktop antes das Tarefas 3, 5 e 7.

---

## Estrutura de ficheiros

```
CardosOs/
├── .gitignore
├── .env.example
├── README.md
├── docker-compose.yml
├── Caddyfile                          # só usado no deploy real (Tarefa 8, manual)
├── docs/superpowers/plans/            # este ficheiro
├── backend/
│   ├── pom.xml
│   ├── mvnw, mvnw.cmd, .mvn/          # gerados pelo wrapper plugin (Tarefa 1)
│   ├── Dockerfile
│   ├── .dockerignore
│   └── src/
│       ├── main/java/com/cardosos/
│       │   ├── CardosOsApplication.java
│       │   ├── shared/package-info.java
│       │   ├── auth/package-info.java
│       │   ├── portfolio/package-info.java
│       │   ├── integrations/
│       │   │   ├── package-info.java
│       │   │   └── web/
│       │   │       ├── SystemStatusController.java
│       │   │       └── dto/SourceStatusDto.java, SystemStatusResponse.java
│       │   ├── chat/package-info.java
│       │   ├── contact/package-info.java
│       │   └── notification/package-info.java
│       ├── main/resources/
│       │   ├── application.yml
│       │   └── db/migration/V1__configure_database.sql
│       └── test/java/com/cardosos/
│           ├── ModularityTests.java
│           ├── CardosOsApplicationTests.java
│           └── integrations/web/SystemStatusControllerTest.java
└── frontend/                          # gerado por create-next-app (Tarefa 6)
    └── src/app/page.tsx               # único ficheiro alterado à mão esta semana
```

---

### Tarefa 1: Scaffolding do repositório

**Ficheiros:**
- Criar: `.gitignore`, `.env.example`, `README.md`

**Interfaces:**
- Produz: repositório git inicializado em `C:\Users\david\Desktop\Claude\CardosOs`, convenções documentadas no README para todas as tarefas seguintes.

- [ ] **Passo 1: Inicializar o repositório git**

```bash
cd "C:\Users\david\Desktop\Claude\CardosOs"
git init
```

- [ ] **Passo 2: Criar `.gitignore`**

```gitignore
# backend
backend/target/
backend/.mvn/wrapper/maven-wrapper.jar

# frontend
frontend/node_modules/
frontend/.next/
frontend/out/

# ambiente
.env
*.env.local

# IDE / OS
.idea/
.vscode/
*.iml
.DS_Store
Thumbs.db
```

- [ ] **Passo 3: Criar `.env.example`**

```bash
# base de dados (usado pelo docker-compose.yml local)
DB_USER=cardosos
DB_PASSWORD=cardosos

# mais variáveis chegam nas semanas seguintes — ver Documento Técnico §10.7
```

- [ ] **Passo 4: Criar `README.md`**

```markdown
# CardosOS

Portfólio pessoal auto-alimentado. Ver `CardosOs/CardosOS-Documento-Tecnico.md` e
`CardosOs/CardosOS-Design-Frontend.md` para a especificação completa.

## Estado

- [x] Semana 1 — Fundações (em curso)
- [ ] Semana 2 — GitHub
- [ ] Semana 3 — Front-end de conteúdo
- [ ] Semana 4 — Auth + contactos
- [ ] Semana 5 — Chatbot
- [ ] Semana 6 — Robustez
- [ ] Semana 7 — CI/CD + integrações extra
- [ ] Semana 8 — Acabamento

## Correr localmente

Pré-requisitos: Java 21, Maven, Node 20+, Docker Desktop a correr.

### Back-end

```bash
cd backend
./mvnw spring-boot:run
```

API em `http://localhost:8080`. Estado do sistema em `http://localhost:8080/api/v1/system/status`.

### Front-end

```bash
cd frontend
npm run dev
```

Site em `http://localhost:3000`.

### Stack completa (Docker Compose)

```bash
docker compose up --build
```

Sobe Postgres + back-end. Ver `docker-compose.yml`.
```

- [ ] **Passo 5: Primeiro commit**

```bash
git add .gitignore .env.example README.md CardosOS-Documento-Tecnico.md CardosOS-Design-Frontend.md
git commit -m "chore: scaffolding inicial do repositório"
```

---

### Tarefa 2: Esqueleto Maven do back-end + módulos vazios

**Ficheiros:**
- Criar: `backend/pom.xml`
- Criar: `backend/src/main/java/com/cardosos/CardosOsApplication.java`
- Criar: `backend/src/main/java/com/cardosos/{shared,auth,portfolio,integrations,chat,contact,notification}/package-info.java`
- Criar: `backend/src/main/resources/application.yml`
- Criar: `backend/src/test/java/com/cardosos/ModularityTests.java`

**Interfaces:**
- Produz: `com.cardosos.CardosOsApplication` (classe principal, ponto de arranque Spring Boot), sete pacotes de módulo reconhecidos pelo Spring Modulith.
- Consome: nada (é a base de tudo o resto).

- [ ] **Passo 1: Criar `backend/pom.xml`**

```xml
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 https://maven.apache.org/xsd/maven-4.0.0.xsd">
    <modelVersion>4.0.0</modelVersion>

    <parent>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-parent</artifactId>
        <version>4.1.0</version>
        <relativePath/>
    </parent>

    <groupId>com.cardosos</groupId>
    <artifactId>cardosos-backend</artifactId>
    <version>0.1.0-SNAPSHOT</version>
    <name>cardosos-backend</name>
    <description>CardosOS backend — monolito modular com Spring Modulith</description>

    <properties>
        <java.version>21</java.version>
        <spring-modulith.version>2.1.0</spring-modulith.version>
    </properties>

    <dependencyManagement>
        <dependencies>
            <dependency>
                <groupId>org.springframework.modulith</groupId>
                <artifactId>spring-modulith-bom</artifactId>
                <version>${spring-modulith.version}</version>
                <type>pom</type>
                <scope>import</scope>
            </dependency>
        </dependencies>
    </dependencyManagement>

    <dependencies>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-web</artifactId>
        </dependency>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-data-jpa</artifactId>
        </dependency>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-actuator</artifactId>
        </dependency>
        <dependency>
            <groupId>org.springframework.modulith</groupId>
            <artifactId>spring-modulith-starter-jpa</artifactId>
        </dependency>

        <dependency>
            <groupId>org.flywaydb</groupId>
            <artifactId>flyway-core</artifactId>
        </dependency>
        <dependency>
            <groupId>org.flywaydb</groupId>
            <artifactId>flyway-database-postgresql</artifactId>
        </dependency>
        <dependency>
            <groupId>org.postgresql</groupId>
            <artifactId>postgresql</artifactId>
            <scope>runtime</scope>
        </dependency>

        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-test</artifactId>
            <scope>test</scope>
        </dependency>
        <dependency>
            <groupId>org.springframework.modulith</groupId>
            <artifactId>spring-modulith-starter-test</artifactId>
            <scope>test</scope>
        </dependency>
        <dependency>
            <groupId>org.springframework.modulith</groupId>
            <artifactId>spring-modulith-docs</artifactId>
            <scope>test</scope>
        </dependency>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-testcontainers</artifactId>
            <scope>test</scope>
        </dependency>
        <dependency>
            <groupId>org.testcontainers</groupId>
            <artifactId>testcontainers-junit-jupiter</artifactId>
            <scope>test</scope>
        </dependency>
        <dependency>
            <groupId>org.testcontainers</groupId>
            <artifactId>testcontainers-postgresql</artifactId>
            <scope>test</scope>
        </dependency>
    </dependencies>

    <build>
        <plugins>
            <plugin>
                <groupId>org.springframework.boot</groupId>
                <artifactId>spring-boot-maven-plugin</artifactId>
            </plugin>
        </plugins>
    </build>
</project>
```

Nota (confirmada pelas 5 execuções paralelas desta tarefa): o `testcontainers-bom:2.0.5`, gerido pelo Spring Boot 4.1.0, renomeou os artefactos `org.testcontainers:junit-jupiter` e `org.testcontainers:postgresql` para `testcontainers-junit-jupiter` e `testcontainers-postgresql`. Os `artifactId` acima já refletem o nome atual.

- [ ] **Passo 2: Gerar o Maven Wrapper**

```bash
cd backend
mvn wrapper:wrapper -Dmaven=3.9.9
```

Confirma que `backend/mvnw`, `backend/mvnw.cmd` e `backend/.mvn/` foram criados.

- [ ] **Passo 3: Criar a classe principal**

`backend/src/main/java/com/cardosos/CardosOsApplication.java`:

```java
package com.cardosos;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class CardosOsApplication {

    public static void main(String[] args) {
        SpringApplication.run(CardosOsApplication.class, args);
    }
}
```

- [ ] **Passo 4: Criar os sete módulos como pacotes**

`backend/src/main/java/com/cardosos/shared/package-info.java` (módulo aberto — kernel acessível a todos):

```java
@ApplicationModule(type = ApplicationModule.Type.OPEN)
package com.cardosos.shared;

import org.springframework.modulith.ApplicationModule;
```

`backend/src/main/java/com/cardosos/auth/package-info.java`:

```java
@ApplicationModule(displayName = "Auth")
package com.cardosos.auth;

import org.springframework.modulith.ApplicationModule;
```

`backend/src/main/java/com/cardosos/portfolio/package-info.java`:

```java
@ApplicationModule(displayName = "Portfolio")
package com.cardosos.portfolio;

import org.springframework.modulith.ApplicationModule;
```

`backend/src/main/java/com/cardosos/integrations/package-info.java`:

```java
@ApplicationModule(displayName = "Integrations")
package com.cardosos.integrations;

import org.springframework.modulith.ApplicationModule;
```

`backend/src/main/java/com/cardosos/chat/package-info.java`:

```java
@ApplicationModule(displayName = "Chat")
package com.cardosos.chat;

import org.springframework.modulith.ApplicationModule;
```

`backend/src/main/java/com/cardosos/contact/package-info.java`:

```java
@ApplicationModule(displayName = "Contact")
package com.cardosos.contact;

import org.springframework.modulith.ApplicationModule;
```

`backend/src/main/java/com/cardosos/notification/package-info.java`:

```java
@ApplicationModule(displayName = "Notification")
package com.cardosos.notification;

import org.springframework.modulith.ApplicationModule;
```

- [ ] **Passo 5: Criar `backend/src/main/resources/application.yml`**

```yaml
spring:
  application:
    name: cardosos-backend
  datasource:
    url: jdbc:postgresql://localhost:5432/cardosos
    username: ${DB_USER:cardosos}
    password: ${DB_PASSWORD:cardosos}
  jpa:
    hibernate:
      ddl-auto: validate
    open-in-view: false
  flyway:
    enabled: true
    locations: classpath:db/migration

server:
  port: 8080

management:
  endpoints:
    web:
      exposure:
        include: health,info,modulith
  endpoint:
    health:
      show-details: never
```

Nota: `ddl-auto: validate` desde o início — o schema vem sempre do Flyway, nunca do Hibernate a gerar DDL automaticamente. Não há tabelas esta semana (§ Tarefa 3), portanto o Hibernate não tem entidades para validar ainda; isto fica pronto para quando a Semana 2 trouxer as primeiras `@Entity`.

- [ ] **Passo 6: Escrever `ModularityTests`**

`backend/src/test/java/com/cardosos/ModularityTests.java`:

```java
package com.cardosos;

import org.junit.jupiter.api.Test;
import org.springframework.modulith.core.ApplicationModules;
import org.springframework.modulith.docs.Documenter;

class ModularityTests {

    static final ApplicationModules modules = ApplicationModules.of(CardosOsApplication.class);

    @Test
    void verifiesModularStructure() {
        modules.verify();
    }

    @Test
    void writesDocumentation() {
        new Documenter(modules)
                .writeModulesAsPlantUml()
                .writeIndividualModulesAsPlantUml();
    }
}
```

Este teste não arranca o Spring context — `ApplicationModules.of(...)` faz análise estática do classpath, por isso corre em segundos e não depende de base de dados.

- [ ] **Passo 7: Correr e confirmar**

```bash
cd backend
./mvnw test -Dtest=ModularityTests
```

Esperado: `BUILD SUCCESS`, dois testes a passar. Se `verifiesModularStructure` falhar por causa de um ciclo entre módulos, ainda não deve acontecer — os módulos estão vazios.

- [ ] **Passo 8: Commit**

```bash
git add backend/pom.xml backend/mvnw backend/mvnw.cmd backend/.mvn backend/src
git commit -m "feat: esqueleto Spring Boot + Modulith com sete módulos vazios"
```

---

### Tarefa 3: Flyway + Postgres real via Testcontainers

**Ficheiros:**
- Criar: `backend/src/main/resources/db/migration/V1__configure_database.sql`
- Criar: `backend/src/test/java/com/cardosos/CardosOsApplicationTests.java`

**Interfaces:**
- Consome: `CardosOsApplication` (Tarefa 2).
- Produz: convenção de migrações em `db/migration/V<n>__<descricao>.sql`, que a Semana 2 vai continuar (V2 com as tabelas de `portfolio`/`integrations`).

- [ ] **Passo 1: Escrever o teste de integração (vai falhar — ainda não há migração nenhuma)**

`backend/src/test/java/com/cardosos/CardosOsApplicationTests.java`:

```java
package com.cardosos;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.jdbc.core.JdbcTemplate;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import static org.assertj.core.api.Assertions.assertThat;

@Testcontainers
@SpringBootTest
class CardosOsApplicationTests {

    @Container
    @ServiceConnection
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:17-alpine");

    @Autowired
    JdbcTemplate jdbcTemplate;

    @Test
    void contextLoadsAndFlywayConfiguresUtcTimezone() {
        String timezone = jdbcTemplate.queryForObject("SHOW timezone", String.class);
        assertThat(timezone).isEqualTo("UTC");
    }
}
```

- [ ] **Passo 2: Confirmar Docker Desktop a correr, depois correr o teste (deve falhar)**

```bash
docker ps
cd backend
./mvnw test -Dtest=CardosOsApplicationTests
```

Esperado: `FAIL` — o timezone da sessão Postgres não é `UTC` por omissão (é `UTC` só se o container já vier assim, o que não garantimos ainda), ou o contexto falha a arrancar por falta de migrações. Confirma que falha antes de avançar.

- [ ] **Passo 3: Escrever a migração**

`backend/src/main/resources/db/migration/V1__configure_database.sql`:

```sql
ALTER DATABASE cardosos SET timezone TO 'UTC';
```

Todas as colunas `TIMESTAMPTZ` do schema (Documento Técnico §6.1) assumem UTC de forma consistente — esta migração fixa isso ao nível da base de dados em vez de confiar em cada ligação configurar o timezone corretamente.

- [ ] **Passo 4: Correr o teste de novo (deve passar)**

```bash
cd backend
./mvnw test -Dtest=CardosOsApplicationTests
```

Esperado: `BUILD SUCCESS`.

- [ ] **Passo 5: Commit**

```bash
git add backend/src/main/resources/db/migration backend/src/test/java/com/cardosos/CardosOsApplicationTests.java
git commit -m "feat: primeira migração Flyway e teste de integração com Testcontainers"
```

---

### Tarefa 4: Endpoint `GET /api/v1/system/status`

**Ficheiros:**
- Criar: `backend/src/main/java/com/cardosos/integrations/web/dto/SourceStatusDto.java`
- Criar: `backend/src/main/java/com/cardosos/integrations/web/dto/SystemStatusResponse.java`
- Criar: `backend/src/main/java/com/cardosos/integrations/web/SystemStatusController.java`
- Criar: `backend/src/test/java/com/cardosos/integrations/web/SystemStatusControllerTest.java`

**Interfaces:**
- Consome: nada de outros módulos (dados fixos esta semana).
- Produz: `GET /api/v1/system/status` → `SystemStatusResponse { sources: SourceStatusDto[] }`, com `SourceStatusDto { source, state, syncedAt, summary }`. É o mesmo contrato de `SourceStatus` usado pelo `StatusStrip` no Documento de Design Frontend §4.1 — a Semana 2 substitui os dados fixos por dados reais de `sync_log`, mantendo a mesma forma.

- [ ] **Passo 1: Escrever o teste (vai falhar — endpoint não existe)**

`backend/src/test/java/com/cardosos/integrations/web/SystemStatusControllerTest.java`:

```java
package com.cardosos.integrations.web;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(SystemStatusController.class)
class SystemStatusControllerTest {

    @Autowired
    MockMvc mockMvc;

    @Test
    void returnsStatusForAllKnownSources() throws Exception {
        mockMvc.perform(get("/api/v1/system/status"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.sources", hasSize(4)))
                .andExpect(jsonPath("$.sources[0].source").value("GITHUB"))
                .andExpect(jsonPath("$.sources[0].state").value("fault"));
    }
}
```

- [ ] **Passo 2: Correr o teste (deve falhar)**

```bash
cd backend
./mvnw test -Dtest=SystemStatusControllerTest
```

Esperado: `FAIL` — `SystemStatusController` ainda não existe (erro de compilação).

- [ ] **Passo 3: Criar os DTOs**

`backend/src/main/java/com/cardosos/integrations/web/dto/SourceStatusDto.java`:

```java
package com.cardosos.integrations.web.dto;

import java.time.Instant;

public record SourceStatusDto(String source, String state, Instant syncedAt, String summary) {
}
```

`backend/src/main/java/com/cardosos/integrations/web/dto/SystemStatusResponse.java`:

```java
package com.cardosos.integrations.web.dto;

import java.util.List;

public record SystemStatusResponse(List<SourceStatusDto> sources) {
}
```

- [ ] **Passo 4: Criar o controlador**

`backend/src/main/java/com/cardosos/integrations/web/SystemStatusController.java`:

```java
package com.cardosos.integrations.web;

import com.cardosos.integrations.web.dto.SourceStatusDto;
import com.cardosos.integrations.web.dto.SystemStatusResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class SystemStatusController {

    private static final List<String> KNOWN_SOURCES = List.of("GITHUB", "WAKATIME", "SPOTIFY", "STRAVA");

    @GetMapping("/api/v1/system/status")
    public SystemStatusResponse status() {
        List<SourceStatusDto> sources = KNOWN_SOURCES.stream()
                .map(source -> new SourceStatusDto(source, "fault", null, "ainda sem sincronização"))
                .toList();
        return new SystemStatusResponse(sources);
    }
}
```

O estado `"fault"` é o mais honesto disponível no vocabulário `DataState` do Documento de Design (§5) para "nunca sincronizado" — não existe um estado dedicado para isto na spec, e fingir `"live"` seria falso. A Semana 2 liga isto a `sync_log` e os estados passam a refletir a realidade.

- [ ] **Passo 5: Correr o teste de novo (deve passar)**

```bash
cd backend
./mvnw test -Dtest=SystemStatusControllerTest
```

Esperado: `BUILD SUCCESS`.

- [ ] **Passo 6: Commit**

```bash
git add backend/src/main/java/com/cardosos/integrations backend/src/test/java/com/cardosos/integrations
git commit -m "feat: endpoint GET /api/v1/system/status com estado fixo das quatro fontes"
```

---

### Tarefa 5: Dockerfile do back-end + Docker Compose local

**Ficheiros:**
- Criar: `backend/Dockerfile`
- Criar: `backend/.dockerignore`
- Criar: `docker-compose.yml`

**Interfaces:**
- Consome: `backend/pom.xml`, `backend/mvnw` (Tarefa 2).
- Produz: stack local `postgres` + `backend` orquestrada por Compose, reutilizada e estendida nas Tarefas 6 e 7.

- [ ] **Passo 1: Criar `backend/.dockerignore`**

```
target/
.mvn/wrapper/maven-wrapper.jar
*.md
```

- [ ] **Passo 2: Criar `backend/Dockerfile`**

```dockerfile
# ---- build ----
FROM eclipse-temurin:21-jdk-alpine AS build
WORKDIR /app
COPY .mvn/ .mvn/
COPY mvnw pom.xml ./
RUN ./mvnw dependency:go-offline -B
COPY src/ src/
RUN ./mvnw clean package -DskipTests -B

# ---- extrair camadas ----
FROM eclipse-temurin:21-jre-alpine AS extract
WORKDIR /app
COPY --from=build /app/target/*.jar app.jar
RUN java -Djarmode=layertools -jar app.jar extract

# ---- runtime ----
FROM eclipse-temurin:21-jre-alpine
RUN addgroup -S app && adduser -S app -G app
WORKDIR /app
COPY --from=extract --chown=app:app /app/dependencies/ ./
COPY --from=extract --chown=app:app /app/spring-boot-loader/ ./
COPY --from=extract --chown=app:app /app/snapshot-dependencies/ ./
COPY --from=extract --chown=app:app /app/application/ ./
USER app
EXPOSE 8080
ENTRYPOINT ["java", "org.springframework.boot.loader.launch.JarLauncher"]
```

- [ ] **Passo 3: Criar `docker-compose.yml` na raiz**

```yaml
services:
  postgres:
    image: postgres:17-alpine
    environment:
      POSTGRES_DB: cardosos
      POSTGRES_USER: ${DB_USER:-cardosos}
      POSTGRES_PASSWORD: ${DB_PASSWORD:-cardosos}
    ports:
      - "5432:5432"
    volumes:
      - pgdata:/var/lib/postgresql/data
    healthcheck:
      test: ["CMD-SHELL", "pg_isready -U ${DB_USER:-cardosos} -d cardosos"]
      interval: 5s
      timeout: 5s
      retries: 10
    restart: unless-stopped

  backend:
    build:
      context: ./backend
    environment:
      SPRING_DATASOURCE_URL: jdbc:postgresql://postgres:5432/cardosos
      DB_USER: ${DB_USER:-cardosos}
      DB_PASSWORD: ${DB_PASSWORD:-cardosos}
    depends_on:
      postgres:
        condition: service_healthy
    ports:
      - "8080:8080"
    healthcheck:
      test: ["CMD", "wget", "-qO-", "http://localhost:8080/actuator/health"]
      interval: 10s
      timeout: 5s
      retries: 10
      start_period: 30s
    restart: unless-stopped

volumes:
  pgdata:
```

- [ ] **Passo 4: Subir a stack e verificar**

```bash
docker compose up --build -d
docker compose ps
curl http://localhost:8080/actuator/health
curl http://localhost:8080/api/v1/system/status
```

Esperado: `docker compose ps` mostra os dois serviços `healthy`; o primeiro `curl` devolve `{"status":"UP"}`; o segundo devolve os quatro objetos de fonte.

- [ ] **Passo 5: Parar a stack**

```bash
docker compose down
```

- [ ] **Passo 6: Commit**

```bash
git add backend/Dockerfile backend/.dockerignore docker-compose.yml
git commit -m "feat: Dockerfile do back-end e docker-compose local (postgres + backend)"
```

---

### Tarefa 6: Esqueleto Next.js

**Ficheiros:**
- Criar: `frontend/` (gerado por `create-next-app`)
- Modificar: `frontend/src/app/page.tsx`

**Interfaces:**
- Produz: página em `http://localhost:3000` com heading "CardosOS" e um `Button` do shadcn/ui, provando que o Tailwind v4 e o shadcn estão corretamente ligados. Sem chamadas à API do back-end ainda — isso começa na Semana 2/3.

- [ ] **Passo 1: Gerar o projeto Next.js**

```bash
cd "C:\Users\david\Desktop\Claude\CardosOs"
npx create-next-app@latest frontend --typescript --tailwind --eslint --app --src-dir --import-alias "@/*" --use-npm --yes
```

Se aparecer algum prompt interativo apesar do `--yes`, aceitar os valores por omissão.

- [ ] **Passo 2: Inicializar shadcn/ui**

```bash
cd frontend
npx shadcn@latest init -d
```

`-d` aplica os valores por omissão (estilo New York, cor base Zinc, variáveis CSS) sem perguntar.

- [ ] **Passo 3: Adicionar o componente `Button`**

```bash
npx shadcn@latest add button
```

Confirma que `frontend/src/components/ui/button.tsx` foi criado.

- [ ] **Passo 4: Substituir `frontend/src/app/page.tsx`**

```tsx
import { Button } from "@/components/ui/button";

export default function HomePage() {
  return (
    <main className="flex min-h-screen flex-col items-center justify-center gap-4 p-8">
      <h1 className="text-4xl font-bold">CardosOS</h1>
      <p className="text-muted-foreground">Portfólio auto-alimentado — em construção.</p>
      <Button>Fala comigo</Button>
    </main>
  );
}
```

- [ ] **Passo 5: Build e verificação visual**

```bash
cd frontend
npm run build
npm run lint
npm run dev
```

Com o dev server a correr, abrir `http://localhost:3000` no browser e confirmar visualmente: heading "CardosOS", parágrafo, botão "Fala comigo" com o estilo do shadcn (não HTML sem estilo). Parar o servidor depois (`Ctrl+C`).

- [ ] **Passo 6: Commit**

```bash
cd "C:\Users\david\Desktop\Claude\CardosOs"
git add frontend
git commit -m "feat: esqueleto Next.js com Tailwind v4 e shadcn/ui"
```

---

### Tarefa 7: Verificação final da Semana 1

**Ficheiros:**
- Modificar: `README.md`

**Interfaces:**
- Consome: tudo das Tarefas 1-6.
- Produz: confirmação de que o critério de conclusão local da Semana 1 está cumprido.

- [ ] **Passo 1: Correr a suite completa do back-end**

```bash
cd backend
./mvnw verify
```

Esperado: `BUILD SUCCESS`, incluindo `ModularityTests` e `CardosOsApplicationTests` (Testcontainers — Docker tem de estar a correr).

- [ ] **Passo 2: Confirmar o diagrama de módulos gerado**

```bash
ls target/spring-modulith-docs
```

Esperado: ficheiros `.puml` (um por módulo, mais o geral) — usados no README na Semana 8, referenciar aqui como existente.

- [ ] **Passo 3: Subir a stack completa e validar os dois critérios**

```bash
cd "C:\Users\david\Desktop\Claude\CardosOs"
docker compose up --build -d
curl http://localhost:8080/api/v1/system/status
docker compose down
```

- [ ] **Passo 4: Validar o front-end isoladamente**

```bash
cd frontend
npm run build
```

Esperado: build sem erros.

- [ ] **Passo 5: Atualizar `README.md`**

Marcar a Semana 1 como concluída e adicionar a nota:

```markdown
## Estado

- [x] Semana 1 — Fundações (local — deploy em produção é manual, ver "Deploy" abaixo)
```

- [ ] **Passo 6: Commit**

```bash
git add README.md
git commit -m "chore: fecha Semana 1 — fundações verificadas localmente"
```

---

### Tarefa 8 (manual, fora do plano automatizado): Deploy em produção

Esta tarefa não é executável por um agente — exige criar conta na Hetzner, pagar o servidor e o domínio, e obter acesso SSH. Corre isto tu próprio quando quiseres publicar o site. Os passos exatos já estão no Documento Técnico:

1. **Provisionar a VPS** — Hetzner CX32, Ubuntu 24.04 LTS (Documento Técnico §10.1).
2. **Preparar o servidor** — utilizador não-root, SSH só por chave, firewall UFW, fail2ban, atualizações automáticas (§10.6, comandos prontos a copiar).
3. **Domínio e DNS** — comprar o domínio, apontar para Cloudflare, modo TLS "Full (strict)" (§10.8).
4. **Copiar `Caddyfile` para a VPS** — o ficheiro deste plano já usa `cardosos.dev`; ajustar se o domínio for outro.

`backend/Dockerfile` e o padrão de `docker-compose.yml` desta semana já são a base do `docker-compose.yml` de produção do Documento Técnico §10.2 (que acrescenta `frontend`, `caddy` e `watchtower`) — a Semana 7 (CI/CD) volta a isto para automatizar o deploy via GitHub Actions + GHCR + Watchtower.

Cria agora o `Caddyfile` na raiz do repositório (não faz parte do docker-compose local, só é usado quando fizeres o deploy):

```
cardosos.dev, www.cardosos.dev {
    encode zstd gzip

    header {
        Strict-Transport-Security "max-age=31536000; includeSubDomains; preload"
        X-Content-Type-Options "nosniff"
        Referrer-Policy "strict-origin-when-cross-origin"
        Permissions-Policy "geolocation=(), microphone=(), camera=()"
        -Server
    }

    handle /api/* {
        reverse_proxy backend:8080
    }

    handle /webhooks/* {
        reverse_proxy backend:8080
    }

    handle /actuator/* {
        respond 404
    }

    handle {
        reverse_proxy frontend:3000
    }
}
```

```bash
git add Caddyfile
git commit -m "chore: Caddyfile para deploy futuro (não usado localmente)"
```

---

## Auto-revisão

**Cobertura da spec (âmbito local da Semana 1):**
- Spring Boot + Modulith com módulos vazios → Tarefa 2. ✓
- Postgres em Compose → Tarefa 5. ✓
- Flyway V1 → Tarefa 3. ✓
- Next.js com Tailwind e shadcn → Tarefa 6. ✓
- `/api/v1/system/status` responde → Tarefa 4. ✓
- `modulith:verify` passa → Tarefa 2, Passo 7 e Tarefa 7, Passo 1. ✓
- VPS provisionada, Caddy com HTTPS, `cardosos.dev` no ar → fora do âmbito automatizável, documentado como Tarefa 8 manual com os comandos exatos do Documento Técnico.

**Placeholders:** nenhum "TBD"/"implementar depois" — todos os passos têm código completo.

**Consistência de tipos:** `SourceStatusDto`/`SystemStatusResponse` definidos na Tarefa 4 são os únicos usados no teste da mesma tarefa; nenhuma tarefa seguinte esta semana depende deles com nome diferente.

---

## Entrega e próximos passos

Plano completo e guardado em `docs/superpowers/plans/2026-08-04-semana-1-fundacoes.md`. Duas opções de execução:

**1. Subagent-Driven (recomendado)** — dispatch de um subagente novo por tarefa, revisão entre tarefas, iteração rápida.

**2. Execução Inline** — executar as tarefas nesta sessão com executing-plans, execução em lote com checkpoints.

Qual preferes?
