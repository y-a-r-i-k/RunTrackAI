package com.runtrack.analysis

import com.runtrack.domain.model.DistanceUnit
import com.runtrack.domain.model.WORKOUT_YEARS
import com.runtrack.domain.model.isWorkoutId
import com.runtrack.i18n.Language
import kotlinx.datetime.LocalDate
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/** Что объяснить. Только указатель: сами тренировки сервер берёт из своей базы, поэтому подсунуть ИИ чужой текст нельзя. */
@Serializable
sealed interface AnalysisSubject {
    @Serializable
    @SerialName("workout")
    data class OneWorkout(val id: String) : AnalysisSubject {
        init {
            require(isWorkoutId(id)) { "Недопустимый id тренировки" }
        }
    }

    /** Неделя, в которую входит [day]. [today] нужен, чтобы знать, закончилась ли она. */
    @Serializable
    @SerialName("week")
    data class Week(val day: LocalDate, val today: LocalDate) : AnalysisSubject {
        init {
            require(day.year in WORKOUT_YEARS && today.year in WORKOUT_YEARS) { "Недопустимая дата" }
        }
    }
}

/** Тело POST /analysis. Лежит в shared, чтобы клиент и сервер не разошлись в формате. */
@Serializable
data class AnalysisRequest(val subject: AnalysisSubject, val language: Language, val unit: DistanceUnit)
