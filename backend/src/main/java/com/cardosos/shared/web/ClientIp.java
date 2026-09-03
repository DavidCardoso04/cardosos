package com.cardosos.shared.web;

import com.cardosos.shared.crypto.Sha256;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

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

    private static final Logger log = LoggerFactory.getLogger(ClientIp.class);

    /** O mesmo que esta em application.yml como fallback; repetido aqui para o caso do IP_SALT vir vazio. */
    static final String SALT_DE_DESENVOLVIMENTO = "cardosos-local";

    private final String salt;
    private final boolean confiarNoForwardedFor;

    ClientIp(@Value("${app.ip-salt}") String salt,
             @Value("${app.trust-forwarded-for:true}") boolean confiarNoForwardedFor) {
        // `IP_SALT=` no .env chega aqui como cadeia vazia, nao como ausente — o fallback do
        // application.yml nao se aplica e o salt ficava literalmente "". Um aviso no
        // arranque e melhor do que descobrir isto ao ler a base de dados.
        if (salt == null || salt.isBlank()) {
            log.warn("IP_SALT vazio: a usar o salt de desenvolvimento. Em producao os hashes de IP sao reversiveis.");
            this.salt = SALT_DE_DESENVOLVIMENTO;
        } else {
            this.salt = salt;
        }
        this.confiarNoForwardedFor = confiarNoForwardedFor;
    }

    /** O IP de quem pediu, ja em hash. */
    public String hashedFrom(HttpServletRequest pedido) {
        return Sha256.hex(salt + ipDe(pedido));
    }

    /**
     * Atras do Caddy o IP verdadeiro vem no X-Forwarded-For. O Caddy descarta o valor
     * que o cliente mandar e escreve o real, portanto a primeira entrada e de confiar
     * — ver o comentario em caddy/Caddyfile antes de mexer em trusted_proxies.
     *
     * A confianca assenta em a API nao estar exposta senao atraves do proxy: em producao
     * nao tem porta publicada, e em desenvolvimento so escuta em 127.0.0.1. Se um dia
     * tiver de ficar acessivel diretamente, app.trust-forwarded-for=false faz o rate
     * limit contar pelo endereco da ligacao — que sera o do proxy, mas nao e forjavel.
     */
    private String ipDe(HttpServletRequest pedido) {
        if (confiarNoForwardedFor) {
            String reencaminhado = pedido.getHeader("X-Forwarded-For");
            if (reencaminhado != null && !reencaminhado.isBlank()) {
                return reencaminhado.split(",")[0].trim();
            }
        }
        return pedido.getRemoteAddr();
    }
}
