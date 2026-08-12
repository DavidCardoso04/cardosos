package com.cardosos.portfolio.web.dto;

import com.cardosos.portfolio.domain.Project;

import java.time.Instant;
import java.util.List;

public record ProjectDetailDto(
        String slug, String name, String description, String primaryLanguage,
        List<LanguageShareDto> languages, int stars, int forks, String repoUrl,
        String homepageUrl, Instant pushedAt, String readmeMarkdown, List<String> topics) {

    public static ProjectDetailDto from(Project project) {
        List<String> topics = project.getTopics() == null || project.getTopics().isBlank()
                ? List.of()
                : List.of(project.getTopics().split(","));
        String description = project.getDescriptionPt() != null ? project.getDescriptionPt() : project.getDescription();
        return new ProjectDetailDto(project.getSlug(), project.getName(), description,
                project.getPrimaryLanguage(), ProjectSummaryDto.languageShares(project.getLanguageBytes()),
                project.getStars(), project.getForks(), project.getRepoUrl(), project.getHomepageUrl(),
                project.getPushedAt(), project.getReadmeMarkdown(), topics);
    }
}
