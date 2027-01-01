package com.runtrack.app

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.os.RemoteException
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.core.net.toUri
import androidx.health.connect.client.HealthConnectClient
import androidx.health.connect.client.PermissionController
import androidx.health.connect.client.permission.HealthPermission
import androidx.health.connect.client.records.DistanceRecord
import androidx.health.connect.client.records.ExerciseSegment
import androidx.health.connect.client.records.ExerciseSessionRecord
import androidx.health.connect.client.request.AggregateRequest
import androidx.health.connect.client.request.ReadRecordsRequest
import androidx.health.connect.client.time.TimeRangeFilter
import com.runtrack.domain.integration.RecordedRun
import com.runtrack.domain.integration.SourceProblem
import com.runtrack.domain.integration.SourceResult
import com.runtrack.domain.integration.TimeSpan
import java.io.IOException
import kotlin.coroutines.cancellation.CancellationException
import kotlin.time.Instant
import kotlin.time.toJavaInstant
import kotlin.time.toKotlinInstant
import kotlinx.datetime.toKotlinUtcOffset

@Composable
internal actual fun rememberPhoneSource(): PhoneSource? {
    val context = LocalContext.current.applicationContext
    // SDK_UNAVAILABLE значит, что поставить Health Connect нельзя, например на Android 8
    return remember(context) {
        if (HealthConnectClient.getSdkStatus(context) == HealthConnectClient.SDK_UNAVAILABLE) null else HealthConnectSource(context)
    }
}

/** Просим только чтение и только то, без чего пробежку не записать: тренировки и дистанцию. */
private val permissions = setOf(
    HealthPermission.getReadPermission(ExerciseSessionRecord::class),
    HealthPermission.getReadPermission(DistanceRecord::class),
)

private val runningTypes = setOf(
    ExerciseSessionRecord.EXERCISE_TYPE_RUNNING,
    ExerciseSessionRecord.EXERCISE_TYPE_RUNNING_TREADMILL,
)

/**
 * Адаптер Health Connect: общее хранилище Android, куда пишут часы и беговые приложения.
 * Только читает и переводит записи в [RecordedRun], все решения о них принимает общий код.
 */
private class HealthConnectSource(private val context: Context) : PhoneSource {

    // Проверяем каждый раз: Health Connect могли поставить или удалить, пока приложение открыто
    private val isInstalled: Boolean
        get() = HealthConnectClient.getSdkStatus(context) == HealthConnectClient.SDK_AVAILABLE

    override suspend fun loadRuns(since: Instant): SourceResult {
        if (!isInstalled) return SourceResult.Failure(SourceProblem.NOT_INSTALLED)
        return try {
            val client = HealthConnectClient.getOrCreate(context)
            // Доступ могли отозвать в настройках, поэтому спрашиваем систему, а не помним прошлый ответ
            if (client.permissionController.getGrantedPermissions().containsAll(permissions)) {
                SourceResult.Success(client.runsSince(since))
            } else {
                SourceResult.Failure(SourceProblem.NO_ACCESS)
            }
        } catch (_: SecurityException) {
            SourceResult.Failure(SourceProblem.NO_ACCESS)
        } catch (_: IOException) {
            SourceResult.Failure(SourceProblem.READ_FAILED)
        } catch (_: RemoteException) {
            SourceResult.Failure(SourceProblem.READ_FAILED)
        } catch (e: IllegalStateException) {
            // Отмена корутины это тоже IllegalStateException, её глотать нельзя
            if (e is CancellationException) throw e
            SourceResult.Failure(SourceProblem.READ_FAILED)
        }
    }

    private suspend fun HealthConnectClient.runsSince(since: Instant): List<RecordedRun> {
        val sessions = mutableListOf<ExerciseSessionRecord>()
        var pageToken: String? = null
        // Записи приходят страницами, пустой токен значит, что страница последняя
        do {
            val page = readRecords(
                ReadRecordsRequest(ExerciseSessionRecord::class, TimeRangeFilter.after(since.toJavaInstant()), pageToken = pageToken),
            )
            sessions += page.records
            pageToken = page.pageToken
        } while (!pageToken.isNullOrEmpty())
        return sessions.filter { it.exerciseType in runningTypes }.map { it.toRecordedRun(distanceOf(it)) }
    }

    /** Дистанция хранится отдельно от тренировки, кусками. Берём куски того же приложения, чтобы не прибавить шаги с телефона. */
    private suspend fun HealthConnectClient.distanceOf(session: ExerciseSessionRecord): Double? = aggregate(
        AggregateRequest(
            metrics = setOf(DistanceRecord.DISTANCE_TOTAL),
            timeRangeFilter = TimeRangeFilter.between(session.startTime, session.endTime),
            dataOriginFilter = setOf(session.metadata.dataOrigin),
        ),
    )[DistanceRecord.DISTANCE_TOTAL]?.inMeters

    private fun ExerciseSessionRecord.toRecordedRun(distanceMeters: Double?) = RecordedRun(
        recordId = metadata.id,
        startedAt = startTime.toKotlinInstant(),
        endedAt = endTime.toKotlinInstant(),
        pauses = segments
            .filter { it.segmentType == ExerciseSegment.EXERCISE_SEGMENT_TYPE_PAUSE }
            .map { TimeSpan(it.startTime.toKotlinInstant(), it.endTime.toKotlinInstant()) },
        distanceMeters = distanceMeters,
        utcOffset = startZoneOffset?.toKotlinUtcOffset(),
    )

    @Composable
    override fun rememberAccessRequest(onAnswer: () -> Unit): () -> Unit {
        val launcher = rememberLauncherForActivityResult(PermissionController.createRequestPermissionResultContract()) { onAnswer() }
        return { launcher.launch(permissions) }
    }

    override fun openSettings() {
        val intent = if (isInstalled) {
            Intent(HealthConnectClient.ACTION_HEALTH_CONNECT_SETTINGS)
        } else {
            Intent(Intent.ACTION_VIEW, "market://details?id=com.google.android.apps.healthdata".toUri())
        }
        try {
            // Контекст приложения, а не экрана, поэтому Android требует этот флаг
            context.startActivity(intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        } catch (_: ActivityNotFoundException) {
            // На телефоне без Google Play открывать нечего, что делать, уже написано на экране
        }
    }
}
