# RunTrack AI

Приложение для бегунов: дневник тренировок, маршруты и ИИ-анализ. Android и Web на Compose Multiplatform, сервер на Ktor.

## Что сделано

- **`shared`**: модели тренировки и маршрута, расчёт дистанции, времени и темпа, интерфейс ИИ-парсера `WorkoutParser`.
- **`server`**: REST API, тренировки хранятся в PostgreSQL или в памяти. Разбирает фразы вида «6x200 по 29, отдых 2 мин» по шаблону или через Ollama.
- **Импорт GPX** в Web: сервер проверяет содержимое файла, считает дистанцию и время, бегун подтверждает и сохраняет. Принимается только GPX до 10 МБ, сам файл не хранится.
- **`composeApp`** и **`androidApp`**: общий экран для Web и Android: ввод фразы, проверка разбора, сохранение и список тренировок с сервера.
- Тесты, `docker-compose.yml` с PostgreSQL и Ollama, сборка на GitHub Actions.

## Запуск

Нужны JDK 17+ и Android SDK.

```bash
./gradlew :server:run                               # сервер на http://localhost:8080
./gradlew :composeApp:wasmJsBrowserDevelopmentRun   # Web на http://localhost:8081
./gradlew :androidApp:installDebug                  # Android, эмулятор
```

```bash
curl http://localhost:8080/health

curl -X POST http://localhost:8080/workouts/parse \
  -H "Content-Type: application/json" \
  -d '{"text": "6x200 по 29, отдых 2 мин"}'
```

Клиентам нужен запущенный сервер. Если Web открыт по другому адресу, задайте его серверу в `WEB_ORIGIN`.

По умолчанию сервер хранит тренировки в памяти, и после перезапуска список пуст. Чтобы они сохранялись, нужен Docker:

```bash
cp .env.example .env                    # задайте в .env свой пароль
docker compose up -d --wait postgres    # база в Docker
set -a; source .env; set +a             # передать настройки серверу (в IDEA: поле Environment variables)
./gradlew :server:run
```

Таблицы создаются сами при запуске сервера: миграции лежат в `server/src/main/resources/db/migration`. Тесты поднимают отдельную базу в Docker, а без него пропускают проверки PostgreSQL.

По умолчанию ИИ не нужен. Чтобы включить Ollama, задайте `AI_PARSER=ollama`, а при необходимости `OLLAMA_URL` и `OLLAMA_MODEL`.
