-- Применённую миграцию менять нельзя: Flyway сверяет контрольную сумму.
-- Для новых изменений создаём следующий файл: V2__..., V3__...

CREATE TABLE workouts (
    id              TEXT PRIMARY KEY,
    date            DATE        NOT NULL,
    type            VARCHAR(20) NOT NULL,
    distance_meters INTEGER     NOT NULL CHECK (distance_meters > 0),
    duration_sec    INTEGER     NOT NULL CHECK (duration_sec > 0),
    feeling         INTEGER     CHECK (feeling BETWEEN 1 AND 5),
    -- Нужно, чтобы тренировки за один день шли в порядке добавления
    created_at      TIMESTAMPTZ NOT NULL DEFAULT now()
);

-- Отрезков у тренировки может быть много, поэтому они лежат в отдельной таблице
CREATE TABLE workout_segments (
    workout_id      TEXT    NOT NULL REFERENCES workouts (id) ON DELETE CASCADE,
    -- Строки в таблице не упорядочены, поэтому номер отрезка храним явно
    position        INTEGER NOT NULL,
    reps            INTEGER NOT NULL CHECK (reps > 0),
    distance_meters INTEGER NOT NULL CHECK (distance_meters > 0),
    time_sec_min    INTEGER NOT NULL CHECK (time_sec_min > 0),
    time_sec_max    INTEGER NOT NULL CHECK (time_sec_max >= time_sec_min),
    rest_sec        INTEGER NOT NULL CHECK (rest_sec >= 0),
    PRIMARY KEY (workout_id, position)
);
