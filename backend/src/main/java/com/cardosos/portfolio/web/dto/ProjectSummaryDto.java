package com.cardosos.portfolio.web.dto;

import com.cardosos.portfolio.domain.Project;
import com.cardosos.portfolio.domain.ProjectStatus;

import java.time.Instant;
import java.util.List;
import java.util.Map;

public record ProjectSummaryDto(
        String slug, String name, String description, String primaryLanguage,
        List<LanguageShareDto> languages, int stars, int forks, String repoUrl,
        String homepageUrl, Instant pushedAt, boolean featured,
        ProjectStatus status, String codeFile, String codeSnippet) {

    public static ProjectSummaryDto from(Project project, String locale) {
        return new ProjectSummaryDto(project.getSlug(), project.getName(),
                descriptionFor(project, locale), project.getPrimaryLanguage(),
                languageShares(project.getLanguageBytes()), project.getStars(), project.getForks(),
                project.getRepoUrl(), project.getHomepageUrl(), project.getPushedAt(),
                project.isFeatured(), project.getStatus(), project.getCodeFile(),
                project.getCodeSnippet());
    }

    /**
     * Idioma pedido, depois portugues, depois o que veio do GitHub. Nunca cadeia vazia:
     * um cartao sem descricao e melhor do que um cartao com uma linha em branco.
     */
    static String descriptionFor(Project project, String locale) {
        if ("en".equalsIgnoreCase(locale) && project.getDescriptionEn() != null) {
            return project.getDescriptionEn();
        }
        return project.getDescriptionPt() != null ? project.getDescriptionPt() : project.getDescription();
    }

    static List<LanguageShareDto> languageShares(Map<String, Long> bytes) {
        long total = bytes.values().stream().mapToLong(Long::longValue).sum();
        if (total == 0) {
            return List.of();
        }
        return bytes.entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue().reversed())
                .map(e -> new LanguageShareDto(e.getKey(), Math.round(e.getValue() * 1000.0 / total) / 10.0))
                .toList();
    }
}
