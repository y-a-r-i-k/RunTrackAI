package com.runtrack.app

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import com.runtrack.app.i18n.strings
import com.runtrack.domain.profile.BodyProfile
import com.runtrack.domain.profile.Gender
import com.runtrack.profile.ProfileController
import com.runtrack.profile.ProfileForm
import kotlinx.coroutines.launch

/** «Личный кабинет» в «Настройках»: параметры, по которым считаются шаги и калории. */
@Composable
internal fun ProfileCard(controller: ProfileController) {
    val state by controller.state.collectAsState()
    val scope = rememberCoroutineScope()
    val words = strings.profile
    val form = state.form
    // Если при входе не было связи, пробуем ещё раз при открытии «Настроек»
    LaunchedEffect(controller) { controller.load() }

    SettingsCard(words.title) {
        Text(words.hint, color = MaterialTheme.colorScheme.onSurfaceVariant)
        state.error?.let { Text(strings.describe(it), color = MaterialTheme.colorScheme.error) }
        // Пока профиль не загрузился, править нечего: пустые поля выглядели бы как стёртые
        if (state.profile == null) return@SettingsCard

        Text(words.gender, style = MaterialTheme.typography.titleSmall)
        Choice(listOf(null) + Gender.entries, form.gender, { words.genderTitle(it) }) { controller.changeForm(form.copy(gender = it)) }
        Text(strings.leaderboard.genderHint, style = MaterialTheme.typography.bodySmall)

        val grams = BodyProfile.WEIGHT_GRAMS
        NumberField(words.height, form.height, form.isHeightValid, state.isBusy, BodyProfile.HEIGHT_CM) { controller.changeForm(form.copy(height = it)) }
        NumberField(words.weight, form.weight, form.isWeightValid, state.isBusy, grams.first / 1000..grams.last / 1000) {
            controller.changeForm(form.copy(weight = it))
        }
        NumberField(words.stepLength, form.stepLength, form.isStepLengthValid, state.isBusy, BodyProfile.STEP_LENGTH_CM, words.stepLengthHint) {
            controller.changeForm(form.copy(stepLength = it))
        }
        Button(onClick = { scope.launch { controller.save() } }, enabled = state.canSave) { Text(strings.save) }
    }
}

@Composable
private fun NumberField(
    label: String,
    value: String,
    isValid: Boolean,
    isBusy: Boolean,
    limits: IntRange,
    hint: String? = null,
    onChange: (String) -> Unit,
) {
    val note = if (isValid) hint else strings.profile.limits(limits.first, limits.last)
    OutlinedTextField(
        value = value,
        onValueChange = { onChange(it.take(ProfileForm.MAX_FIELD_LENGTH)) },
        modifier = Modifier.fillMaxWidth(),
        // Ответ сервера заменит форму, и набранное во время сохранения пропало бы
        enabled = !isBusy,
        label = { Text(label) },
        supportingText = note?.let { { Text(it) } },
        isError = !isValid,
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
    )
}
