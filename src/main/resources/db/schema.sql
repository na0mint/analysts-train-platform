-- DDL schema used only for JOOQ code generation (DDLDatabase).
-- Actual migrations live in db/changelog/. Keep in sync with 001-create-tables.xml.

CREATE TABLE users (
    id            UUID                     PRIMARY KEY,
    username      VARCHAR(100)             NOT NULL UNIQUE,
    email         VARCHAR(255)             NOT NULL UNIQUE,
    password_hash VARCHAR(255)             NOT NULL,
    created_at    TIMESTAMP WITH TIME ZONE NOT NULL,
    updated_at    TIMESTAMP WITH TIME ZONE NOT NULL
);

CREATE TABLE trainers (
    id          UUID                     PRIMARY KEY,
    title       VARCHAR(255)             NOT NULL,
    description TEXT,
    category    VARCHAR(100),
    difficulty  VARCHAR(50),
    task_count  INT                      NOT NULL,
    created_at  TIMESTAMP WITH TIME ZONE NOT NULL
);

CREATE TABLE tasks (
    id          UUID                     PRIMARY KEY,
    trainer_id  UUID                     NOT NULL REFERENCES trainers(id) ON DELETE CASCADE,
    title       VARCHAR(255)             NOT NULL,
    description TEXT,
    task_type   VARCHAR(50)              NOT NULL,
    content     JSONB                    NOT NULL,
    max_score   INT                      NOT NULL,
    position    INT                      NOT NULL,
    created_at  TIMESTAMP WITH TIME ZONE NOT NULL
);

CREATE INDEX idx_tasks_trainer_id ON tasks(trainer_id);

CREATE TABLE attempts (
    id           UUID                     PRIMARY KEY,
    user_id      UUID                     NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    task_id      UUID                     NOT NULL REFERENCES tasks(id) ON DELETE CASCADE,
    answer       JSONB                    NOT NULL,
    score        INT                      NOT NULL,
    max_score    INT                      NOT NULL,
    is_correct   BOOLEAN                  NOT NULL,
    feedback     TEXT,
    submitted_at TIMESTAMP WITH TIME ZONE NOT NULL
);

CREATE INDEX idx_attempts_user_id   ON attempts(user_id);
CREATE INDEX idx_attempts_task_id   ON attempts(task_id);
CREATE INDEX idx_attempts_user_task ON attempts(user_id, task_id);

CREATE TABLE user_progress (
    id                 UUID                     PRIMARY KEY,
    user_id            UUID                     NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    trainer_id         UUID                     NOT NULL REFERENCES trainers(id) ON DELETE CASCADE,
    total_score        INT                      NOT NULL,
    max_possible_score INT                      NOT NULL,
    tasks_completed    INT                      NOT NULL,
    last_activity      TIMESTAMP WITH TIME ZONE NOT NULL,
    UNIQUE (user_id, trainer_id)
);

CREATE INDEX idx_progress_user_id ON user_progress(user_id);
