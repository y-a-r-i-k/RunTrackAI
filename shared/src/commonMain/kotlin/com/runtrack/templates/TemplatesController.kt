package com.runtrack.templates

import com.runtrack.diary.GatewayResult
import com.runtrack.domain.template.TemplateLevel
import com.runtrack.domain.template.TemplateLibrary
import com.runtrack.domain.template.WorkoutTemplate
import com.runtrack.i18n.Language
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update

/** Логика раздела «Тренировки». Устроена как DiaryController: не знает ни о Compose, ни о HTTP. */
class TemplatesController(
    private val gateway: TemplateGateway,
    /** Функция, а не значение: язык меняют, пока приложение открыто. */
    private val language: () -> Language,
) {

    private val _state = MutableStateFlow(TemplatesState())
    val state: StateFlow<TemplatesState> = _state.asStateFlow()

    fun chooseLevel(level: TemplateLevel) {
        _state.update { it.copy(level = level) }
    }

    fun open(template: WorkoutTemplate) {
        _state.update { it.copy(opened = template, error = null) }
    }

    fun close() {
        _state.update { it.copy(opened = null, error = null) }
    }

    fun startNew() = openEditor(TemplateEditor(isNew = true, TemplateForm.empty()))

    /** Меняет открытый шаблон. Готовый изменить нельзя, поэтому для него ничего не делает. */
    fun startEdit() {
        val opened = _state.value.opened ?: return
        if (_state.value.isOpenedOwn) openEditor(TemplateEditor(isNew = false, TemplateForm.edit(opened)))
    }

    /** Свой вариант открытого шаблона, готового или собственного. */
    fun startCopy() {
        val opened = _state.value.opened ?: return
        openEditor(TemplateEditor(isNew = true, TemplateForm.copyOf(opened)))
    }

    fun changeForm(change: (TemplateForm) -> TemplateForm) {
        _state.update { state ->
            // Пока идёт сохранение, форму не меняем: иначе новая правка молча пропала бы
            if (state.isBusy) state else state.copy(editor = state.editor?.let { it.copy(form = change(it.form)) }, error = null)
        }
    }

    fun closeEditor() {
        _state.update { if (it.isBusy) it else it.copy(editor = null, error = null) }
    }

    suspend fun save() = whenIdle {
        val editor = _state.value.editor ?: return@whenIdle
        when (val checked = editor.form.check()) {
            is FormResult.Invalid -> _state.update { it.copy(error = checked.reason) }
            is FormResult.Valid -> when (val result = gateway.save(checked.value)) {
                is GatewayResult.Success -> _state.update { state ->
                    state.copy(library = state.library.withOwn(result.value), opened = result.value, editor = null)
                }
                // Форма остаётся открытой: после сбоя сети не нужно вводить всё заново
                is GatewayResult.Failure -> _state.update { it.copy(error = result.reason) }
            }
        }
    }

    /** Удаляет открытый шаблон. */
    suspend fun delete() = whenIdle {
        val opened = _state.value.opened ?: return@whenIdle
        if (!_state.value.isOpenedOwn) return@whenIdle
        when (val result = gateway.delete(opened.id)) {
            is GatewayResult.Success -> _state.update { state ->
                val rest = state.library.own.filterNot { it.id == opened.id }
                state.copy(library = state.library.copy(own = rest), opened = null)
            }
            is GatewayResult.Failure -> _state.update { it.copy(error = result.reason) }
        }
    }

    suspend fun refresh() = whenIdle {
        when (val result = gateway.loadTemplates(language())) {
            is GatewayResult.Success -> _state.update { state ->
                // Открытый готовый шаблон тоже должен сменить язык
                val opened = result.value.builtIn.find { it.id == state.opened?.id } ?: state.opened
                state.copy(library = result.value, opened = opened)
            }
            is GatewayResult.Failure -> _state.update { it.copy(error = result.reason) }
        }
    }

    /** Перечитывает шаблоны на новом языке. Если идёт другой запрос, ждёт его: пропустить обновление нельзя. */
    suspend fun onLanguageChange() {
        _state.first { !it.isBusy }
        refresh()
    }

    private fun openEditor(editor: TemplateEditor) {
        _state.update { it.copy(editor = editor, error = null) }
    }

    /** Одновременно выполняется только один запрос. */
    private suspend fun whenIdle(action: suspend () -> Unit) {
        if (_state.value.isBusy) return
        _state.update { it.copy(isBusy = true, error = null) }
        try {
            action()
        } finally {
            _state.update { it.copy(isBusy = false) }
        }
    }
}

/** Изменённый шаблон остаётся на своём месте, новый встаёт в конец, как его потом отдаст сервер. */
private fun TemplateLibrary.withOwn(template: WorkoutTemplate): TemplateLibrary =
    if (own.any { it.id == template.id }) {
        copy(own = own.map { if (it.id == template.id) template else it })
    } else {
        copy(own = own + template)
    }
