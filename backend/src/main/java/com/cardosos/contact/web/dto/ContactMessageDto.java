package com.cardosos.contact.web.dto;

import com.cardosos.contact.domain.ContactMessage;

import java.time.Instant;
import java.util.UUID;

/**
 * O que o painel precisa de ver de uma mensagem.
 *
 * Sem `ipHash` nem `userAgent` de proposito: existem para limitar abusos e para
 * investigar spam, nao para serem lidos a par da mensagem. Mostrar tudo o que a base de
 * dados guarda so porque esta la e como se acumula exposicao sem ninguem decidir.
 */
public record ContactMessageDto(
        UUID id,
        String name,
        String email,
        String subject,
        String message,
        Instant submittedAt,
        Instant notifiedAt,
        Instant readAt) {

    public static ContactMessageDto from(ContactMessage m) {
        return new ContactMessageDto(m.getId(), m.getName(), m.getEmail(), m.getSubject(),
                m.getMessage(), m.getSubmittedAt(), m.getNotifiedAt(), m.getReadAt());
    }
}
