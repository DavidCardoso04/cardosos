-- Historico proprio de metricas. O plano gratuito da WakaTime so devolve os ultimos
-- 14 dias (§709 do Documento Tecnico); guardar cada janela aqui constroi, com o tempo,
-- o historico que eles nao dao.
CREATE TABLE integration_metric (
    id           UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    source       VARCHAR(32)   NOT NULL,
    metric_key   VARCHAR(64)   NOT NULL,
    metric_value NUMERIC(14,2) NOT NULL,
    unit         VARCHAR(16)   NOT NULL,
    captured_for DATE          NOT NULL,
    captured_at  TIMESTAMPTZ   NOT NULL DEFAULT now(),
    -- O UNIQUE e o que torna a sincronizacao idempotente: correr duas vezes no mesmo
    -- dia atualiza a linha em vez de criar outra.
    UNIQUE (source, metric_key, captured_for)
);

CREATE INDEX idx_metric_source_date ON integration_metric (source, captured_for DESC);
