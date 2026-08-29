package com.cardosos.portfolio.web.dto;

import com.cardosos.portfolio.domain.Experience;
import com.cardosos.portfolio.domain.ExperienceKind;

import java.time.LocalDate;
import java.util.UUID;

/** O painel edita os dois idiomas, portanto ve as duas descricoes. */
public record ExperienceAdminDto(
        UUID id, ExperienceKind kind, String organization, String organizationUrl, String role,
        String location, LocalDate startDate, LocalDate endDate, String descriptionPt,
        String descriptionEn, String technologies, String credentialId, String credentialUrl,
        LocalDate expiresAt, int sortOrder) {

    public static ExperienceAdminDto from(Experience e) {
        return new ExperienceAdminDto(e.getId(), e.getKind(), e.getOrganization(), e.getOrganizationUrl(),
                e.getRole(), e.getLocation(), e.getStartDate(), e.getEndDate(), e.getDescriptionPt(),
                e.getDescriptionEn(), e.getTechnologies(), e.getCredentialId(), e.getCredentialUrl(),
                e.getExpiresAt(), e.getSortOrder());
    }
}
