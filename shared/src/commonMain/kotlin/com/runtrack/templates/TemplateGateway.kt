package com.runtrack.templates

import com.runtrack.diary.GatewayResult
import com.runtrack.domain.template.WorkoutTemplate

/** Порт к серверу для раздела «Тренировки». */
interface TemplateGateway {
    suspend fun loadTemplates(): GatewayResult<List<WorkoutTemplate>>
}
