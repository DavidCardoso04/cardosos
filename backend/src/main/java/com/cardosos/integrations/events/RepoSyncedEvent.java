package com.cardosos.integrations.events;

import java.time.Instant;
import java.util.List;
import java.util.Map;

public record RepoSyncedEvent(
        long githubId,
        String slug,
        String name,
        String description,
        String homepageUrl,
        String repoUrl,
        String primaryLanguage,
        int stars,
        int forks,
        Instant pushedAt,
        Instant syncedAt,
        Map<String, Long> languageBytes,
        String readmeMarkdown,
        List<String> topics) {
}
