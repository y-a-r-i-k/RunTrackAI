-- «Сообщество»: ники, темы с комментариями, жалобы и блокировки

-- Отдельно от users: ник видят все, а почту и хеш пароля никто. Пока ника нет, нет и строки
CREATE TABLE community_profiles (
    user_id           UUID PRIMARY KEY REFERENCES users (id) ON DELETE CASCADE,
    nickname          VARCHAR(20) NOT NULL,
    -- Ник маленькими буквами. Уникальность проверяем по нему: Anna и anna один и тот же человек.
    -- Считает его сервер, а не lower() в базе: та зависит от языка, с которым создана база
    nickname_key      VARCHAR(40) NOT NULL UNIQUE,
    is_banned         BOOLEAN     NOT NULL DEFAULT FALSE,
    -- Ник получают вместе с согласием с правилами
    rules_accepted_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

-- Тема и комментарий в одной таблице: удаление, жалоба и модерация у них одинаковые.
-- У комментария есть topic_id, у темы есть заголовок
CREATE TABLE community_posts (
    id         BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    topic_id   BIGINT        REFERENCES community_posts (id) ON DELETE CASCADE,
    author_id  UUID          NOT NULL REFERENCES community_profiles (user_id) ON DELETE CASCADE,
    title      VARCHAR(100),
    text       VARCHAR(4000) NOT NULL,
    created_at TIMESTAMPTZ   NOT NULL,
    -- Скрыл модератор. Не удаляем, чтобы решение можно было проверить
    is_hidden  BOOLEAN       NOT NULL DEFAULT FALSE,
    CHECK ((topic_id IS NULL) = (title IS NOT NULL))
);
-- Список тем (topic_id пустой) и комментарии одной темы, и то и другое по порядку id
CREATE INDEX community_posts_topic ON community_posts (topic_id, id);
CREATE INDEX community_posts_author ON community_posts (author_id);

CREATE TABLE community_reports (
    post_id     BIGINT      NOT NULL REFERENCES community_posts (id) ON DELETE CASCADE,
    reporter_id UUID        NOT NULL REFERENCES users (id) ON DELETE CASCADE,
    reason      VARCHAR(20) NOT NULL,
    -- Один человек не накрутит сто жалоб на одну запись
    PRIMARY KEY (post_id, reporter_id)
);

CREATE TABLE community_blocks (
    blocker_id UUID NOT NULL REFERENCES users (id) ON DELETE CASCADE,
    blocked_id UUID NOT NULL REFERENCES community_profiles (user_id) ON DELETE CASCADE,
    PRIMARY KEY (blocker_id, blocked_id)
);
