package com.cardosos.portfolio.web.dto;

import com.cardosos.portfolio.domain.Project;
import com.cardosos.portfolio.domain.ProjectStatus;

import java.time.Instant;

/** O painel ve tudo o que pode editar, mais o que precisa para se orientar. */
public record ProjectAdminDto(
        String slug, String name, String primaryLanguage, int stars, Instant pushedAt,
        boolean featured, boolean hidden, Integer sortOrder, ProjectStatus status,
        String descriptionPt, String descriptionEn, String codeFile, String codeSnippet) {

    public static ProjectAdminDto from(Project p) {
        return new ProjectAdminDto(p.getSlug(), p.getName(), p.getPrimaryLanguage(), p.getStars(),
                p.getPushedAt(), p.isFeatured(), p.isHidden(), p.getSortOrder(), p.getStatus(),
                p.getDescriptionPt(), p.getDescriptionEn(), p.getCodeFile(), p.getCodeSnippet());
    }
}
