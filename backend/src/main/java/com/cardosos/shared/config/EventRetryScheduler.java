package com.cardosos.shared.config;

import org.springframework.modulith.events.IncompleteEventPublications;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.Duration;

/**
 * Volta a entregar os eventos cujo ouvinte falhou. E o que da sentido a event_publication:
 * um @ApplicationModuleListener que lanca deixa a publicacao por completar, e sem isto ela
 * ficava la para sempre — a tabela dizia "para uma falha de envio de email nao os perder",
 * mas ninguem os recuperava (republish-outstanding-on-restart so cobre o arranque).
 *
 * De 10 em 10 minutos, o que tiver mais de 5: da tempo a uma falha passageira do Resend
 * passar, e nao martela a API se ela estiver em baixo a serio.
 */
@Component
class EventRetryScheduler {

    private final IncompleteEventPublications publicacoes;

    EventRetryScheduler(IncompleteEventPublications publicacoes) {
        this.publicacoes = publicacoes;
    }

    @Scheduled(fixedDelay = 10 * 60 * 1000L, initialDelay = 2 * 60 * 1000L)
    void reentregar() {
        publicacoes.resubmitIncompletePublicationsOlderThan(Duration.ofMinutes(5));
    }
}
