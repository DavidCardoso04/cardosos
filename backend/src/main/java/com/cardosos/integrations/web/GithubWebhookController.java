package com.cardosos.integrations.web;

import com.cardosos.integrations.internal.WebhookSignatureVerifier;
import com.cardosos.integrations.sync.BackgroundSyncRunner;
import com.cardosos.integrations.sync.SyncSource;
import com.cardosos.integrations.sync.TriggerType;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RestController;

import java.util.Set;

/**
 * §702: responder 202 de imediato e processar em background — o GitHub desiste ao fim
 * de 10 segundos e volta a tentar, o que duplicaria sincronizacoes.
 *
 * O corpo entra como byte[] de proposito: a assinatura e calculada sobre os bytes exatos
 * que o GitHub enviou. Desserializar para um objeto e voltar a serializar mudaria espacos
 * e ordem de campos, e a assinatura deixaria de bater certo.
 */
@RestController
public class GithubWebhookController {

    private static final Set<String> EVENTOS_QUE_SINCRONIZAM = Set.of("push", "repository");

    private final WebhookSignatureVerifier verifier;
    private final BackgroundSyncRunner backgroundSyncRunner;

    GithubWebhookController(WebhookSignatureVerifier verifier, BackgroundSyncRunner backgroundSyncRunner) {
        this.verifier = verifier;
        this.backgroundSyncRunner = backgroundSyncRunner;
    }

    @PostMapping("/webhooks/github")
    public ResponseEntity<Void> receive(
            @RequestBody byte[] corpo,
            @RequestHeader(value = "X-Hub-Signature-256", required = false) String assinatura,
            @RequestHeader(value = "X-GitHub-Event", required = false) String evento) {

        if (!verifier.isValid(corpo, assinatura)) {
            // Nada e lido, nada e processado, nada e registado alem do 401.
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        if (evento != null && EVENTOS_QUE_SINCRONIZAM.contains(evento)) {
            backgroundSyncRunner.trigger(SyncSource.GITHUB, TriggerType.WEBHOOK);
            return ResponseEntity.accepted().build();
        }

        // ping, e tudo o resto que o GitHub decida mandar: aceite e ignorado.
        return ResponseEntity.accepted().build();
    }
}
