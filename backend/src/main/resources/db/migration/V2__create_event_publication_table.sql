-- Tabela do Event Publication Registry do Spring Modulith (spring-modulith-starter-jpa).
-- DDL capturada empiricamente a partir do schema que o Hibernate gera para a entidade
-- JpaEventPublication (Modulith 2.1.0), para casar exatamente com o que
-- spring.jpa.hibernate.ddl-auto=validate espera. Nenhum módulo publica eventos ainda
-- (chega na Semana 4) — esta tabela só precisa de existir para o contexto arrancar.
CREATE TABLE event_publication (
    id                      UUID NOT NULL PRIMARY KEY,
    completion_attempts     INTEGER NOT NULL,
    completion_date         TIMESTAMP(6) WITH TIME ZONE,
    last_resubmission_date  TIMESTAMP(6) WITH TIME ZONE,
    publication_date        TIMESTAMP(6) WITH TIME ZONE NOT NULL,
    event_type              VARCHAR(255) NOT NULL,
    listener_id             VARCHAR(255) NOT NULL,
    serialized_event        VARCHAR(255) NOT NULL,
    status                  VARCHAR(255),
    CONSTRAINT event_publication_status_check
        CHECK (status IN ('PUBLISHED', 'PROCESSING', 'COMPLETED', 'FAILED', 'RESUBMITTED'))
);
