package com.cardosos.integrations.github;

import java.util.List;

public record ContributionCalendarDto(int totalContributions, List<ContributionWeekDto> weeks) {
}
