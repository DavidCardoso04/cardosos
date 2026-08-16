package com.cardosos.contact.web;

import com.cardosos.contact.domain.ContactMessage;
import com.cardosos.contact.domain.ContactMessageRepository;
import com.cardosos.contact.events.ContactSubmittedEvent;
import com.cardosos.contact.internal.RateLimiter;
import com.cardosos.contact.web.dto.ContactRequest;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.HexFormat;
import java.util.Map;

@RestController
class ContactController {

    private static final Logger log = LoggerFactory.getLogger(ContactController.class);

    private final ContactMessageRepository messages;
    private final ApplicationEventPublisher events;
    private final RateLimiter rateLimiter;
    private final String ipSalt;

    ContactController(ContactMessageRepository messages, ApplicationEventPublisher events,
                      RateLimiter rateLimiter, @Value("${contact.ip-salt:cardosos-local}") String ipSalt) {
        this.messages = messages;
        this.events = events;
        this.rateLimiter = rateLimiter;
        this.ipSalt = ipSalt;
    }

    @PostMapping("/api/v1/contact")
    @ResponseStatus(HttpStatus.ACCEPTED)
    @Transactional
    Map<String, String> submit(@Valid @RequestBody ContactRequest request, HttpServletRequest http) {
        String ipHash = hashIp(clientIp(http));

        if (request.looksLikeBot()) {
            // 202 sem guardar nada: para o bot é indistinguível de sucesso.
            log.info("Submissão de contacto rejeitada pelo honeypot");
            return Map.of("status", "accepted");
        }

        if (!rateLimiter.tryAcquire(ipHash)) {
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

    private String clientIp(HttpServletRequest http) {
        // Atrás do Caddy (semana 1) o IP real vem no X-Forwarded-For.
        String forwarded = http.getHeader("X-Forwarded-For");
        if (forwarded != null && !forwarded.isBlank()) {
            return forwarded.split(",")[0].trim();
        }
        return http.getRemoteAddr();
    }

    private String hashIp(String ip) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            return HexFormat.of().formatHex(digest.digest((ipSalt + ip).getBytes(StandardCharsets.UTF_8)));
        } catch (Exception e) {
            throw new IllegalStateException("SHA-256 indisponível", e);
        }
    }

    private static String truncate(String value) {
        if (value == null) return null;
        return value.length() <= 400 ? value : value.substring(0, 400);
    }
}
