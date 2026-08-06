package com.cardosos.integrations.github;

record GithubGraphQlResponse(Data data) {

    record Data(User user) {
    }

    record User(ContributionsCollection contributionsCollection) {
    }

    record ContributionsCollection(ContributionCalendarDto contributionCalendar) {
    }
}
