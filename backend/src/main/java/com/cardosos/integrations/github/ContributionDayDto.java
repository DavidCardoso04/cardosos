package com.cardosos.integrations.github;

import java.time.LocalDate;

public record ContributionDayDto(LocalDate date, int contributionCount, String color, String weekday) {
}
