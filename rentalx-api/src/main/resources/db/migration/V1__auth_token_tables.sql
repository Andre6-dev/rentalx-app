CREATE SEQUENCE user_id_seq START WITH 1 INCREMENT BY 50;
CREATE SEQUENCE email_verification_token_id_seq START WITH 1 INCREMENT BY 50;
CREATE SEQUENCE password_reset_token_id_seq START WITH 1 INCREMENT BY 50;
CREATE SEQUENCE refresh_token_id_seq START WITH 1 INCREMENT BY 50;

CREATE TABLE users
(
    id                  BIGINT PRIMARY KEY DEFAULT nextval('user_id_seq'),
    created_at          TIMESTAMP WITHOUT TIME ZONE,
    updated_at          TIMESTAMP WITHOUT TIME ZONE,
    version             BIGINT,
    first_name          VARCHAR(255) NOT NULL,
    last_name           VARCHAR(255) NOT NULL,
    email               VARCHAR(255) NOT NULL,
    password            VARCHAR(255) NOT NULL,
    role                VARCHAR(255) NOT NULL,
    auth_provider       VARCHAR(20)  NOT NULL,
    profile_picture_url VARCHAR(255),
    address             VARCHAR(255),
    email_verified      BOOLEAN,
    enabled             BOOLEAN
);

ALTER TABLE users
    ADD CONSTRAINT uc_users_email UNIQUE (email);

CREATE TABLE email_verification_tokens
(
    id          BIGINT PRIMARY KEY DEFAULT nextval('email_verification_token_id_seq'),
    user_id     BIGINT       NOT NULL REFERENCES users (id),
    token       VARCHAR(255) NOT NULL UNIQUE,
    expires_at  TIMESTAMPTZ  NOT NULL,
    verified_at TIMESTAMPTZ,
    revoked_at  TIMESTAMPTZ,
    created_at  TIMESTAMP,
    updated_at  TIMESTAMP,
    version     BIGINT
);

CREATE INDEX idx_email_verification_tokens_user_id
    ON email_verification_tokens(user_id);

CREATE TABLE password_reset_tokens
(
    id         BIGINT PRIMARY KEY DEFAULT nextval('password_reset_token_id_seq'),
    user_id    BIGINT       NOT NULL REFERENCES users (id),
    token      VARCHAR(255) NOT NULL UNIQUE,
    expires_at TIMESTAMPTZ  NOT NULL,
    used_at    TIMESTAMPTZ,
    revoked_at TIMESTAMPTZ,
    created_at TIMESTAMP,
    updated_at TIMESTAMP,
    version    BIGINT
);

CREATE INDEX idx_password_reset_tokens_user_id
    ON password_reset_tokens(user_id);

CREATE TABLE refresh_tokens
(
    id         BIGINT PRIMARY KEY DEFAULT nextval('refresh_token_id_seq'),
    user_id    BIGINT        NOT NULL REFERENCES users (id),
    token      VARCHAR(2048) NOT NULL UNIQUE,
    jwt_id     VARCHAR(255)  NOT NULL UNIQUE,
    expires_at TIMESTAMPTZ   NOT NULL,
    used_at    TIMESTAMPTZ,
    revoked_at TIMESTAMPTZ,
    created_at TIMESTAMP,
    updated_at TIMESTAMP,
    version    BIGINT
);

CREATE INDEX idx_refresh_tokens_user_id
    ON refresh_tokens(user_id);
