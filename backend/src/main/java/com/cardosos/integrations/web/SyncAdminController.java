package com.cardosos.integrations.web;

import com.cardosos.integrations.sync.BackgroundSyncRunner;
import com.cardosos.integrations.sync.SyncSource;
import com.cardosos.integrations.sync.TriggerType;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.Map;

/**
 * Disparar uma sincronizacao a mao. Existia so por webhook (GitHub) e por cron — e para
 * a WakaTime, cujo cron corre as 03:30, isso queria dizer esperar pela madrugada para
 * ver se a chave nova funciona.
 *
 * Responde 202 e sincroniza em background, como o webhook: a chamada ao GitHub demora
 * mais do que o tempo razoavel de um pedido HTTP.
 */
@RestController
class SyncAdminController {

    private final BackgroundSyncRunner runner;

    SyncAdminController(BackgroundSyncRunner runner) {
        this.runner = runner;
    }

    @PostMapping("/api/v1/admin/sync/{source}")
    Map<String, Object> sync(@PathVariable String source) {
        SyncSource fonte;
        try {
            fonte = SyncSource.valueOf(source.toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Fonte desconhecida: " + source);
        }
        // false quando ja havia uma a correr: quem chamou fica a saber, em vez de pensar
        // que disparou uma sincronizacao que nunca aconteceu.
        boolean arrancou = runner.trigger(fonte, TriggerType.MANUAL);
        return Map.of("source", fonte.name(), "started", arrancou);
    }
}
