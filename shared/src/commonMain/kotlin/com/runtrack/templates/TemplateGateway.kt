package com.runtrack.templates

import com.runtrack.diary.GatewayResult
import com.runtrack.domain.template.TemplateLibrary
import com.runtrack.domain.template.WorkoutTemplate

/** Порт к серверу для раздела «Тренировки». */
interface TemplateGateway {
    suspend fun loadTemplates(): GatewayResult<TemplateLibrary>

    /** Создаёт шаблон или заменяет свой с тем же id. */
    suspend fun save(template: WorkoutTemplate): GatewayResult<WorkoutTemplate>

    suspend fun delete(id: String): GatewayResult<Unit>
}
