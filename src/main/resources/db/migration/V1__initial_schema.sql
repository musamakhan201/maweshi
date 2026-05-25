-- Maweshi initial schema

CREATE TABLE users (
    id              UUID                        NOT NULL,
    name            VARCHAR(100)                NOT NULL,
    phone_number    VARCHAR(20)                 NOT NULL,
    email           VARCHAR(100)                NOT NULL,
    password        VARCHAR(100)                NOT NULL,
    role            VARCHAR(20)                 NOT NULL DEFAULT 'USER',
    account_status  VARCHAR(30)                 NOT NULL DEFAULT 'ACTIVE',
    created_at      TIMESTAMP WITH TIME ZONE    NOT NULL,
    updated_at      TIMESTAMP WITH TIME ZONE    NOT NULL,
    CONSTRAINT pk_users PRIMARY KEY (id),
    CONSTRAINT uk_users_phone_number UNIQUE (phone_number),
    CONSTRAINT uk_users_email UNIQUE (email)
);

CREATE TABLE farms (
    id              UUID                        NOT NULL,
    name            VARCHAR(100)                NOT NULL,
    location        VARCHAR(255)                NOT NULL,
    owner_name      VARCHAR(100)                NOT NULL,
    phone_number    VARCHAR(20)                 NOT NULL,
    description     VARCHAR(500),
    farm_type       VARCHAR(20)                 NOT NULL,
    owner_id        UUID                        NOT NULL,
    created_at      TIMESTAMP WITH TIME ZONE    NOT NULL,
    updated_at      TIMESTAMP WITH TIME ZONE    NOT NULL,
    CONSTRAINT pk_farms PRIMARY KEY (id),
    CONSTRAINT uk_farms_owner_id_name UNIQUE (owner_id, name),
    CONSTRAINT fk_farms_owner_id FOREIGN KEY (owner_id) REFERENCES users (id) ON DELETE CASCADE
);

CREATE INDEX idx_farms_owner_id ON farms (owner_id);

CREATE TABLE animals (
    id                      UUID                        NOT NULL,
    name                    VARCHAR(100),
    tag_number              VARCHAR(50)                 NOT NULL,
    animal_type             VARCHAR(20)                 NOT NULL,
    breed                   VARCHAR(100),
    gender                  VARCHAR(10)                 NOT NULL,
    date_of_birth           DATE,
    purchase_date           DATE,
    purchase_price          NUMERIC(12, 2),
    current_estimated_value NUMERIC(12, 2),
    height                  NUMERIC(8, 2),
    length                  NUMERIC(8, 2),
    weight                  NUMERIC(8, 2),
    color                   VARCHAR(50),
    image_url               VARCHAR(500),
    status                  VARCHAR(20)                 NOT NULL DEFAULT 'ACTIVE',
    pregnant                BOOLEAN                     NOT NULL DEFAULT FALSE,
    farm_id                 UUID                        NOT NULL,
    created_at              TIMESTAMP WITH TIME ZONE    NOT NULL,
    updated_at              TIMESTAMP WITH TIME ZONE    NOT NULL,
    CONSTRAINT pk_animals PRIMARY KEY (id),
    CONSTRAINT uk_animals_farm_id_tag_number UNIQUE (farm_id, tag_number),
    CONSTRAINT fk_animals_farm_id FOREIGN KEY (farm_id) REFERENCES farms (id) ON DELETE CASCADE
);

CREATE INDEX idx_animals_farm_id ON animals (farm_id);

CREATE TABLE animal_expenses (
    id              UUID                        NOT NULL,
    expense_type    VARCHAR(20)                 NOT NULL,
    amount          NUMERIC(12, 2)              NOT NULL,
    expense_date    DATE                        NOT NULL,
    description     VARCHAR(255)                NOT NULL,
    animal_id       UUID                        NOT NULL,
    created_at      TIMESTAMP WITH TIME ZONE    NOT NULL,
    updated_at      TIMESTAMP WITH TIME ZONE    NOT NULL,
    CONSTRAINT pk_animal_expenses PRIMARY KEY (id),
    CONSTRAINT fk_animal_expenses_animal_id FOREIGN KEY (animal_id) REFERENCES animals (id) ON DELETE CASCADE
);

CREATE INDEX idx_animal_expenses_animal_id ON animal_expenses (animal_id);
CREATE INDEX idx_animal_expenses_expense_date ON animal_expenses (expense_date);

CREATE TABLE animal_weight_records (
    id              UUID                        NOT NULL,
    weight          NUMERIC(8, 2)               NOT NULL,
    recorded_date   DATE                        NOT NULL,
    notes           VARCHAR(500),
    animal_id       UUID                        NOT NULL,
    created_at      TIMESTAMP WITH TIME ZONE    NOT NULL,
    updated_at      TIMESTAMP WITH TIME ZONE    NOT NULL,
    CONSTRAINT pk_animal_weight_records PRIMARY KEY (id),
    CONSTRAINT fk_animal_weight_records_animal_id FOREIGN KEY (animal_id) REFERENCES animals (id) ON DELETE CASCADE
);

CREATE INDEX idx_animal_weight_records_animal_id ON animal_weight_records (animal_id);
CREATE INDEX idx_animal_weight_records_recorded_date ON animal_weight_records (recorded_date);

CREATE TABLE vaccination_records (
    id                  UUID                        NOT NULL,
    vaccine_name        VARCHAR(100)                NOT NULL,
    vaccination_date    DATE                        NOT NULL,
    next_due_date       DATE,
    doctor_name         VARCHAR(100),
    notes               VARCHAR(500),
    status              VARCHAR(20)                 NOT NULL DEFAULT 'COMPLETED',
    animal_id           UUID                        NOT NULL,
    created_at          TIMESTAMP WITH TIME ZONE    NOT NULL,
    updated_at          TIMESTAMP WITH TIME ZONE    NOT NULL,
    CONSTRAINT pk_vaccination_records PRIMARY KEY (id),
    CONSTRAINT fk_vaccination_records_animal_id FOREIGN KEY (animal_id) REFERENCES animals (id) ON DELETE CASCADE
);

CREATE INDEX idx_vaccination_records_animal_id ON vaccination_records (animal_id);
CREATE INDEX idx_vaccination_records_next_due_date ON vaccination_records (next_due_date);

CREATE TABLE pregnancy_records (
    id                      UUID                        NOT NULL,
    pregnancy_date          DATE                        NOT NULL,
    expected_delivery_date  DATE                        NOT NULL,
    actual_delivery_date    DATE,
    status                  VARCHAR(20)                 NOT NULL DEFAULT 'CONFIRMED',
    notes                   VARCHAR(500),
    animal_id               UUID                        NOT NULL,
    created_at              TIMESTAMP WITH TIME ZONE    NOT NULL,
    updated_at              TIMESTAMP WITH TIME ZONE    NOT NULL,
    CONSTRAINT pk_pregnancy_records PRIMARY KEY (id),
    CONSTRAINT fk_pregnancy_records_animal_id FOREIGN KEY (animal_id) REFERENCES animals (id) ON DELETE CASCADE
);

CREATE INDEX idx_pregnancy_records_animal_id ON pregnancy_records (animal_id);
CREATE INDEX idx_pregnancy_records_status ON pregnancy_records (status);

CREATE TABLE animal_timeline (
    id              UUID                        NOT NULL,
    event_type      VARCHAR(30)                 NOT NULL,
    title           VARCHAR(150)                NOT NULL,
    description     VARCHAR(1000),
    event_date      DATE                        NOT NULL,
    reference_id    UUID,
    animal_id       UUID                        NOT NULL,
    created_at      TIMESTAMP WITH TIME ZONE    NOT NULL,
    updated_at      TIMESTAMP WITH TIME ZONE    NOT NULL,
    CONSTRAINT pk_animal_timeline PRIMARY KEY (id),
    CONSTRAINT fk_animal_timeline_animal_id FOREIGN KEY (animal_id) REFERENCES animals (id) ON DELETE CASCADE
);

CREATE INDEX idx_animal_timeline_animal_id ON animal_timeline (animal_id);
CREATE INDEX idx_animal_timeline_event_date ON animal_timeline (event_date);
