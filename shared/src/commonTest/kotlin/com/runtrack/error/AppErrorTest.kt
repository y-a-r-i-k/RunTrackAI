package com.runtrack.error

import com.runtrack.network.ErrorResponse
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.serialization.json.Json

class AppErrorTest {
    @Test
    fun errorTravelsAsCodeWithoutWords() {
        val simple = ErrorResponse(AppError.EmailTaken)
        assertEquals("""{"error":{"type":"email_taken"}}""", Json.encodeToString(simple))
        assertEquals(simple, Json.decodeFromString(Json.encodeToString(simple)))

        val withNumbers = ErrorResponse(AppError.PlanTimeNeeded(SeriesExample(reps = 8, distanceMeters = null, timeSec = 60)))
        assertEquals(withNumbers, Json.decodeFromString(Json.encodeToString(withNumbers)))
    }
}
