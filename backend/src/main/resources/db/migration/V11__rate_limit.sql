-- Contagem de pedidos por chave e janela, partilhada entre instancias.
-- Sem isto, dois containers a correr davam o dobro do limite a quem abusasse
-- (item 3.4 do docs/PENDENTES.md).
CREATE TABLE rate_limit_hit (
    bucket_key   VARCHAR(160) NOT NULL,
    window_start TIMESTAMPTZ  NOT NULL,
    hits         INTEGER      NOT NULL DEFAULT 0,
    PRIMARY KEY (bucket_key, window_start)
);

CREATE INDEX idx_rate_limit_window ON rate_limit_hit (window_start);
