# RunTrack AI

Приложение для бегунов: дневник тренировок, маршруты и ИИ-анализ. Android и Web на Compose Multiplatform, сервер на Ktor.

## Что сделано

- **`shared`**: модели тренировки и маршрута, расчёт дистанции, времени и темпа, интерфейс ИИ-парсера `WorkoutParser`.
- **`server`**: REST API с хранением в памяти. Разбирает фразы вида «6x200 по 29, отдых 2 мин» по шаблону или через Ollama.
- **`composeApp`** и **`androidApp`**: общий экран со списком тренировок для Web и Android, пока на примерах данных.
- Тесты, `docker-compose.yml` с PostgreSQL и Ollama, сборка на GitHub Actions.

PostgreSQL к серверу, а клиенты к API ещё не подключены.

## Запуск

Нужны JDK 17+ и Android SDK.

```bash
./gradlew :server:run                               # сервер на http://localhost:8080
./gradlew :composeApp:wasmJsBrowserDevelopmentRun   # Web
./gradlew :androidApp:installDebug                  # Android
```

```bash
curl http://localhost:8080/health

curl -X POST http://localhost:8080/workouts/parse \
  -H "Content-Type: application/json" \
  -d '{"text": "6x200 по 29, отдых 2 мин"}'
```

По умолчанию ИИ не нужен. Чтобы включить Ollama, задайте `AI_PARSER=ollama`, а при необходимости `OLLAMA_URL` и `OLLAMA_MODEL`.
