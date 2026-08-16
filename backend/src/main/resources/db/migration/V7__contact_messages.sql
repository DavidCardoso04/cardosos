CREATE TABLE contact_message (
    id           UUID PRIMARY KEY,
    name         VARCHAR(120) NOT NULL,
    email        VARCHAR(255) NOT NULL,
    subject      VARCHAR(200),
    message      TEXT         NOT NULL,
    ip_hash      VARCHAR(64),
    user_agent   VARCHAR(400),
    submitted_at TIMESTAMPTZ  NOT NULL DEFAULT now(),
    notified_at  TIMESTAMPTZ
);

CREATE INDEX idx_contact_message_recent ON contact_message(submitted_at DESC);
