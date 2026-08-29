package com.cardosos.portfolio.web.dto;

import com.cardosos.portfolio.domain.ExperienceEdit;
import com.cardosos.portfolio.domain.ExperienceKind;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

/**
 * Serve o POST e o PATCH. No POST, kind, organization, role e startDate sao obrigatorios —
 * validado no controlador, porque no PATCH os mesmos campos a null querem dizer "nao mexer".
 */
public record ExperienceWriteRequest(
        ExperienceKind kind,
        @Size(max = 160) String organization,
        @Size(max = 400) String organizationUrl,
        @Size(max = 160) String role,
        @Size(max = 120) String location,
        LocalDate startDate,
        LocalDate endDate,
        @Size(max = 4000) String descriptionPt,
        @Size(max = 4000) String descriptionEn,
        @Size(max = 300) String technologies,
        @Size(max = 120) String credentialId,
        @Size(max = 400) String credentialUrl,
        LocalDate expiresAt,
        Integer sortOrder) {

    public ExperienceEdit toEdit() {
        return new ExperienceEdit(kind, organization, organizationUrl, role, location, startDate,
                endDate, descriptionPt, descriptionEn, technologies, credentialId, credentialUrl,
                expiresAt, sortOrder);
    }

    /** Os campos que so fazem sentido numa certificacao. */
    public boolean temCamposDeCertificacao() {
        return credentialId != null || credentialUrl != null || expiresAt != null;
    }
}
