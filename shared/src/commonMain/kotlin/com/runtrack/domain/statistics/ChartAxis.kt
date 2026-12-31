package com.runtrack.domain.statistics

/** Больше делений на небольшом графике сливаются. */
private const val MAX_INTERVALS = 4

/** Вертикальная ось графика с круглыми делениями. Рисует её экран, здесь только расчёт, чтобы проверить его тестами. */
data class ChartAxis(val from: Long, val to: Long, val step: Long) {
    val ticks: List<Long> get() = (from..to step step).toList()

    /** Место значения на оси: 0 в начале, 1 в конце. */
    fun fraction(value: Long): Float = (value - from).toFloat() / (to - from)
}

/** Ось объёма в тысячных километра или мили. Идёт от нуля: иначе высота столбцов обманывала бы. */
fun distanceAxis(maxThousandths: Long): ChartAxis = chartAxis(0, maxThousandths, distanceSteps)

/** Темп от нуля не показываем: разница в 10 секунд была бы незаметна. */
fun paceAxis(paces: List<Long>): ChartAxis = chartAxis(paces.min(), paces.max(), paceSteps)

/** 1, 2, 5, 10, 20, 50… км или миль. */
private val distanceSteps = generateSequence(1_000L) { it * 10 }.flatMap { listOf(it, it * 2, it * 5) }

/** 15 и 30 секунд, потом минута, две, четыре… */
private val paceSteps = generateSequence(15L) { it * 2 }

private fun chartAxis(min: Long, max: Long, steps: Sequence<Long>): ChartAxis = steps
    .map { step ->
        val from = min / step * step
        // Округляем вверх. Если значение одно и попало ровно на деление, добавляем ещё шаг, чтобы ось имела высоту
        val to = maxOf((max + step - 1) / step * step, from + step)
        ChartAxis(from, to, step)
    }
    .first { (it.to - it.from) / it.step <= MAX_INTERVALS }
