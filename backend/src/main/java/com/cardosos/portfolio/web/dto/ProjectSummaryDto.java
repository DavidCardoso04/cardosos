package com.cardosos.portfolio.web.dto;

import com.cardosos.portfolio.domain.Project;

import java.time.Instant;
import java.util.List;
import java.util.Map;

public record ProjectSummaryDto(
        String slug, String name, String description, String primaryLanguage,
        List<LanguageShareDto> languages, int stars, int forks, String repoUrl,
        String homepageUrl, Instant pushedAt, boolean featured) {

    public static ProjectSummaryDto from(Project project) {
        String description = project.getDescriptionPt() != null ? project.getDescriptionPt() : project.getDescription();
        return new ProjectSummaryDto(project.getSlug(), project.getName(), description,
                project.getPrimaryLanguage(), languageShares(project.getLanguageBytes()),
                project.getStars(), project.getForks(), project.getRepoUrl(), project.getHomepageUrl(),
                project.getPushedAt(), project.isFeatured());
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
