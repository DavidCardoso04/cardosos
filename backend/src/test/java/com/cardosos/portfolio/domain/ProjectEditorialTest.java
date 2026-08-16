package com.cardosos.portfolio.domain;

import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * §644 do Documento Técnico: "uma coluna ou é da sincronização ou é editorial, nunca
 * ambas". Se este teste falhar, destacar um projeto no painel admin passa a ser
 * desfeito sozinho na sincronização seguinte — e ninguém daria por isso durante horas.
 */
class ProjectEditorialTest {

    @Test
    void syncDoesNotOverwriteEditorialFields() {
        Project project = new Project(1L, "cardosos");
        project.applyEditorial(true, 3, "Descrição escrita à mão");

        project.applySyncSnapshot("cardosos", "descrição vinda do GitHub", null,
                "https://github.com/DavidCardoso04/cardosos", "TypeScript", 12, 4,
                Instant.parse("2026-08-02T13:45:33Z"), Instant.now(),
                Map.of("TypeScript", 6000L), "# readme", "web,portfolio");

        assertThat(project.isFeatured()).isTrue();
        assertThat(project.getSortOrder()).isEqualTo(3);
        assertThat(project.getDescriptionPt()).isEqualTo("Descrição escrita à mão");

        // e os campos de origem externa foram mesmo atualizados
        assertThat(project.getStars()).isEqualTo(12);
        assertThat(project.getPrimaryLanguage()).isEqualTo("TypeScript");
    }

    @Test
    void editorialPatchLeavesNullFieldsUntouched() {
        Project project = new Project(2L, "outro");
        project.applyEditorial(true, 5, "original");

        project.applyEditorial(null, null, null);

        assertThat(project.isFeatured()).isTrue();
        assertThat(project.getSortOrder()).isEqualTo(5);
        assertThat(project.getDescriptionPt()).isEqualTo("original");
    }
}
