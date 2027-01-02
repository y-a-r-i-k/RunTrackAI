-- Личный кабинет: параметры, по которым считаются шаги и калории. Сами шаги и калории не храним:
-- они считаются из тренировки и остаются верными, когда бегун изменит вес

CREATE TABLE body_profiles (
    user_id        UUID PRIMARY KEY REFERENCES users (id) ON DELETE CASCADE,
    gender         VARCHAR(10),
    height_cm      INTEGER CHECK (height_cm > 0),
    weight_grams   INTEGER CHECK (weight_grams > 0),
    -- Пусто, если бегун её не измерял: тогда шаги считаются по росту и темпу
    step_length_cm INTEGER CHECK (step_length_cm > 0)
);

-- Раньше пол указывали при участии в рейтингах. Переносим его, чтобы не спрашивать второй раз
INSERT INTO body_profiles (user_id, gender)
SELECT user_id, gender FROM leaderboard_members WHERE gender IS NOT NULL;
ALTER TABLE leaderboard_members DROP COLUMN gender;
