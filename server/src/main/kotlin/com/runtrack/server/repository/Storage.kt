package com.runtrack.server.repository

import org.postgresql.ds.PGSimpleDataSource
import org.slf4j.LoggerFactory

/** Все хранилища сервера. Они либо вместе в памяти, либо вместе в одной базе. */
class Storage(
    val workouts: WorkoutRepository,
    val accounts: AccountRepository,
    val community: CommunityRepository,
    val groups: GroupRepository,
    val templates: TemplateRepository,
    val goals: GoalRepository,
    val weekPlans: WeekPlanRepository,
    val leaderboard: LeaderboardRepository,
    val bodies: BodyRepository,
)

fun inMemoryStorage(community: InMemoryCommunityRepository = InMemoryCommunityRepository()): Storage {
    val workouts = InMemoryWorkoutRepository()
    val bodies = InMemoryBodyRepository()
    return Storage(
        workouts = workouts,
        accounts = InMemoryAccountRepository(),
        community = community,
        // Тот же объект: чтобы показать тему, нужно знать участников группы
        groups = community,
        templates = InMemoryTemplateRepository(),
        goals = InMemoryGoalRepository(),
        weekPlans = InMemoryWeekPlanRepository(),
        leaderboard = InMemoryLeaderboardRepository(workouts, community, bodies),
        bodies = bodies,
    )
}

/** Выбирает хранилище: если задана переменная окружения DATABASE_URL, то PostgreSQL, иначе память. */
fun createStorage(env: Map<String, String>): Storage {
    val databaseUrl = env["DATABASE_URL"]
    if (databaseUrl.isNullOrBlank()) {
        LoggerFactory.getLogger("Storage")
            .warn("DATABASE_URL не задан: аккаунты и тренировки хранятся в памяти и пропадут после перезапуска")
        return inMemoryStorage()
    }

    val dataSource = PGSimpleDataSource().apply {
        setURL(databaseUrl)
        user = env["POSTGRES_USER"] ?: "runtrack"
        password = env["POSTGRES_PASSWORD"] ?: error("Задан DATABASE_URL, но не задан POSTGRES_PASSWORD")
    }
    val database = AppDatabase(dataSource)
    return Storage(
        workouts = PostgresWorkoutRepository(database),
        accounts = PostgresAccountRepository(database),
        community = PostgresCommunityRepository(database),
        groups = PostgresGroupRepository(database),
        templates = PostgresTemplateRepository(database),
        goals = PostgresGoalRepository(database),
        weekPlans = PostgresWeekPlanRepository(database),
        leaderboard = PostgresLeaderboardRepository(database),
        bodies = PostgresBodyRepository(database),
    )
}
