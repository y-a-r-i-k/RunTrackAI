package com.runtrack.profile

import com.runtrack.diary.GatewayResult
import com.runtrack.domain.profile.BodyProfile
import com.runtrack.error.AppError
import com.runtrack.i18n.Language
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class ProfileState(
    /** null, пока не загрузился: пустую форму сохранять нельзя, она стёрла бы то, что есть на сервере. */
    val profile: BodyProfile? = null,
    val form: ProfileForm = ProfileForm(),
    val error: AppError? = null,
    val isBusy: Boolean = false,
) {
    val canSave: Boolean get() = profile != null && !isBusy && form.toProfile().let { it != null && it != profile }
}

/** Логика личного кабинета. Как и остальные контроллеры, не знает ни о Compose, ни о HTTP. */
class ProfileController(private val gateway: ProfileGateway, private val language: () -> Language) {

    private val _state = MutableStateFlow(ProfileState())
    val state: StateFlow<ProfileState> = _state.asStateFlow()

    /** Повторный вызов ничего не делает, поэтому несохранённая правка не пропадёт. */
    suspend fun load() {
        if (_state.value.profile == null) request { gateway.load() }
    }

    fun changeForm(form: ProfileForm) = _state.update { it.copy(form = form, error = null) }

    suspend fun save() {
        if (!_state.value.canSave) return
        val profile = _state.value.form.toProfile() ?: return
        request { gateway.save(profile) }
    }

    /** Одновременно выполняется только один запрос. */
    private suspend fun request(send: suspend () -> GatewayResult<BodyProfile>) {
        if (_state.value.isBusy) return
        _state.update { it.copy(isBusy = true, error = null) }
        try {
            when (val result = send()) {
                is GatewayResult.Success -> _state.update { it.copy(profile = result.value, form = ProfileForm(result.value, language())) }
                is GatewayResult.Failure -> _state.update { it.copy(error = result.reason) }
            }
        } finally {
            _state.update { it.copy(isBusy = false) }
        }
    }
}
