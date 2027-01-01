package com.runtrack.android

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.runtrack.app.HealthPrivacyScreen

/** Открывается системой из запроса доступа к Health Connect и объясняет, зачем он нужен. */
class HealthPrivacyActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContent { HealthPrivacyScreen(onClose = ::finish) }
    }
}
