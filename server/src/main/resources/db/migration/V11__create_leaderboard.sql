-- Рейтинги: что сервер сам прочитал из файла пробежки, кто участвует и жалобы

-- Итоги из файла с GPS. Тренировку присылает приложение, и цифры в ней можно подменить,
-- поэтому рейтинг берёт числа отсюда. Координат здесь нет: от них остался только город
CREATE TABLE imported_runs (
    -- Тот же id получит тренировка, когда бегун её сохранит. Внешнего ключа нет: файл разбирают раньше
    id              TEXT PRIMARY KEY,
    owner_id        UUID        NOT NULL REFERENCES users (id) ON DELETE CASCADE,
    -- По началу и концу узнаём одну и ту же пробежку, загруженную дважды. Другим их не показываем
    started_at      TIMESTAMPTZ NOT NULL,
    ended_at        TIMESTAMPTZ NOT NULL,
    date            DATE        NOT NULL,
    distance_meters INTEGER     NOT NULL CHECK (distance_meters > 0),
    -- Номер из cities.tsv, как в «Сообществе». Пусто, если рядом нет ни одного города
    city_id         INTEGER,
    -- Пробежка не в самом городе, а в его окрестностях
    is_outside      BOOLEAN     NOT NULL,
    -- Лучшее время внутри пробежки. Пусто, если она короче
    best_5k_sec     INTEGER CHECK (best_5k_sec > 0),
    best_10k_sec    INTEGER CHECK (best_10k_sec > 0),
    created_at      TIMESTAMPTZ NOT NULL DEFAULT now()
);
CREATE INDEX imported_runs_owner ON imported_runs (owner_id);
CREATE INDEX imported_runs_city ON imported_runs (city_id, date);

-- Ссылка на профиль, а не на users: без ника участвовать нельзя
CREATE TABLE leaderboard_members (
    user_id        UUID PRIMARY KEY REFERENCES community_profiles (user_id) ON DELETE CASCADE,
    is_participant BOOLEAN NOT NULL,
    gender         VARCHAR(10),
    -- Ставит модератор. Строка остаётся и после выхода из рейтинга, чтобы решение нельзя было обойти
    is_excluded    BOOLEAN NOT NULL DEFAULT FALSE
);

CREATE TABLE leaderboard_reports (
    runner_id   UUID NOT NULL REFERENCES leaderboard_members (user_id) ON DELETE CASCADE,
    reporter_id UUID NOT NULL REFERENCES users (id) ON DELETE CASCADE,
    -- Один человек не накрутит сто жалоб на одного бегуна
    PRIMARY KEY (runner_id, reporter_id)
);
