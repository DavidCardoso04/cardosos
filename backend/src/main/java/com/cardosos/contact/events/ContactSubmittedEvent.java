package com.cardosos.contact.events;

import java.time.Instant;
import java.util.UUID;

public record ContactSubmittedEvent(
        UUID id,
        String name,
        String email,
        String subject,
        String message,
        Instant submittedAt) {
}
