package com.runtrack.app

import androidx.compose.runtime.Composable

// Health Connect есть только на Android
@Composable
internal actual fun rememberPhoneSource(): PhoneSource? = null
