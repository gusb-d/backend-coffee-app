-- Authentication is delegated to external identity providers: no passwords are stored.
ALTER TABLE users
    DROP COLUMN password_hash,
    ADD COLUMN avatar_url    VARCHAR(500),
    ADD COLUMN last_login_at TIMESTAMPTZ;

-- One user can sign in with several providers (Google today, others later).
CREATE TABLE user_identities
(
    id               UUID PRIMARY KEY     DEFAULT gen_random_uuid(),
    user_id          UUID        NOT NULL,
    provider         VARCHAR(30) NOT NULL,
    provider_subject VARCHAR(255) NOT NULL,
    email            VARCHAR(255) NOT NULL,
    created_at       TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    last_used_at     TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    CONSTRAINT fk_user_identities_user FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE CASCADE,
    CONSTRAINT uk_user_identities_provider_subject UNIQUE (provider, provider_subject),
    CONSTRAINT ck_user_identities_provider CHECK (provider IN ('GOOGLE'))
);

CREATE INDEX idx_user_identities_user_id ON user_identities (user_id);
