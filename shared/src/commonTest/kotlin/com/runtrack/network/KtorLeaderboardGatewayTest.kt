package com.runtrack.network

import com.runtrack.domain.leaderboard.Gender
import com.runtrack.domain.leaderboard.LeaderboardFilter
import com.runtrack.domain.leaderboard.LeaderboardMetric
import com.runtrack.domain.place.City
import com.runtrack.domain.place.District
import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.http.HttpHeaders
import io.ktor.http.headersOf
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.coroutines.test.runTest
import kotlinx.datetime.LocalDate

class KtorLeaderboardGatewayTest {
    private val sent = mutableListOf<String>()
    private val gateway = KtorLeaderboardGateway(
        "http://server",
        HttpClient(
            MockEngine { request ->
                sent += "${request.method.value} ${request.url.encodedPathAndQuery}"
                respond("""{"top":[]}""", headers = headersOf(HttpHeaders.ContentType, "application/json"))
            },
        ),
    )

    @Test
    fun putsFilterIntoAddress() = runTest {
        val today = LocalDate(2026, 12, 23)
        gateway.load(LeaderboardFilter(), today)
        gateway.load(LeaderboardFilter(LeaderboardMetric.BEST_5K, City(551487, "RU", "Kazan"), District(7, "Center"), isOutside = true, Gender.FEMALE), today)

        assertEquals(
            listOf(
                "GET /leaderboard?metric=WEEK_DISTANCE&today=2026-12-23",
                "GET /leaderboard?metric=BEST_5K&today=2026-12-23&city=551487&outside=true&district=7&gender=FEMALE",
            ),
            sent,
        )
    }

    @Test
    fun encodesNicknames() = runTest {
        gateway.report("Анна")
        gateway.dismissReports("Anna")
        gateway.setExcluded("Anna", isExcluded = true)
        gateway.setExcluded("Anna", isExcluded = false)

        assertEquals(
            listOf(
                "PUT /leaderboard/reports/%D0%90%D0%BD%D0%BD%D0%B0", "DELETE /leaderboard/reports/Anna",
                "PUT /leaderboard/excluded/Anna", "DELETE /leaderboard/excluded/Anna",
            ),
            sent,
        )
    }
}
