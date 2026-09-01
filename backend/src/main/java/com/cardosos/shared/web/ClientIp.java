package com.cardosos.shared.web;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;

/**
 * Quem fez o pedido, em forma de hash. Estava copiado no ChatController e no
 * ContactController, e o modulo chat lia uma propriedade chamada contact.ip-salt.
 *
 * O IP nunca e guardado em claro: o que vai para a base de dados e para o contador de
 * rate limit e este hash. O salt tem de ser configurado em producao — com o valor de
 * desenvolvimento, que esta no repositorio, o hash nao protege nada: o espaco de
 * enderecos IPv4 tem 4 mil milhoes de valores e percorre-se em minutos.
 */
@Component
public class ClientIp {

    private final String salt;

    ClientIp(@Value("${app.ip-salt}") String salt) {
        this.salt = salt;
    }

    /** O IP de quem pediu, ja em hash. */
    public String hashedFrom(HttpServletRequest pedido) {
        return hash(ipDe(pedido));
    }

    /**
     * Atras do Caddy o IP verdadeiro vem no X-Forwarded-For. O Caddy descarta o valor
     * que o cliente mandar e escreve o real, portanto a primeira entrada e de confiar
     * — ver o comentario em caddy/Caddyfile antes de mexer em trusted_proxies.
     */
    private String ipDe(HttpServletRequest pedido) {
        String reencaminhado = pedido.getHeader("X-Forwarded-For");
        if (reencaminhado != null && !reencaminhado.isBlank()) {
            return reencaminhado.split(",")[0].trim();
        }
        return pedido.getRemoteAddr();
    }

    private String hash(String ip) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            return HexFormat.of().formatHex(digest.digest((salt + ip).getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 indisponivel", e);
        }
    }
}
