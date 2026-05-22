CREATE TABLE IF NOT EXISTS notification_preferences (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL UNIQUE REFERENCES users(id) ON DELETE CASCADE,
    notify_new_events BOOLEAN NOT NULL DEFAULT FALSE,
    notify_upcoming BOOLEAN NOT NULL DEFAULT FALSE,
    notify_before_hours INT NOT NULL DEFAULT 24 CHECK (notify_before_hours BETWEEN 1 AND 24)
    );