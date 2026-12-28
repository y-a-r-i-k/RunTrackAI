package com.runtrack.android

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.runtrack.app.App

/** Точка входа Android-клиента: показывает тот же экран App(), что и Web. */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        // 10.0.2.2: так эмулятор видит компьютер, на котором запущен. localhost внутри него это он сам
        setContent { App(serverUrl = "http://10.0.2.2:8080") }
    }
}
