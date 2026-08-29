package com.cardosos.portfolio.web.dto;

import com.cardosos.portfolio.domain.Experience;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.UUID;

public record ExperienceDto(
        UUID id,
        String kind,
        String organization,
        String organizationUrl,
        String role,
        String location,
        LocalDate startDate,
        LocalDate endDate,
        String description,
        List<String> technologies,
        String credentialId,
        String credentialUrl,
        LocalDate expiresAt,
        boolean current,
        boolean professional,
        int durationMonths) {

    public static ExperienceDto from(Experience e, String locale) {
        return new ExperienceDto(
                e.getId(), e.getKind().name(), e.getOrganization(), e.getOrganizationUrl(),
                e.getRole(), e.getLocation(), e.getStartDate(), e.getEndDate(),
                descriptionFor(e, locale), tecnologias(e), e.getCredentialId(),
                e.getCredentialUrl(), e.getExpiresAt(),
                e.isCurrent(), e.isProfessional(), months(e));
    }

    /** Idioma pedido, depois portugues. Nunca cadeia vazia. */
    static String descriptionFor(Experience e, String locale) {
        if ("en".equalsIgnoreCase(locale) && e.getDescriptionEn() != null && !e.getDescriptionEn().isBlank()) {
            return e.getDescriptionEn();
        }
        return e.getDescriptionPt();
    }

    private static List<String> tecnologias(Experience e) {
        if (e.getTechnologies() == null || e.getTechnologies().isBlank()) {
            return List.of();
        }
        return List.of(e.getTechnologies().split(",")).stream().map(String::trim).filter(s -> !s.isEmpty()).toList();
    }

    /**
     * Contagem inclusiva nos dois extremos: end_date e o primeiro dia do ULTIMO mes
     * trabalhado, logo Mai/2023 a Ago/2023 sao 4 meses, nao 3.
     *
     * Calculado aqui, e nao no front-end, porque a fonte de verdade e quem tem as datas.
     */
    private static int months(Experience e) {
        LocalDate fim = e.getEndDate() == null ? LocalDate.now() : e.getEndDate();
        return (int) ChronoUnit.MONTHS.between(e.getStartDate().withDayOfMonth(1), fim.withDayOfMonth(1)) + 1;
    }
}
