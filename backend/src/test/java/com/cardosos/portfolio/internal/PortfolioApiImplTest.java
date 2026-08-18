package com.cardosos.portfolio.internal;

import com.cardosos.portfolio.PortfolioApi;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * A base de conhecimento e o que o chatbot cita como verdadeiro. Se este teste falhar,
 * o assistente passa a afirmar coisas erradas sobre o percurso do David a quem o ler.
 */
@Testcontainers
@SpringBootTest
class PortfolioApiImplTest {

    @Container
    @ServiceConnection
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:17-alpine")
            .withDatabaseName("cardosos");

    @Autowired
    PortfolioApi portfolioApi;

    @Test
    void includesRealExperienceFromTheDatabase() {
        String kb = portfolioApi.knowledgeBaseAsText();

        assertThat(kb).contains("Haitong Bank");
        assertThat(kb).contains("Infinite Digital");
        assertThat(kb).contains("Universidade Atlântica");
        assertThat(kb).contains("INTERNSHIP");
        assertThat(kb).contains("PERCURSO").contains("STACK").contains("PROJETOS");
    }

    @Test
    void neverEmitsPlaceholderTextForMissingFields() {
        String kb = portfolioApi.knowledgeBaseAsText();

        // A licenciatura nao tem descricao. Nao pode aparecer "null" nem texto inventado.
        assertThat(kb).doesNotContain("null");
        assertThat(kb).doesNotContain("undefined");
    }

    @Test
    void containsNoneOfTheFictionalDataFromTheMockup() {
        String kb = portfolioApi.knowledgeBaseAsText();

        assertThat(kb).doesNotContain("Sistemas Atlântico");
        assertThat(kb).doesNotContain("Norvia");
        assertThat(kb).doesNotContain("Datalis");
    }
}
