package com.runtrack.diary

import com.runtrack.domain.ai.WorkoutParser
import com.runtrack.domain.gpx.GpxImportResult
import com.runtrack.domain.gpx.TrackFormat
import com.runtrack.domain.model.Workout
import com.runtrack.error.AppError

/**
 * Порт к серверу: всё, что нужно дневнику, без знания о HTTP.
 * Разбор фразы унаследован от WorkoutParser: для клиента сервер это ещё одна реализация того же порта.
 */
interface WorkoutGateway : WorkoutParser {
    suspend fun loadAll(): GatewayResult<List<Workout>>
    /** Создаёт тренировку, а если такой id уже есть, заменяет её. */
    suspend fun save(workout: Workout): GatewayResult<Workout>
    suspend fun delete(id: String): GatewayResult<Unit>

    /** Проверяет и разбирает файл, но ничего не сохраняет. */
    suspend fun importTrack(format: TrackFormat, bytes: ByteArray): GpxImportResult
}

/** Недоступный сервер для клиента обычная ситуация, поэтому это значение, а не исключение. */
sealed interface GatewayResult<out T> {
    data class Success<T>(val value: T) : GatewayResult<T>
    data class Failure(val reason: AppError) : GatewayResult<Nothing>
}
