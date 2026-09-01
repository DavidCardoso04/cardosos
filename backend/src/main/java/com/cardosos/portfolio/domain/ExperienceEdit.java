package com.cardosos.portfolio.domain;

import java.time.LocalDate;

/** Campo a null fica por alterar — e um PATCH, nao um PUT. */
public record ExperienceEdit(
        ExperienceKind kind,
        String organization,
        String organizationUrl,
        String role,
        String location,
        LocalDate startDate,
        LocalDate endDate,
        String descriptionPt,
        String descriptionEn,
        String technologies,
        String credentialId,
        String credentialUrl,
        LocalDate expiresAt,
        Integer sortOrder) {
}
