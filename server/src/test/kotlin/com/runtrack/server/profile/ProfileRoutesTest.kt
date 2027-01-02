package com.runtrack.server.profile

import com.runtrack.domain.profile.BodyProfile
import com.runtrack.domain.profile.Gender
import com.runtrack.server.putJson
import com.runtrack.server.serverTest
import com.runtrack.server.signedInBrowser
import io.ktor.client.HttpClient
import io.ktor.client.request.get
import io.ktor.client.statement.bodyAsText
import io.ktor.http.HttpStatusCode
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.serialization.json.Json

class ProfileRoutesTest {
    private val full = """{"gender":"FEMALE","heightCm":170,"weightGrams":60500,"stepLengthCm":95}"""

    @Test
    fun profileRequiresSignIn() = serverTest {
        assertEquals(HttpStatusCode.Unauthorized, client.get("/profile").status)
        assertEquals(HttpStatusCode.Unauthorized, client.putJson("/profile", full).status)
    }

    @Test
    fun everyoneSeesAndChangesOnlyOwnProfile() = serverTest {
        val anna = signedInBrowser("anna@example.com")
        val boris = signedInBrowser("boris@example.com")
        assertEquals(BodyProfile(), anna.profile())

        assertEquals(HttpStatusCode.OK, anna.putJson("/profile", full).status)
        assertEquals(BodyProfile(Gender.FEMALE, 170, 60_500, 95), anna.profile())
        assertEquals(BodyProfile(), boris.profile())

        // Указанное можно стереть
        assertEquals(HttpStatusCode.OK, anna.putJson("/profile", "{}").status)
        assertEquals(BodyProfile(), anna.profile())
    }

    @Test
    fun rejectsWrongProfiles() = serverTest {
        val anna = signedInBrowser()
        listOf(
            "", "{", "[]", "null",
            full.replace("170", "0"), full.replace("170", "-170"), full.replace("170", "1.7"), full.replace("170", "99999999999"),
            full.replace("60500", "300001"), full.replace("95", "1000"),
            full.replace("FEMALE", "OTHER"), full.replace("FEMALE", "'; DROP TABLE users; --"),
            full.replace("}", ""","userId":"2"}"""),
        ).forEach { assertEquals(HttpStatusCode.BadRequest, anna.putJson("/profile", it).status, it) }
        assertEquals(BodyProfile(), anna.profile())
    }

    private suspend fun HttpClient.profile(): BodyProfile = Json.decodeFromString(get("/profile").bodyAsText())
}
