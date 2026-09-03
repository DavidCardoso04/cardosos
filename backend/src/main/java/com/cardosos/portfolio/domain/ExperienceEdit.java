package com.cardosos.portfolio.domain;

import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

/**
 * Campo a null fica por alterar — e um PATCH, nao um PUT.
 *
 * Serve tambem de corpo ao POST e ao PATCH do painel. No POST, kind, organization, role e
 * startDate sao obrigatorios — validado no controlador, porque no PATCH os mesmos campos a
 * null querem dizer "nao mexer".
 */
public record ExperienceEdit(
        ExperienceKind kind,
        @Size(max = 160) String organization,
        @Size(max = 400) @Pattern(regexp = ProfileEdit.URL_HTTP, message = ProfileEdit.URL_MENSAGEM) String organizationUrl,
        @Size(max = 160) String role,
        @Size(max = 120) String location,
        LocalDate startDate,
        LocalDate endDate,
        @Size(max = 4000) String descriptionPt,
        @Size(max = 4000) String descriptionEn,
        @Size(max = 300) String technologies,
        @Size(max = 120) String credentialId,
        @Size(max = 400) @Pattern(regexp = ProfileEdit.URL_HTTP, message = ProfileEdit.URL_MENSAGEM) String credentialUrl,
        LocalDate expiresAt,
        Integer sortOrder) {

    /** Os campos que so fazem sentido numa certificacao. */
    public boolean temCamposDeCertificacao() {
        return credentialId != null || credentialUrl != null || expiresAt != null;
    }
}
