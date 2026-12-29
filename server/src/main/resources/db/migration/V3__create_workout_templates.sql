-- Собственные шаблоны бегунов. Готовые лежат в коде (BuiltInTemplates.kt): они у всех одинаковые.

CREATE TABLE workout_templates (
    id          VARCHAR(64)  PRIMARY KEY,
    -- Вместе с пользователем удаляются и его шаблоны
    owner_id    UUID         NOT NULL REFERENCES users (id) ON DELETE CASCADE,
    title       VARCHAR(100) NOT NULL,
    description VARCHAR(500) NOT NULL,
    category    VARCHAR(20)  NOT NULL,
    level       VARCHAR(20)  NOT NULL,
    created_at  TIMESTAMPTZ  NOT NULL DEFAULT now()
);

-- Шаблоны всегда ищем по владельцу. Без индекса база просматривала бы всю таблицу
CREATE INDEX workout_templates_owner_id ON workout_templates (owner_id);

CREATE TABLE workout_template_steps (
    template_id VARCHAR(64)  NOT NULL REFERENCES workout_templates (id) ON DELETE CASCADE,
    position    INTEGER      NOT NULL,
    title       VARCHAR(100) NOT NULL,
    amount      INTEGER      NOT NULL CHECK (amount > 0),
    unit        VARCHAR(20)  NOT NULL,
    reps        INTEGER      NOT NULL CHECK (reps > 0),
    rest_sec    INTEGER      NOT NULL CHECK (rest_sec >= 0),
    hint        VARCHAR(500) NOT NULL,
    PRIMARY KEY (template_id, position)
);
