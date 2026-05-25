ALTER TABLE users
    ADD COLUMN subscription_plan VARCHAR(20) NOT NULL DEFAULT 'FREE';

CREATE TABLE ai_daily_usage (
    id UUID PRIMARY KEY,
    user_id UUID NOT NULL,
    usage_date DATE NOT NULL,
    question_count INTEGER NOT NULL DEFAULT 0,
    created_at TIMESTAMPTZ NOT NULL,
    updated_at TIMESTAMPTZ NOT NULL,
    CONSTRAINT uk_ai_daily_usage_user_id_usage_date UNIQUE (user_id, usage_date),
    CONSTRAINT fk_ai_daily_usage_user_id FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE CASCADE,
    CONSTRAINT chk_ai_daily_usage_question_count CHECK (question_count >= 0)
);

CREATE INDEX idx_ai_daily_usage_user_id_usage_date ON ai_daily_usage (user_id, usage_date);
