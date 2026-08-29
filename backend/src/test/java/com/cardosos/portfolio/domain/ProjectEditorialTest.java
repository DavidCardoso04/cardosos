package com.cardosos.portfolio.domain;

import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * §644 do Documento Técnico: "uma coluna ou é da sincronização ou é editorial, nunca
 * ambas". Se este teste falhar, o que se editar no painel passa a ser desfeito sozinho na
 * sincronização seguinte — e ninguém daria por isso durante horas.
 */
class ProjectEditorialTest {

    private static final ProjectEditorial TUDO = new ProjectEditorial(
            true, false, 3, ProjectStatus.IN_PROGRESS, "Descrição escrita à mão",
            "Handwritten description", "web/Controller.java", "class Controller {}");

    @Test
    void syncDoesNotOverwriteEditorialFields() {
        Project project = new Project(1L, "cardosos");
        project.applyEditorial(TUDO);

        project.applySyncSnapshot("cardosos", "descrição vinda do GitHub", null,
                "https://github.com/DavidCardoso04/cardosos", "TypeScript", 12, 4,
                Instant.parse("2026-08-02T13:45:33Z"), Instant.now(),
                Map.of("TypeScript", 6000L), "# readme", "web,portfolio");

        assertThat(project.isFeatured()).isTrue();
        assertThat(project.getSortOrder()).isEqualTo(3);
        assertThat(project.getStatus()).isEqualTo(ProjectStatus.IN_PROGRESS);
        assertThat(project.getDescriptionPt()).isEqualTo("Descrição escrita à mão");
        assertThat(project.getDescriptionEn()).isEqualTo("Handwritten description");
        assertThat(project.getCodeFile()).isEqualTo("web/Controller.java");
        assertThat(project.getCodeSnippet()).isEqualTo("class Controller {}");

        // e os campos de origem externa foram mesmo atualizados
        assertThat(project.getStars()).isEqualTo(12);
        assertThat(project.getPrimaryLanguage()).isEqualTo("TypeScript");
    }

    @Test
    void editorialPatchLeavesNullFieldsUntouched() {
        Project project = new Project(2L, "outro");
        project.applyEditorial(TUDO);

        project.applyEditorial(new ProjectEditorial(null, null, null, null, null, null, null, null));

        assertThat(project.isFeatured()).isTrue();
        assertThat(project.getSortOrder()).isEqualTo(3);
        assertThat(project.getStatus()).isEqualTo(ProjectStatus.IN_PROGRESS);
        assertThat(project.getDescriptionPt()).isEqualTo("Descrição escrita à mão");
    }

    @Test
    void blankTextClearsTheField() {
        Project project = new Project(3L, "terceiro");
        project.applyEditorial(TUDO);

        project.applyEditorial(new ProjectEditorial(null, null, null, null, "  ", "", "", "   "));

        assertThat(project.getDescriptionPt()).isNull();
        assertThat(project.getDescriptionEn()).isNull();
        assertThat(project.getCodeFile()).isNull();
        assertThat(project.getCodeSnippet()).isNull();
    }

    @Test
    void hiddenIsEditorialToo() {
        Project project = new Project(4L, "quarto");

        project.applyEditorial(new ProjectEditorial(null, true, null, null, null, null, null, null));

        assertThat(project.isHidden()).isTrue();
    }
}
