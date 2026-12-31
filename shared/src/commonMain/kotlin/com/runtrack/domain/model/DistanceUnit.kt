package com.runtrack.domain.model

/**
 * В чём бегун видит дистанцию и темп. В базе и на сервере всё всегда в метрах:
 * иначе после смены настройки старые тренировки пришлось бы пересчитывать.
 */
enum class DistanceUnit(private val millimeters: Long) {
    KILOMETERS(1_000_000),
    MILES(1_609_344);

    // Считаем целыми числами: дробные в компьютере неточны

    /** Метры в тысячных долях единицы. 10 км это 10 000 тысячных километра или 6214 тысячных мили. */
    fun toThousandths(meters: Long): Long = (meters * 1_000_000 + millimeters / 2) / millimeters

    fun toMeters(thousandths: Long): Long = (thousandths * millimeters + 500_000) / 1_000_000

    /** Темп: сколько секунд уходит на один километр или одну милю. */
    fun paceSec(durationSec: Long, meters: Long): Long {
        // Доли секунды отбрасываем. Но миля хранится целыми метрами, то есть чуть неточно,
        // и ровные 8:30 превратились бы в 8:29, поэтому темп на милю округляем
        val rounding = if (this == MILES) meters * 1000 / 2 else 0
        return (durationSec * millimeters + rounding) / (meters * 1000)
    }

    /** Обратный расчёт: время по темпу и дистанции. */
    fun durationSec(paceSec: Int, meters: Int): Int = ((paceSec * 1000L * meters + millimeters / 2) / millimeters).toInt()
}
