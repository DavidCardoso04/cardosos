package com.cardosos.portfolio.domain;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * isCurrent() era endDate == null. Para um emprego esta certo; para uma certificacao sem
 * validade, dava selo "Agora" no site e duracao a contar desde a data de emissao.
 */
class ExperienceKindTest {

    @Test
    void jobWithoutEndDateIsCurrent() {
        Experience emprego = new Experience(ExperienceKind.WORK, "Haitong Bank", "Suporte",
                LocalDate.of(2025, 10, 1));

        assertThat(emprego.isCurrent()).isTrue();
        assertThat(emprego.isProfessional()).isTrue();
    }

    @Test
    void certificationIsNeverCurrent() {
        Experience certificacao = new Experience(ExperienceKind.CERTIFICATION, "Oracle",
                "Java SE 17 Developer", LocalDate.of(2026, 3, 1));

        assertThat(certificacao.isCurrent()).isFalse();
        assertThat(certificacao.isProfessional()).isFalse();
    }

    @Test
    void educationIsNotProfessional() {
        Experience formacao = new Experience(ExperienceKind.EDUCATION, "Universidade Atlântica",
                "Licenciatura", LocalDate.of(2023, 10, 1));

        assertThat(formacao.isProfessional()).isFalse();
        assertThat(formacao.isCurrent()).isTrue();
    }
}
