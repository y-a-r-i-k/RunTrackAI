-- Копия плана, по которому бежали. Не ссылка на шаблон: его могут изменить или удалить, а сравнение должно остаться
ALTER TABLE workouts ADD COLUMN plan_title VARCHAR(100);

CREATE TABLE workout_plan_series (
    workout_id      TEXT    NOT NULL REFERENCES workouts (id) ON DELETE CASCADE,
    position        INTEGER NOT NULL,
    reps            INTEGER NOT NULL CHECK (reps > 0),
    distance_meters INTEGER NOT NULL CHECK (distance_meters > 0),
    rest_sec        INTEGER NOT NULL CHECK (rest_sec >= 0),
    PRIMARY KEY (workout_id, position)
);

-- Время каждого повтора по порядку. Пустой массив, если бегун назвал только общее время.
-- Отдельная таблица не нужна: эти числа всегда читаются вместе со своей серией
ALTER TABLE workout_segments ADD COLUMN rep_times_sec INTEGER[] NOT NULL DEFAULT '{}';
