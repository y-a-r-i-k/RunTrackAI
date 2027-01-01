-- Цель бегуна по дистанции. Прогресс не храним: он считается из тренировок и всегда свежий
CREATE TABLE goals (
    owner_id        UUID        NOT NULL REFERENCES users (id) ON DELETE CASCADE,
    period          VARCHAR(20) NOT NULL,
    distance_meters INTEGER     NOT NULL CHECK (distance_meters > 0),
    -- Второй цели на ту же неделю или месяц не может быть, за этим следит сама база
    PRIMARY KEY (owner_id, period)
);
