package com.runtrack.domain.leaderboard

import com.runtrack.domain.place.City
import com.runtrack.domain.place.District
import kotlinx.datetime.LocalDate
import kotlinx.serialization.Serializable

/** Что сравниваем. В запросе и ответе это просто имя, поэтому переименовывать значения нельзя. */
@Serializable
enum class LeaderboardMetric {
    /** Метры с понедельника. */
    WEEK_DISTANCE,

    /** Сколько недель подряд было хотя бы [MIN_RUNS_A_WEEK] пробежки. */
    STREAK,

    /** Секунды на лучших 5 км внутри пробежки. */
    BEST_5K,
    BEST_10K;

    /** Какой длины отрезок ищем. null, если рейтинг не про скорость. */
    val recordMeters: Int?
        get() = when (this) {
            BEST_5K -> 5_000
            BEST_10K -> 10_000
            WEEK_DISTANCE, STREAK -> null
        }

    companion object {
        const val MIN_RUNS_A_WEEK = 2
    }
}

@Serializable
enum class Gender { MALE, FEMALE }

/** Чьи результаты показать. */
data class LeaderboardFilter(
    val metric: LeaderboardMetric = LeaderboardMetric.WEEK_DISTANCE,
    /** null, если нужны все места сразу. */
    val city: City? = null,
    /** null, если нужен город целиком. */
    val district: District? = null,
    /** Пробежки не в самом городе, а рядом: лес, поле, трасса. У них своя таблица. */
    val isOutside: Boolean = false,
    /** null, если мужчины и женщины вместе. */
    val gender: Gender? = null,
)

/**
 * Строка рейтинга. Кроме ника о бегуне ничего нет: ни почты, ни пола, ни времени старта,
 * поэтому случайно показать их другим нельзя.
 */
@Serializable
data class LeaderboardRow(
    /** У одинаковых результатов место общее: 1, 2, 2, 4. */
    val rank: Int,
    val nickname: String,
    /** Метры, недели или секунды, смотря какой рейтинг. */
    val value: Int,
    /** Когда поставлен рекорд. У суммы за неделю и у серии одной даты нет. */
    val date: LocalDate? = null,
)

/** [mine] приходит и тогда, когда до [top] бегуну далеко. */
@Serializable
data class Leaderboard(
    val top: List<LeaderboardRow>,
    val mine: LeaderboardRow? = null,
    /** Районы выбранного города, где есть результаты. Пусто, если город небольшой или результатов ещё нет. */
    val districts: List<District> = emptyList(),
)

/** Моё участие. */
@Serializable
data class LeaderboardProfile(
    /** Выбирают в «Сообществе». Без него участвовать нельзя: другим нечего показать. */
    val nickname: String? = null,
    val isParticipant: Boolean = false,
    /** Указывать не обязательно. Без него бегун есть только в общей таблице. */
    val gender: Gender? = null,
    /** Модератор убрал из рейтингов. */
    val isExcluded: Boolean = false,
    val isModerator: Boolean = false,
    /** Свой город из «Сообщества», чтобы предложить его первым. */
    val city: City? = null,
)

@Serializable
data class NewParticipation(val isParticipant: Boolean, val gender: Gender? = null)

@Serializable
data class ReportedRunner(val nickname: String, val reportCount: Int)

/** Всё, что нужно модератору рейтингов. */
@Serializable
data class LeaderboardModeration(val reported: List<ReportedRunner>, val excluded: List<String>) {
    val isEmpty: Boolean get() = reported.isEmpty() && excluded.isEmpty()
}
