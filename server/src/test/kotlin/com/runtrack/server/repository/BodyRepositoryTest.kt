package com.runtrack.server.repository

import com.runtrack.domain.profile.BodyProfile
import com.runtrack.domain.profile.Gender
import com.runtrack.server.auth.UserId
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.uuid.Uuid
import kotlinx.coroutines.runBlocking
import org.flywaydb.core.Flyway

class InMemoryBodyRepositoryTest {
    @Test
    fun followsContract() = runBlocking {
        checkBodyRepository(InMemoryBodyRepository(), UserId(Uuid.random()), UserId(Uuid.random()))
    }
}

class PostgresBodyRepositoryTest : PostgresTest() {
    @Test
    fun followsContract() = runBlocking {
        val storage = newStorage()
        val anna = storage.newUser("anna@example.com")
        checkBodyRepository(storage.bodies, anna, storage.newUser("boris@example.com"))

        // Вместе с аккаунтом исчезают рост и вес
        storage.bodies.save(anna, BodyProfile(heightCm = 170))
        execute("DELETE FROM users")
        assertEquals(BodyProfile(), storage.bodies.find(anna))
    }

    /** V14 забирает пол из рейтингов: терять то, что бегун уже указал, нельзя. */
    @Test
    fun migrationKeepsGenderFromLeaderboard() = runBlocking {
        Flyway.configure().dataSource(postgres.jdbcUrl, postgres.username, postgres.password).target("12").load().migrate()
        val anna = Uuid.random()
        execute("INSERT INTO users (id, email) VALUES ('$anna', 'anna@example.com')")
        execute("INSERT INTO community_profiles (user_id, nickname, nickname_key) VALUES ('$anna', 'Anna', 'anna')")
        execute("INSERT INTO leaderboard_members (user_id, is_participant, gender) VALUES ('$anna', TRUE, 'FEMALE')")

        val storage = newStorage()

        assertEquals(BodyProfile(Gender.FEMALE), storage.bodies.find(UserId(anna)))
        assertEquals(LeaderboardMember(isParticipant = true), storage.leaderboard.findMember(UserId(anna)))
    }
}

/** Один набор проверок на обе реализации: память и база обязаны вести себя одинаково. */
private suspend fun checkBodyRepository(bodies: BodyRepository, anna: UserId, boris: UserId) {
    assertEquals(BodyProfile(), bodies.find(anna))
    val full = BodyProfile(Gender.FEMALE, heightCm = 170, weightGrams = 60_500, stepLengthCm = 95)
    bodies.save(anna, full)
    assertEquals(full, bodies.find(anna))
    assertEquals(BodyProfile(), bodies.find(boris))

    val shorter = BodyProfile(weightGrams = 59_000)
    bodies.save(anna, shorter)
    assertEquals(shorter, bodies.find(anna))
}
