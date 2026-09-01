package com.cardosos.contact.internal;

import com.cardosos.contact.domain.ContactMessageRepository;
import com.cardosos.contact.events.ContactNotifiedEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.modulith.events.ApplicationModuleListener;
import org.springframework.stereotype.Component;

/**
 * Marca a mensagem como notificada quando o email sai.
 *
 * A coluna `notified_at` existia desde a Semana 4 e nunca era preenchida — ninguem
 * chamava o markNotified(). So se deu por isso quando o painel de administracao passou a
 * mostrar "email por enviar" em mensagens cujo email tinha saido.
 */
@Component
class ContactNotificationListener {

    private static final Logger log = LoggerFactory.getLogger(ContactNotificationListener.class);

    private final ContactMessageRepository messages;

    ContactNotificationListener(ContactMessageRepository messages) {
        this.messages = messages;
    }

    @ApplicationModuleListener
    void on(ContactNotifiedEvent event) {
        messages.findById(event.contactMessageId()).ifPresentOrElse(
                mensagem -> {
                    mensagem.markNotified();
                    messages.save(mensagem);
                },
                () -> log.warn("Notificacao de uma mensagem que ja nao existe: {}", event.contactMessageId()));
    }
}
