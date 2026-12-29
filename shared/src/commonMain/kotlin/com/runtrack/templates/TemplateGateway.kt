package com.runtrack.templates

import com.runtrack.diary.GatewayResult
import com.runtrack.domain.template.TemplateLibrary
import com.runtrack.domain.template.WorkoutTemplate
import com.runtrack.i18n.Language

/** Порт к серверу для раздела «Тренировки». */
interface TemplateGateway {
    /** Готовые шаблоны приходят на языке [language], свои остаются такими, как их написал бегун. */
    suspend fun loadTemplates(language: Language): GatewayResult<TemplateLibrary>

    /** Создаёт шаблон или заменяет свой с тем же id. */
    suspend fun save(template: WorkoutTemplate): GatewayResult<WorkoutTemplate>

    suspend fun delete(id: String): GatewayResult<Unit>
}
