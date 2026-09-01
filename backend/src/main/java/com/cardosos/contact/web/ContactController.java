package com.cardosos.contact.web;

import com.cardosos.contact.domain.ContactMessage;
import com.cardosos.contact.domain.ContactMessageRepository;
import com.cardosos.contact.events.ContactSubmittedEvent;
import com.cardosos.contact.web.dto.ContactRequest;
import com.cardosos.shared.ratelimit.PersistentRateLimiter;
import com.cardosos.shared.web.ClientIp;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.time.Duration;
import java.util.Map;

@RestController
class ContactController {

    private static final Logger log = LoggerFactory.getLogger(ContactController.class);

    /** 3 mensagens por hora e por IP (§437). */
    private static final int MAX_POR_JANELA = 3;
    private static final Duration JANELA = Duration.ofHours(1);

    private final ContactMessageRepository messages;
    private final ApplicationEventPublisher events;
    private final PersistentRateLimiter rateLimiter;
    private final ClientIp clientIp;

    ContactController(ContactMessageRepository messages, ApplicationEventPublisher events,
                      PersistentRateLimiter rateLimiter, ClientIp clientIp) {
        this.messages = messages;
        this.events = events;
        this.rateLimiter = rateLimiter;
        this.clientIp = clientIp;
    }

    @PostMapping("/api/v1/contact")
    @ResponseStatus(HttpStatus.ACCEPTED)
    @Transactional
    Map<String, String> submit(@Valid @RequestBody ContactRequest request, HttpServletRequest http) {
        String ipHash = clientIp.hashedFrom(http);

        if (request.looksLikeBot()) {
            // 202 sem guardar nada: para o bot é indistinguível de sucesso.
            log.info("Submissão de contacto rejeitada pelo honeypot");
            return Map.of("status", "accepted");
        }

        if (!rateLimiter.tryAcquire("contact:" + ipHash, MAX_POR_JANELA, JANELA)) {
            throw new ResponseStatusException(HttpStatus.TOO_MANY_REQUESTS,
                    "Demasiadas mensagens. Tenta daqui a pouco.");
        }

        ContactMessage saved = messages.save(new ContactMessage(
                request.name().trim(),
                request.email().trim(),
                request.subject() == null ? null : request.subject().trim(),
                request.message().trim(),
                ipHash,
                truncate(http.getHeader("User-Agent"))));

        events.publishEvent(new ContactSubmittedEvent(saved.getId(), saved.getName(), saved.getEmail(),
                saved.getSubject(), saved.getMessage(), saved.getSubmittedAt()));

        return Map.of("status", "accepted");
    }

    private static String truncate(String value) {
        if (value == null) return null;
        return value.length() <= 400 ? value : value.substring(0, 400);
    }
}
