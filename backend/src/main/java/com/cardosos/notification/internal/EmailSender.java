package com.cardosos.notification.internal;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.Map;

/**
 * Envio de email pelo Resend.
 *
 * Sem domínio verificado, o Resend só aceita `onboarding@resend.dev` como remetente e
 * só entrega ao email da própria conta. Os registos SPF/DKIM/DMARC (§1342) entram
 * quando o dominio estiver verificado na Resend. O `cardosos.eu` foi registado a
 * 2026-09-04; falta acrescentar-lhe os registos SPF e DKIM que a Resend pede.
 */
@Component
class EmailSender {

    private static final Logger log = LoggerFactory.getLogger(EmailSender.class);

    private final RestClient client;
    private final String apiKey;
    private final String from;
    private final String to;

    EmailSender(RestClient.Builder builder,
                @Value("${notification.resend.api-key:}") String apiKey,
                @Value("${notification.resend.from:}") String from,
                @Value("${notification.resend.to:}") String to) {
        this.client = builder.baseUrl("https://api.resend.com").build();
        this.apiKey = apiKey;
        this.from = from;
        this.to = to;
    }

    boolean isConfigured() {
        return !apiKey.isBlank() && !from.isBlank() && !to.isBlank();
    }

    /** @return true se o email saiu. Nunca lança — P2: a mensagem já está guardada. */
    boolean send(String subject, String body) {
        if (!isConfigured()) {
            log.warn("Resend não configurado — email não enviado. Assunto: {}", subject);
            return false;
        }
        try {
            client.post()
                    .uri("/emails")
                    .header("Authorization", "Bearer " + apiKey)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(Map.of("from", from, "to", to, "subject", subject, "text", body))
                    .retrieve()
                    .toBodilessEntity();
            log.info("Email de contacto enviado para {}", to);
            return true;
        } catch (Exception e) {
            log.error("Falha ao enviar email pelo Resend", e);
            return false;
        }
    }
}
