-- Чаты городов. Сообщение чата лежит там же, где темы и комментарии: удаление, жалобы и модерация у них общие

-- Город, в чат которого написано сообщение. Не путать с city_id: тот говорит, о каком городе тема
ALTER TABLE community_posts ADD COLUMN chat_city_id INTEGER;

-- Запись теперь бывает трёх видов: тема (есть заголовок), комментарий (есть тема), сообщение чата (есть чат).
-- Ровно один признак из трёх должен быть заполнен. Прежняя проверка из V7 знала только два вида
ALTER TABLE community_posts DROP CONSTRAINT community_posts_check;
ALTER TABLE community_posts ADD CONSTRAINT community_posts_kind CHECK (num_nonnulls(title, topic_id, chat_city_id) = 1);

-- Сообщения одного чата по порядку id
CREATE INDEX community_posts_chat ON community_posts (chat_city_id, id) WHERE chat_city_id IS NOT NULL;
