-- Promo codes for subscription upgrades

CREATE TABLE promo_codes (
    id              UUID                        NOT NULL,
    code            VARCHAR(50)                 NOT NULL,
    description     VARCHAR(255),
    plan_to_grant   VARCHAR(20)                 NOT NULL,
    valid_from      TIMESTAMP WITH TIME ZONE    NOT NULL,
    valid_until     TIMESTAMP WITH TIME ZONE    NOT NULL,
    max_uses        INTEGER                     NOT NULL,
    used_count      INTEGER                     NOT NULL DEFAULT 0,
    active          BOOLEAN                     NOT NULL DEFAULT TRUE,
    created_at      TIMESTAMP WITH TIME ZONE    NOT NULL,
    updated_at      TIMESTAMP WITH TIME ZONE    NOT NULL,
    CONSTRAINT pk_promo_codes PRIMARY KEY (id),
    CONSTRAINT uk_promo_codes_code UNIQUE (code),
    CONSTRAINT chk_promo_codes_max_uses CHECK (max_uses > 0),
    CONSTRAINT chk_promo_codes_used_count CHECK (used_count >= 0),
    CONSTRAINT chk_promo_codes_validity CHECK (valid_until > valid_from)
);

CREATE INDEX idx_promo_codes_code ON promo_codes (code);
CREATE INDEX idx_promo_codes_active ON promo_codes (active);

CREATE TABLE user_promo_codes (
    id              UUID                        NOT NULL,
    user_id         UUID                        NOT NULL,
    promo_code_id   UUID                        NOT NULL,
    redeemed_at     TIMESTAMP WITH TIME ZONE    NOT NULL,
    created_at      TIMESTAMP WITH TIME ZONE    NOT NULL,
    updated_at      TIMESTAMP WITH TIME ZONE    NOT NULL,
    CONSTRAINT pk_user_promo_codes PRIMARY KEY (id),
    CONSTRAINT uk_user_promo_codes_user_id_promo_code_id UNIQUE (user_id, promo_code_id),
    CONSTRAINT fk_user_promo_codes_user_id FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE CASCADE,
    CONSTRAINT fk_user_promo_codes_promo_code_id FOREIGN KEY (promo_code_id) REFERENCES promo_codes (id) ON DELETE CASCADE
);

CREATE INDEX idx_user_promo_codes_user_id ON user_promo_codes (user_id);
CREATE INDEX idx_user_promo_codes_promo_code_id ON user_promo_codes (promo_code_id);
