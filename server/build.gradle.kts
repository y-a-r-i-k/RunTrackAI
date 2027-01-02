plugins {
    alias(libs.plugins.kotlinJvm)
    alias(libs.plugins.kotlinSerialization)
    application
}

application {
    mainClass = "com.runtrack.server.ApplicationKt"
}

dependencies {
    implementation(project(":shared"))

    implementation(libs.ktor.server.core)
    implementation(libs.ktor.server.netty)
    implementation(libs.ktor.server.content.negotiation)
    implementation(libs.ktor.server.status.pages)
    implementation(libs.ktor.server.cors)
    // Проверка входа, ограничение числа попыток и размера запроса
    implementation(libs.ktor.server.auth)
    implementation(libs.ktor.server.rate.limit)
    implementation(libs.ktor.server.body.limit)
    // Живой чат: сервер сам сообщает открытому приложению о новых сообщениях
    implementation(libs.ktor.server.sse)
    implementation(libs.ktor.serialization.kotlinx.json)
    implementation(libs.logback.classic)

    // HTTP-клиент нужен адаптерам внешних сервисов: Ollama и OpenRouteService
    implementation(libs.ktor.client.core)
    implementation(libs.ktor.client.cio)
    implementation(libs.ktor.client.content.negotiation)

    // Exposed пишет запросы, Flyway создаёт таблицы, драйвер соединяет их с PostgreSQL
    implementation(libs.exposed.jdbc)
    implementation(libs.exposed.kotlin.datetime)
    implementation(libs.flyway.core)
    implementation(libs.postgresql)
    // Поддержка PostgreSQL во Flyway: в коде не вызывается, нужна только при запуске
    runtimeOnly(libs.flyway.database.postgresql)

    testImplementation(libs.kotlin.test)
    testImplementation(libs.ktor.server.test.host)
    testImplementation(libs.ktor.client.mock)
    // Поднимает для тестов отдельный PostgreSQL в Docker и удаляет его после них
    testImplementation(libs.testcontainers.postgresql)
}

tasks.test {
    useJUnitPlatform()
}
