# RunTrack AI

Приложение для бегунов: дневник тренировок, маршруты и ИИ-анализ. Android и Web на Compose Multiplatform, сервер на Ktor.

## Что сделано

- **`shared`**: модели тренировки и маршрута, расчёт дистанции, времени и темпа, интерфейс ИИ-парсера `WorkoutParser`.
- **`server`**: REST API, аккаунты и тренировки хранятся в PostgreSQL или в памяти. Каждый видит только свои тренировки. Разбирает фразы вида «6x200 по 29, отдых 2 мин» по шаблону или через Ollama.
- **Импорт GPX** в Web: сервер проверяет содержимое файла, считает дистанцию и время, бегун подтверждает и сохраняет. Принимается только GPX до 10 МБ, сам файл не хранится. Форматы включает `IMPORT_FORMATS`, но только из списка `TrackFormat`, для которого есть проверка содержимого.
- **`composeApp`** и **`androidApp`**: общие экраны для Web и Android: регистрация и вход, ввод фразы, проверка разбора, сохранение и список тренировок с сервера.
- Тесты, `docker-compose.yml` с PostgreSQL и Ollama, сборка на GitHub Actions.

## Раздел «Статистика»

Объём и темп по неделям за 4, 12 или 26 недель и сравнение с предыдущим таким же периодом. Всё считает обычный код (`TrainingStatistics.kt`) из тренировок дневника. Темп считается без интервальных тренировок, потому что в их время входит отдых.

## Раздел «Тренировки»

Готовые шаблоны лежат в коде (`BuiltInTemplates.kt`), собственные в базе, каждый видит только свои. `GET /templates` отдаёт и те и другие, `PUT /templates/{id}` создаёт или меняет свой шаблон, `DELETE /templates/{id}` удаляет. Готовый шаблон можно скопировать к себе и изменить копию.

## Безопасность

- Пароль хранится только как хеш PBKDF2 с солью, токен входа только как хеш SHA-256.
- Токен лежит в cookie `HttpOnly` и `SameSite=Strict`: скрипты страницы его не видят, чужие сайты не могут им воспользоваться.
- Число попыток входа, размер запроса и все значения полей ограничены, SQL-запросы параметризованы.
- При публикации нужен HTTPS (`WEB_ORIGIN=https://...`), а Web и сервер должны быть на одном домене, например `app.example.com` и `api.example.com`.

## Запуск

Нужны JDK 17+ и Android SDK.

```bash
./gradlew :server:run                               # сервер на http://localhost:8080
./gradlew :composeApp:wasmJsBrowserDevelopmentRun   # Web на http://localhost:8081
./gradlew :androidApp:installDebug                  # Android, эмулятор
```

```bash
curl http://localhost:8080/health

# Маршруты /workouts работают после входа: -c сохраняет cookie, -b отправляет её
curl -c cookies.txt -X POST http://localhost:8080/auth/register \
  -H "Content-Type: application/json" \
  -d '{"email": "runner@example.com", "password": "correct horse"}'

curl -b cookies.txt -X POST http://localhost:8080/workouts/parse \
  -H "Content-Type: application/json" \
  -d '{"text": "6x200 по 29, отдых 2 мин"}'
```

Клиентам нужен запущенный сервер. Если Web открыт по другому адресу, задайте его серверу в `WEB_ORIGIN`.

По умолчанию сервер хранит всё в памяти, и после перезапуска аккаунты и тренировки пропадают. Чтобы они сохранялись, нужен Docker:

```bash
cp .env.example .env                    # задайте в .env свой пароль
docker compose up -d --wait postgres    # база в Docker
set -a; source .env; set +a             # передать настройки серверу (в IDEA: поле Environment variables)
./gradlew :server:run
```

Таблицы создаются сами при запуске сервера: миграции лежат в `server/src/main/resources/db/migration`. Тесты поднимают отдельную базу в Docker, а без него пропускают проверки PostgreSQL.

По умолчанию ИИ не нужен. Чтобы включить Ollama, задайте `AI_PARSER=ollama`, а при необходимости `OLLAMA_URL` и `OLLAMA_MODEL`.
