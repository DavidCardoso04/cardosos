package com.cardosos.integrations.github;

import java.util.List;

public record ContributionWeekDto(List<ContributionDayDto> contributionDays) {
}
