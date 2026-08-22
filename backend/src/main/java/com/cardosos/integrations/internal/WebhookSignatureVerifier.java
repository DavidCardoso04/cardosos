package com.cardosos.integrations.internal;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.HexFormat;

/**
 * §434 do Documento Tecnico: validar X-Hub-Signature-256 (HMAC-SHA256 do corpo com o
 * segredo partilhado) e comparar em tempo constante.
 *
 * A comparacao em tempo constante nao e cerimonia: um equals() normal sai no primeiro
 * byte diferente, e a diferenca de tempo entre "errou no primeiro byte" e "errou no
 * ultimo" chega para descobrir a assinatura byte a byte.
 */
@Component
public class WebhookSignatureVerifier {

    private static final String ALGORITMO = "HmacSHA256";
    private static final String PREFIXO = "sha256=";

    private final String secret;

    WebhookSignatureVerifier(@Value("${github.webhook-secret:}") String secret) {
        this.secret = secret;
    }

    public boolean isValid(byte[] corpo, String cabecalho) {
        // Sem segredo configurado nao se valida nada — e nao se aceita nada.
        if (secret == null || secret.isBlank()) {
            return false;
        }
        if (cabecalho == null || !cabecalho.startsWith(PREFIXO)) {
            return false;
        }
        try {
            Mac mac = Mac.getInstance(ALGORITMO);
            mac.init(new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), ALGORITMO));
            String esperada = PREFIXO + HexFormat.of().formatHex(mac.doFinal(corpo));
            return MessageDigest.isEqual(
                    esperada.getBytes(StandardCharsets.UTF_8),
                    cabecalho.getBytes(StandardCharsets.UTF_8));
        } catch (Exception e) {
            return false;
        }
    }
}
