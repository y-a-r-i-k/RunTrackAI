package com.runtrack.server.repository

import com.runtrack.domain.profile.BodyProfile
import com.runtrack.domain.profile.Gender
import com.runtrack.server.auth.UserId
import java.util.concurrent.ConcurrentHashMap
import org.jetbrains.exposed.v1.core.Table
import org.jetbrains.exposed.v1.core.eq
import org.jetbrains.exposed.v1.jdbc.selectAll
import org.jetbrains.exposed.v1.jdbc.upsert

/** Параметры бегунов: рост, вес, пол, длина шага. */
interface BodyRepository {
    /** Пустой профиль, если бегун ещё ничего не указал. */
    suspend fun find(user: UserId): BodyProfile

    /** Заменяет прежний профиль целиком. */
    suspend fun save(user: UserId, profile: BodyProfile)
}

/** Хранит профили до перезапуска сервера. */
class InMemoryBodyRepository : BodyRepository {
    // Запросы идут из разных потоков, обычная карта от этого сломалась бы
    private val profiles = ConcurrentHashMap<UserId, BodyProfile>()

    override suspend fun find(user: UserId): BodyProfile = profiles[user] ?: BodyProfile()

    override suspend fun save(user: UserId, profile: BodyProfile) {
        profiles[user] = profile
    }
}

/** Виден и рейтингам: они отбирают бегунов по полу. */
internal object BodiesTable : Table("body_profiles") {
    val userId = uuid("user_id") references UsersTable.id
    val gender = varchar("gender", 10).nullable()
    val heightCm = integer("height_cm").nullable()
    val weightGrams = integer("weight_grams").nullable()
    val stepLengthCm = integer("step_length_cm").nullable()

    override val primaryKey = PrimaryKey(userId)
}

class PostgresBodyRepository(private val database: AppDatabase) : BodyRepository {

    override suspend fun find(user: UserId): BodyProfile = database.query {
        BodiesTable.selectAll().where { BodiesTable.userId eq user.value }.singleOrNull()?.let {
            BodyProfile(
                gender = it[BodiesTable.gender]?.let(Gender::valueOf),
                heightCm = it[BodiesTable.heightCm],
                weightGrams = it[BodiesTable.weightGrams],
                stepLengthCm = it[BodiesTable.stepLengthCm],
            )
        } ?: BodyProfile()
    }

    override suspend fun save(user: UserId, profile: BodyProfile) {
        database.query {
            BodiesTable.upsert {
                it[userId] = user.value
                it[gender] = profile.gender?.name
                it[heightCm] = profile.heightCm
                it[weightGrams] = profile.weightGrams
                it[stepLengthCm] = profile.stepLengthCm
            }
        }
    }
}
