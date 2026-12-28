import org.jetbrains.kotlin.gradle.ExperimentalWasmDsl
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.kotlinMultiplatform)
    alias(libs.plugins.androidMultiplatformLibrary)
    alias(libs.plugins.kotlinSerialization)
}

kotlin {
    // Для сервера на Ktor
    jvm()

    // Для Android-клиента
    android {
        namespace = "com.runtrack.shared"
        compileSdk {
            version = release(libs.versions.android.compileSdk.get().toInt()) {
                minorApiLevel = libs.versions.android.compileSdkMinor.get().toInt()
            }
        }
        minSdk = libs.versions.android.minSdk.get().toInt()
        compilerOptions { jvmTarget = JvmTarget.JVM_11 }
    }

    // Для Web-клиента
    @OptIn(ExperimentalWasmDsl::class)
    wasmJs {
        browser {
            // Логика общая, её достаточно проверить на JVM: так сборке не нужен установленный Chrome
            testTask { enabled = false }
        }
    }

    sourceSets {
        commonMain.dependencies {
            // api, а не implementation: LocalDate есть в публичной модели Workout,
            // поэтому тип должен быть виден и серверу, и клиентам
            api(libs.kotlinx.datetime)
            implementation(libs.kotlinx.serialization.json)
            // api: клиенты сами создают HttpClient, потому что движок у каждой платформы свой
            api(libs.ktor.client.core)
            implementation(libs.ktor.client.content.negotiation)
            implementation(libs.ktor.serialization.kotlinx.json)
        }
        commonTest.dependencies {
            implementation(libs.kotlin.test)
            implementation(libs.kotlinx.coroutines.test)
            implementation(libs.ktor.client.mock)
        }
    }
}
