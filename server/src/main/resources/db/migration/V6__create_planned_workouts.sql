-- План на неделю: какой шаблон на какой день поставлен и выполнен ли он
CREATE TABLE planned_workouts (
    owner_id    UUID         NOT NULL REFERENCES users (id) ON DELETE CASCADE,
    id          VARCHAR(64)  NOT NULL,
    date        DATE         NOT NULL,
    -- Без внешнего ключа: готовые шаблоны лежат в коде, а не в базе. Свой шаблон могут удалить, план при этом остаётся
    template_id VARCHAR(64)  NOT NULL,
    title       VARCHAR(100) NOT NULL,
    is_done     BOOLEAN      NOT NULL,
    created_at  TIMESTAMPTZ  NOT NULL DEFAULT now(),
    -- id выбирает клиент. Вместе с владельцем он не может совпасть с чужим
    PRIMARY KEY (owner_id, id)
);

-- План всегда читаем по владельцу и датам одной недели
CREATE INDEX planned_workouts_owner_date ON planned_workouts (owner_id, date);
