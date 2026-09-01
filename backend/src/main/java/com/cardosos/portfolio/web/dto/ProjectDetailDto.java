package com.cardosos.portfolio.web.dto;

import com.cardosos.portfolio.domain.Project;
import com.cardosos.portfolio.domain.ProjectStatus;

import java.time.Instant;
import java.util.List;

public record ProjectDetailDto(
        String slug, String name, String description, String primaryLanguage,
        List<LanguageShareDto> languages, int stars, int forks, String repoUrl,
        String homepageUrl, Instant pushedAt, String readmeMarkdown, List<String> topics,
        ProjectStatus status, String codeFile, String codeSnippet) {

    public static ProjectDetailDto from(Project project, String locale) {
        List<String> topics = project.getTopics() == null || project.getTopics().isBlank()
                ? List.of()
                : List.of(project.getTopics().split(","));
        return new ProjectDetailDto(project.getSlug(), project.getName(),
                ProjectSummaryDto.descriptionFor(project, locale),
                project.getPrimaryLanguage(), ProjectSummaryDto.languageShares(project.getLanguageBytes()),
                project.getStars(), project.getForks(), project.getRepoUrl(), project.getHomepageUrl(),
                project.getPushedAt(), project.getReadmeMarkdown(), topics,
                project.getStatus(), project.getCodeFile(), project.getCodeSnippet());
    }
}
