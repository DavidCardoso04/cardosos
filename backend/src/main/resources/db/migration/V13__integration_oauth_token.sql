-- Tokens OAuth das integracoes com autorizacao manual (§7.4 do Documento Tecnico).
-- O fluxo e feito uma unica vez a mao; a partir dai a aplicacao renova sozinha.
--
-- Chave primaria no provider: ha exatamente uma conta por servico, e uma linha por
-- servico evita a pergunta "qual destas e a boa?".
CREATE TABLE integration_oauth_token (
    provider      VARCHAR(32) PRIMARY KEY,
    access_token  TEXT        NOT NULL,
    refresh_token TEXT        NOT NULL,
    expires_at    TIMESTAMPTZ,
    scope         TEXT,
    obtained_at   TIMESTAMPTZ NOT NULL DEFAULT now()
);
