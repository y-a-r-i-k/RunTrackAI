package com.runtrack.app

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedSecureTextField
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.runtrack.app.i18n.strings
import com.runtrack.auth.AuthState
import com.runtrack.auth.CredentialRules
import com.runtrack.error.AppError

/** Вход и регистрация на одном экране: поля одинаковые, отличается только действие. */
@Composable
internal fun AuthScreen(
    state: AuthState.SignedOut,
    languageMenu: @Composable () -> Unit,
    onSignIn: (email: String, password: String) -> Unit,
    onRegister: (email: String, password: String) -> Unit,
) {
    var isRegistration by remember { mutableStateOf(false) }
    var email by remember { mutableStateOf("") }
    // remember, а не rememberTextFieldState: второй записал бы пароль в сохранённое состояние Android
    val password = remember { TextFieldState() }
    val canSubmit = !state.isBusy && email.isNotBlank() && password.text.isNotEmpty()

    fun submit() {
        if (canSubmit) (if (isRegistration) onRegister else onSignIn)(email, password.text.toString())
    }

    CenteredScreen {
        languageMenu()
        // Поля не выключаем на время запроса: иначе после ошибки курсор пропал бы из поля пароля
        Text("RunTrack AI", style = MaterialTheme.typography.headlineMedium)
        Text(if (isRegistration) strings.signUpTitle else strings.signInTitle, style = MaterialTheme.typography.titleMedium)
        OutlinedTextField(
            value = email,
            onValueChange = { email = it },
            modifier = Modifier.fillMaxWidth(),
            label = { Text(strings.email) },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email, imeAction = ImeAction.Next),
        )
        // Отдельное поле для паролей: показывает точки вместо букв и не даёт скопировать текст
        OutlinedSecureTextField(
            state = password,
            modifier = Modifier.fillMaxWidth(),
            label = { Text(strings.password) },
            supportingText = if (isRegistration) {
                { Text(strings.passwordHint(CredentialRules.MIN_PASSWORD_LENGTH)) }
            } else {
                null
            },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Done),
            onKeyboardAction = { submit() },
        )
        state.error?.let { Text(strings.describe(it), color = MaterialTheme.colorScheme.error) }
        Button(onClick = ::submit, modifier = Modifier.fillMaxWidth(), enabled = canSubmit) {
            Text(if (isRegistration) strings.createAccount else strings.signIn)
        }
        TextButton(onClick = { isRegistration = !isRegistration }, enabled = !state.isBusy) {
            Text(if (isRegistration) strings.haveAccount else strings.noAccount)
        }
    }
}

@Composable
internal fun LoadingScreen() = CenteredScreen { CircularProgressIndicator() }

@Composable
internal fun CheckFailedScreen(error: AppError, onRetry: () -> Unit) = CenteredScreen {
    Text("RunTrack AI", style = MaterialTheme.typography.headlineMedium)
    Text(strings.describe(error))
    Button(onClick = onRetry) { Text(strings.refresh) }
}

@Composable
private fun CenteredScreen(content: @Composable () -> Unit) {
    Surface(Modifier.fillMaxSize()) {
        Box(Modifier.safeDrawingPadding(), contentAlignment = Alignment.Center) {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()).padding(16.dp).widthIn(max = 400.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) { content() }
        }
    }
}
