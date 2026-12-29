package com.runtrack.templates

import com.runtrack.diary.GatewayResult
import com.runtrack.domain.template.TemplateLevel
import com.runtrack.domain.template.WorkoutTemplate
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/** Логика раздела «Тренировки». Устроена как DiaryController: не знает ни о Compose, ни о HTTP. */
class TemplatesController(private val gateway: TemplateGateway) {

    private val _state = MutableStateFlow(TemplatesState())
    val state: StateFlow<TemplatesState> = _state.asStateFlow()

    fun chooseLevel(level: TemplateLevel) {
        _state.update { it.copy(level = level) }
    }

    fun open(template: WorkoutTemplate) {
        _state.update { it.copy(opened = template) }
    }

    fun close() {
        _state.update { it.copy(opened = null) }
    }

    suspend fun refresh() {
        if (_state.value.isBusy) return
        _state.update { it.copy(isBusy = true, error = null) }
        try {
            when (val result = gateway.loadTemplates()) {
                is GatewayResult.Success -> _state.update { it.copy(templates = result.value) }
                is GatewayResult.Failure -> _state.update { it.copy(error = result.reason) }
            }
        } finally {
            _state.update { it.copy(isBusy = false) }
        }
    }
}
