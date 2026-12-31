-- Города в «Сообществе». Номер города из справочника GeoNames, сам список лежит в файле cities/cities.tsv
-- внутри сервера, поэтому внешнего ключа здесь нет: город проверяет сервер перед записью

-- Пусто, если тема обо всём сразу, а не об одном городе. У комментария город тот же, что у темы
ALTER TABLE community_posts ADD COLUMN city_id INTEGER CHECK (city_id IS NULL OR topic_id IS NULL);
-- Лента одного города по порядку id
CREATE INDEX community_posts_city ON community_posts (city_id, id) WHERE city_id IS NOT NULL;

-- Свой город бегуна. Видит его только он сам
ALTER TABLE community_profiles ADD COLUMN city_id INTEGER;
