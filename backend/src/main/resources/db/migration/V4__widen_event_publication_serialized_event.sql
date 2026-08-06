-- serialized_event VARCHAR(255) (V2, Semana 1) já não chega para eventos reais como
-- RepoSyncedEvent, que inclui descrição, URLs e o mapa de linguagens em JSON.
-- Sinalizado como risco na Semana 1; confirmado necessário aqui na Semana 2.
ALTER TABLE event_publication ALTER COLUMN serialized_event TYPE TEXT;
