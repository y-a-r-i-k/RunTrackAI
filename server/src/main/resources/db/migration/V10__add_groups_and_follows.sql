-- Группы и подписки в «Сообществе»

CREATE TABLE community_groups (
    id          BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    owner_id    UUID         NOT NULL REFERENCES community_profiles (user_id) ON DELETE CASCADE,
    name        VARCHAR(50)  NOT NULL,
    -- Название маленькими буквами, по нему ищем. Считает сервер, как и ключ ника.
    -- Длина с запасом: у редких букв маленькая форма занимает больше символов
    name_key    VARCHAR(150) NOT NULL,
    description VARCHAR(500) NOT NULL,
    -- true: вступает любой, false: каждого одобряет основатель
    is_open     BOOLEAN      NOT NULL,
    -- Скрыл модератор. Как и с темами, не удаляем, чтобы решение можно было проверить
    is_hidden   BOOLEAN      NOT NULL DEFAULT FALSE
);
CREATE INDEX community_groups_owner ON community_groups (owner_id);

-- Участники, заявки и сам основатель
CREATE TABLE community_members (
    group_id    BIGINT  NOT NULL REFERENCES community_groups (id) ON DELETE CASCADE,
    user_id     UUID    NOT NULL REFERENCES community_profiles (user_id) ON DELETE CASCADE,
    -- false: заявка ещё ждёт ответа
    is_accepted BOOLEAN NOT NULL,
    PRIMARY KEY (group_id, user_id)
);
CREATE INDEX community_members_user ON community_members (user_id);

-- Группа есть только у темы. Тема относится либо к городу, либо к группе
ALTER TABLE community_posts
    ADD COLUMN group_id BIGINT REFERENCES community_groups (id) ON DELETE CASCADE,
    ADD CHECK (group_id IS NULL OR (topic_id IS NULL AND city_id IS NULL));
CREATE INDEX community_posts_group ON community_posts (group_id, id) WHERE group_id IS NOT NULL;

CREATE TABLE community_follows (
    follower_id UUID NOT NULL REFERENCES community_profiles (user_id) ON DELETE CASCADE,
    followed_id UUID NOT NULL REFERENCES community_profiles (user_id) ON DELETE CASCADE,
    PRIMARY KEY (follower_id, followed_id)
);
CREATE INDEX community_follows_followed ON community_follows (followed_id);
