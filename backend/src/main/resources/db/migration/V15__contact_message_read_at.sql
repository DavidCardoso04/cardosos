-- Marcar mensagens como lidas no painel de administracao.
--
-- A tabela ja guardava tudo o que chega pelo formulario, mas as mensagens so eram
-- vistas por email. A partir daqui a base de dados e a fonte de verdade e o email e
-- so a notificacao — um email perdido deixa de ser uma mensagem perdida.
ALTER TABLE contact_message ADD COLUMN read_at TIMESTAMPTZ;

CREATE INDEX idx_contact_message_unread ON contact_message (submitted_at DESC) WHERE read_at IS NULL;
