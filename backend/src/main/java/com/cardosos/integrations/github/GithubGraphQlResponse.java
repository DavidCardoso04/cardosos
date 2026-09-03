package com.cardosos.integrations.github;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.List;

/**
 * O GraphQL responde 200 mesmo quando a consulta falha: o erro vem em `errors` e o `data`
 * vem a null ou incompleto. Sem ler `errors`, um token sem permissao dava
 * NullPointerException no meio da cadeia de getters, e o sync_log gravava "null".
 */
@JsonIgnoreProperties(ignoreUnknown = true)
record GithubGraphQlResponse(Data data, List<Error> errors) {

    @JsonIgnoreProperties(ignoreUnknown = true)
    record Data(User user) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    record User(ContributionsCollection contributionsCollection) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    record ContributionsCollection(ContributionCalendarDto contributionCalendar) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    record Error(String message) {
    }

    ContributionCalendarDto calendarioOuFalha() {
        if (errors != null && !errors.isEmpty()) {
            throw new IllegalStateException("GraphQL do GitHub respondeu com erros: "
                    + errors.stream().map(Error::message).toList());
        }
        if (data == null || data.user() == null || data.user().contributionsCollection() == null
                || data.user().contributionsCollection().contributionCalendar() == null) {
            throw new IllegalStateException("GraphQL do GitHub respondeu sem calendario de contribuicoes");
        }
        return data.user().contributionsCollection().contributionCalendar();
    }
}
