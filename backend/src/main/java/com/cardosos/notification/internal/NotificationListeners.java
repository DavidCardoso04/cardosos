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

        if (!emailSender.send(subject, body)) {
            // A mensagem está guardada; o email não saiu. Não relançar: repetir o evento
            // não resolve chaves em falta, e as retentativas são matéria da Semana 6.
            log.warn("Contacto {} guardado mas sem notificação entregue", event.id());
            return;
        }

        // Avisa o módulo `contact` de que o email saiu, para ele marcar a mensagem. Um
        // evento e não uma escrita direta: a fronteira entre módulos é verificada em
        // tempo de teste, e este módulo não tem — nem deve ter — acesso à entidade.
        events.publishEvent(new ContactNotifiedEvent(event.id(), Instant.now()));
    }
}
