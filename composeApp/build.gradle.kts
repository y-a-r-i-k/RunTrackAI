import org.jetbrains.kotlin.gradle.ExperimentalWasmDsl
import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import org.jetbrains.kotlin.gradle.targets.js.webpack.KotlinWebpackConfig
import org.jetbrains.kotlin.gradle.targets.js.webpack.WebpackDevtool

plugins {
    alias(libs.plugins.kotlinMultiplatform)
    alias(libs.plugins.androidMultiplatformLibrary)
    alias(libs.plugins.composeMultiplatform)
    alias(libs.plugins.composeCompiler)
}

kotlin {
    // Библиотека с экранами. Сам APK собирает модуль androidApp
    android {
        namespace = "com.runtrack.app"
        compileSdk {
            version = release(libs.versions.android.compileSdk.get().toInt()) {
                minorApiLevel = libs.versions.android.compileSdkMinor.get().toInt()
            }
        }
        minSdk = libs.versions.android.minSdk.get().toInt()
        compilerOptions { jvmTarget = JvmTarget.JVM_11 }
        // Тесты общего кода экранов запускаются на компьютере, без эмулятора
        withHostTest {}
    }

    @OptIn(ExperimentalWasmDsl::class)
    wasmJs {
        browser {
            // Тестов UI пока нет, а запуск потребовал бы установленный Chrome
            testTask { enabled = false }
            // Порт закреплён: 8080 занимает сервер, а в CORS у него разрешён именно этот адрес
            commonWebpackConfig {
                devServer = (devServer ?: KotlinWebpackConfig.DevServer()).copy(port = 8081)
                // По умолчанию отладочная сборка собирает код через eval, а его запрещает защита от XSS в index.html
                devtool = WebpackDevtool.SOURCE_MAP
            }
        }
        binaries.executable()
    }

    sourceSets {
        commonMain.dependencies {
            implementation(project(":shared"))
            implementation(libs.compose.runtime)
            implementation(libs.compose.foundation)
            implementation(libs.compose.material3)
            implementation(libs.compose.ui)
        }
        commonTest.dependencies { implementation(libs.kotlin.test) }
        // Движок HTTP у каждой платформы свой, Ktor находит его сам
        androidMain.dependencies {
            implementation(libs.ktor.client.cio)
            // Отсюда берём обработку системной кнопки «Назад»
            implementation(libs.androidx.activity.compose)
            implementation(libs.androidx.health.connect)
        }
        wasmJsMain.dependencies { implementation(libs.ktor.client.js) }
    }
}
