package com.cardosos.portfolio.domain;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * A migracao V17 tira o texto do dicionario i18n e po-e na base de dados. Se a semente
 * estiver errada, o site passa a mostrar uma versao ligeiramente diferente da que o David
 * escreveu — e ninguem da por isso.
 */
@Testcontainers
@SpringBootTest
class ProfileRepositoryTest {

    @Container
    @ServiceConnection
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:17-alpine")
            .withDatabaseName("cardosos");

    @Autowired
    ProfileRepository perfis;

    @Test
    void migrationSeedsTheProfile() {
        Profile perfil = perfis.carregar().orElseThrow();

        assertThat(perfil.getRolePt()).isEqualTo("Application Support & Development");
        assertThat(perfil.getBasePt()).isEqualTo("Lisboa, Portugal");
        assertThat(perfil.getBaseEn()).isEqualTo("Lisbon, Portugal");
        assertThat(perfil.getAvailabilityPt()).isEqualTo("Aberto a conversas e propostas");
        assertThat(perfil.getLanguagesPt()).isEqualTo("Português nativo · Inglês C1");
        assertThat(perfil.getBioPt()).contains("Estudante do 3.º ano");
        assertThat(perfil.getBioEn()).contains("Third-year student");
        assertThat(perfil.getGithubUrl()).isEqualTo("https://github.com/DavidCardoso04");
    }

    /**
     * As quebras de paragrafo da biografia sobrevivem a viagem para a base de dados.
     * Sao duas: o terceiro paragrafo passou a ser o campo motivations, para a pagina
     * nao dizer o mesmo duas vezes.
     */
    @Test
    void bioKeepsItsParagraphBreaks() {
        Profile perfil = perfis.carregar().orElseThrow();

        assertThat(perfil.getBioPt().split("\\n\\s*\\n")).hasSize(2);
        assertThat(perfil.getBioEn().split("\\n\\s*\\n")).hasSize(2);
    }

    @Test
    void editLeavesNullFieldsUntouched() {
        Profile perfil = perfis.carregar().orElseThrow();
        String baseAntes = perfil.getBasePt();

        perfil.applyEdit(new ProfileEdit(null, null, null, null, null, null, null, null,
                null, null, "Indisponível até janeiro", null, null, null, null, null, null,
                null, null, null, null, null, null, null, null, null, null,
                null, null, null, null));

        assertThat(perfil.getBasePt()).isEqualTo(baseAntes);
        assertThat(perfil.getAvailabilityPt()).isEqualTo("Indisponível até janeiro");
    }

    /**
     * A identidade sai do codigo e passa a viver aqui. A semente tem de trazer exatamente
     * o que estava escrito nos catorze ficheiros, senao o site muda de nome sozinho.
     */
    @Test
    void migrationSeedsTheIdentity() {
        Profile perfil = perfis.carregar().orElseThrow();

        assertThat(perfil.getOwnerName()).isEqualTo("David Cardoso");
        assertThat(perfil.getSiteName()).isEqualTo("CardosOS");
        assertThat(perfil.getSiteUrl()).isEqualTo("https://cardosos.dev");
        assertThat(perfil.getMetaTitlePt()).isEqualTo("David Cardoso — Suporte e Desenvolvimento Aplicacional");
        assertThat(perfil.getMetaTitleEn()).isEqualTo("David Cardoso — Application Support & Development");
        // Presente e nao vazia, sem prender o build ao texto: a descricao e copy e muda
        // quando se reescreve o site. O que este teste guarda e a identidade acima.
        assertThat(perfil.getMetaDescriptionPt()).isNotBlank();
        assertThat(perfil.getMetaDescriptionEn()).isNotBlank();
    }

    /** Os campos opcionais tem de se poder limpar: o painel envia o perfil inteiro. */
    @Test
    void blankOptionalFieldsClearStoredText() {
        Profile perfil = perfis.carregar().orElseThrow();
        perfil.applyEdit(new ProfileEdit(null, null, null, null, null, null, null, null,
                null, null, null, null, null, null, null, null, null, null, null, null,
                null, null, null, null, null, null, null,
                "Gosto de sistemas que se aguentam.", null, "música", null));

        assertThat(perfil.getMotivationsPt()).isEqualTo("Gosto de sistemas que se aguentam.");
        assertThat(perfil.getBeyondCodePt()).isEqualTo("música");

        perfil.applyEdit(new ProfileEdit(null, null, null, null, null, null, null, null,
                null, null, null, null, null, null, null, null, null, null, null, null,
                null, null, null, null, null, null, null,
                "", null, "", null));

        assertThat(perfil.getMotivationsPt()).isNull();
        assertThat(perfil.getBeyondCodePt()).isNull();
        assertThat(perfil.getRolePt()).isEqualTo("Application Support & Development");
    }
}
