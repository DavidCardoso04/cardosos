package com.cardosos.notification.internal;

import com.cardosos.contact.events.ContactSubmittedEvent;
import com.cardosos.contact.events.ContactNotifiedEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.modulith.events.ApplicationModuleListener;
import org.springframework.stereotype.Component;

import java.time.Instant;

@Component
class NotificationListeners {

    private static final Logger log = LoggerFactory.getLogger(NotificationListeners.class);

    private final EmailSender emailSender;
    private final ApplicationEventPublisher events;

    NotificationListeners(EmailSender emailSender, ApplicationEventPublisher events) {
        this.emailSender = emailSender;
        this.events = events;
    }

    @ApplicationModuleListener
    void on(ContactSubmittedEvent event) {
        String subject = "Novo contacto: " + (event.subject() == null ? event.name() : event.subject());
        String body = """
                Nome: %s
                Email: %s
                Assunto: %s
                Recebido: %s

                %s
                """.formatted(event.name(), event.email(),
                event.subject() == null ? "(sem assunto)" : event.subject(),
                event.submittedAt(), event.message());

        if (!emailSender.isConfigured()) {
            // Sem chave nao ha o que retentar: a mensagem esta guardada e le-se no painel.
            log.warn("Resend nao configurado — contacto {} guardado sem notificacao", event.id());
            return;
        }
        if (!emailSender.send(subject, body)) {
            // Lancar e o que deixa a publicacao por completar na event_publication, para o
            // EventRetryScheduler a voltar a entregar. Ate 2026-09-03 devolvia-se
            // normalmente e a publicacao ficava "completa" com o email por enviar — o
            // comentario da tabela prometia retentativas que nunca aconteciam.
            throw new IllegalStateException("Email do contacto " + event.id() + " nao saiu; fica para retentativa");
        }

        // Avisa o módulo `contact` de que o email saiu, para ele marcar a mensagem. Um
        // evento e não uma escrita direta: a fronteira entre módulos é verificada em
        // tempo de teste, e este módulo não tem — nem deve ter — acesso à entidade.
        events.publishEvent(new ContactNotifiedEvent(event.id(), Instant.now()));
    }
}
