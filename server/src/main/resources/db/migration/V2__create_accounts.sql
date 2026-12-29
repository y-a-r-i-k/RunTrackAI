-- Идентификаторы создаёт сервер: случайный UUID нельзя угадать перебором, как номер 1, 2, 3
CREATE TABLE users (
    id            UUID PRIMARY KEY,
    -- Сервер приводит почту к нижнему регистру. База это перепроверяет,
    -- иначе Anna@mail.ru и anna@mail.ru стали бы двумя аккаунтами
    email         VARCHAR(254) NOT NULL UNIQUE CHECK (email = lower(email)),
    -- Только хеш, самого пароля в базе нет. NULL у тех, кто войдёт через Google и пароль не задавал
    password_hash TEXT,
    created_at    TIMESTAMPTZ  NOT NULL DEFAULT now()
);

-- Задел под вход через Google: внешний аккаунт, привязанный к нашему пользователю.
-- subject это постоянный номер пользователя у провайдера. Почта для этого не годится: её можно сменить
CREATE TABLE user_identities (
    provider VARCHAR(20)  NOT NULL,
    subject  VARCHAR(255) NOT NULL,
    user_id  UUID         NOT NULL REFERENCES users (id) ON DELETE CASCADE,
    PRIMARY KEY (provider, subject)
);
CREATE INDEX user_identities_user_id ON user_identities (user_id);

-- Кто сейчас вошёл. Вместо токена храним его хеш: украденная копия базы не даст войти в чужой аккаунт
CREATE TABLE sessions (
    token_hash VARCHAR(64) PRIMARY KEY,
    user_id    UUID        NOT NULL REFERENCES users (id) ON DELETE CASCADE,
    expires_at TIMESTAMPTZ NOT NULL
);
CREATE INDEX sessions_user_id ON sessions (user_id);

-- У тренировок, сохранённых до аккаунтов, владельца нет: они остаются в базе, но никому не видны
ALTER TABLE workouts ADD COLUMN owner_id UUID REFERENCES users (id) ON DELETE CASCADE;
CREATE INDEX workouts_owner_id ON workouts (owner_id);
