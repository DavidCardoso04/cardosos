package com.cardosos.contact.events;

import java.time.Instant;
import java.util.UUID;

/**
 * O email de uma mensagem de contacto saiu mesmo.
 *
 * Vive no modulo `contact` e nao no `notification`, apesar de ser este ultimo a publica-lo:
 * o `notification` ja depende do `contact` (le o ContactSubmittedEvent), e por o evento
 * do lado de la o ModularityTests apanhava um ciclo contact -> notification -> contact.
 *
 * A regra que fica: o evento pertence a quem tem os dados, nao a quem o dispara.
 */
public record ContactNotifiedEvent(UUID contactMessageId, Instant notifiedAt) {
}
