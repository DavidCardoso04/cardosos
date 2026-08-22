package com.cardosos.shared.ratelimit;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.sql.Timestamp;
import java.time.Duration;
import java.time.Instant;

/**
 * Janela fixa, contada na base de dados. Duas instancias partilham a contagem porque
 * partilham a linha: o INSERT ... ON CONFLICT DO UPDATE e atomico e devolve o valor ja
 * incrementado, sem leitura-e-escrita pelo meio — que era onde duas instancias se
 * atropelavam (item 3.4 do PENDENTES.md).
 *
 * Corre dentro da transacao de quem chama. No ContactController isso significa que um
 * pedido bloqueado nao fica contado: o 429 e lancado dentro de @Transactional e o
 * incremento e desfeito. E o comportamento certo — o limite conta pedidos aceites,
 * e quem ja esta bloqueado nao se afunda mais por insistir.
 *
 * Janelas alinhadas ao relogio, nao deslizantes: o pior caso e o dobro do limite na
 * fronteira de duas janelas. Para 3 contactos/hora e 20 perguntas/hora isso e
 * irrelevante, e evita guardar o carimbo de cada pedido.
 */
@Component
public class PersistentRateLimiter {

    private static final String SQL = """
            insert into rate_limit_hit (bucket_key, window_start, hits)
            values (:chave, :janela, 1)
            on conflict (bucket_key, window_start)
            do update set hits = rate_limit_hit.hits + 1
            returning hits
            """;

    private final JdbcClient jdbcClient;

    public PersistentRateLimiter(JdbcClient jdbcClient) {
        this.jdbcClient = jdbcClient;
    }

    /** @return true se o pedido pode passar. */
    public boolean tryAcquire(String chave, int limite, Duration janela) {
        Integer hits = jdbcClient.sql(SQL)
                .param("chave", chave)
                .param("janela", Timestamp.from(inicioDaJanela(Instant.now(), janela)))
                .query(Integer.class)
                .single();
        return hits <= limite;
    }

    static Instant inicioDaJanela(Instant agora, Duration janela) {
        long segundos = janela.toSeconds();
        return Instant.ofEpochSecond((agora.getEpochSecond() / segundos) * segundos);
    }

    /** Linhas de janelas passadas nao servem para nada e a tabela nao pode crescer sem fim. */
    @Scheduled(fixedDelay = 3_600_000) // 1 h
    void limparAntigas() {
        jdbcClient.sql("delete from rate_limit_hit where window_start < :corte")
                .param("corte", Timestamp.from(Instant.now().minus(Duration.ofDays(1))))
                .update();
    }
}
