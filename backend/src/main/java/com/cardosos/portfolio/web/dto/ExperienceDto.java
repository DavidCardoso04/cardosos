package com.cardosos.portfolio.web.dto;

import com.cardosos.portfolio.domain.Experience;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public record ExperienceDto(
        String kind,
        String organization,
        String role,
        String location,
        LocalDate startDate,
        LocalDate endDate,
        String description,
        boolean current,
        boolean professional,
        int durationMonths) {

    public static ExperienceDto from(Experience e) {
        return new ExperienceDto(
                e.getKind().name(), e.getOrganization(), e.getRole(), e.getLocation(),
                e.getStartDate(), e.getEndDate(), e.getDescriptionPt(),
                e.isCurrent(), e.isProfessional(), months(e));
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
