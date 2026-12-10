package com.example.ctrlfem.data

import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

enum class Phase(val label: String) {
    MENSTRUAL("Fase Menstrual"),
    FOLLICULAR("Fase Folicular"),
    OVULATION("Fase de Ovulación"),
    LUTEAL("Fase Lútea")
}

enum class Chance { LOW, MEDIUM, HIGH }

object CycleDefaults {
    const val CYCLE = 28
    const val PERIOD = 5
    const val LUTEAL = 14
    const val MIN_CYCLE = 15
    const val MAX_CYCLE = 60
    /** Días sin marcar que se toleran dentro de un mismo período. */
    const val MERGE_GAP = 3
    const val HORIZON_DAYS = 400
    const val AVERAGE_WINDOW = 6
}

/** Período registrado: primer y último día marcados. */
data class PeriodRecord(val start: Int, val end: Int) {
    val length: Int get() = end - start + 1
}

/** Fila del historial. [cycleLength] es null mientras el ciclo sigue en curso. */
data class CycleSummary(val start: Int, val periodLength: Int, val cycleLength: Int?)

data class DayInfo(
    val date: Int,
    val isPeriod: Boolean,
    val isPredictedPeriod: Boolean,
    val isFertile: Boolean,
    val isOvulation: Boolean,
    val cycleDay: Int?,
    val phase: Phase?,
    val chance: Chance?
)

data class CycleStatus(
    val cycleDay: Int,
    val cycleLength: Int,
    val periodLength: Int,
    val fertileStartOffset: Int,
    val fertileEndOffset: Int,
    val phase: Phase,
    val chance: Chance,
    /** Días hasta el próximo período. 0 = hoy, negativo = retraso. */
    val daysToPeriod: Int,
    /** Días hasta que empiece la ventana fértil (null si ya empezó o pasó). */
    val daysToFertile: Int?,
    val inFertileWindow: Boolean,
    val isOvulationDay: Boolean
)

/**
 * Motor de predicción. Se construye a partir de los días marcados como período.
 *  - Ciclo promedio: media de los últimos ciclos reales (28 por defecto).
 *  - Duración del período: media de los períodos completos (5 por defecto).
 *  - Ovulación: 14 días de fase lútea antes del siguiente período.
 *  - Ventana fértil: 5 días antes de la ovulación hasta 1 día después.
 */
class CycleEngine(periodDays: Collection<Int>, val today: Int) {

    private class Segment(
        val start: Int,
        val end: Int,          // exclusivo: inicio del siguiente segmento
        cycleLen: Int,
        val expectedEnd: Int,  // inicio esperado del siguiente período
        val periodLen: Int,
        val projected: Boolean
    ) {
        val ovOffset: Int = (cycleLen - CycleDefaults.LUTEAL - 1).coerceAtLeast(1)
        val fertStart: Int = max(ovOffset - 5, min(periodLen, ovOffset))
        val fertEnd: Int = ovOffset + 1
    }

    private val periodSet: Set<Int> = periodDays.toHashSet()

    val periods: List<PeriodRecord> = groupPeriods(periodSet.sorted())

    /** Longitud de cada ciclo completo, en orden cronológico. */
    val cycleLengths: List<Int> = periods.zipWithNext { a, b -> b.start - a.start }

    val avgCycleLength: Int = run {
        val valid = cycleLengths
            .filter { it in CycleDefaults.MIN_CYCLE..CycleDefaults.MAX_CYCLE }
            .takeLast(CycleDefaults.AVERAGE_WINDOW)
        if (valid.isEmpty()) CycleDefaults.CYCLE else valid.average().roundToInt()
    }

    val avgPeriodLength: Int = run {
        val done = periods.filter { it.end < today - 1 }.takeLast(CycleDefaults.AVERAGE_WINDOW)
        if (done.isEmpty()) CycleDefaults.PERIOD
        else done.map { it.length }.average().roundToInt().coerceIn(2, 10)
    }

    val hasData: Boolean get() = periods.isNotEmpty()

    val lastPeriodStart: Int? get() = periods.lastOrNull()?.start

    private val segments: List<Segment> = buildSegments()

    private fun buildSegments(): List<Segment> {
        if (periods.isEmpty()) return emptyList()
        val list = ArrayList<Segment>()
        val last = periods.lastIndex
        for (i in periods.indices) {
            val p = periods[i]
            if (i < last) {
                val next = periods[i + 1].start
                val len = next - p.start
                val usable = if (len in CycleDefaults.MIN_CYCLE..CycleDefaults.MAX_CYCLE) len else avgCycleLength
                list.add(Segment(p.start, next, usable, next, p.length, false))
            } else {
                val ongoing = p.end >= today - 1
                val periodLen = if (ongoing) max(p.length, avgPeriodLength) else p.length
                val expected = p.start + avgCycleLength
                // Si hay retraso, el siguiente período proyectado se ubica a partir de mañana.
                val end = max(expected, today + 1)
                list.add(Segment(p.start, end, avgCycleLength, expected, periodLen, false))
            }
        }
        var s = list.last().end
        val horizon = today + CycleDefaults.HORIZON_DAYS
        while (s <= horizon) {
            list.add(Segment(s, s + avgCycleLength, avgCycleLength, s + avgCycleLength, avgPeriodLength, true))
            s += avgCycleLength
        }
        return list
    }

    private fun segmentFor(date: Int): Segment? {
        var found: Segment? = null
        for (seg in segments) {
            if (seg.start > date) break
            if (date < seg.end) {
                found = seg
                break
            }
        }
        return found
    }

    fun infoFor(date: Int): DayInfo {
        val isPeriod = date in periodSet
        val seg = segmentFor(date)
            ?: return DayInfo(date, isPeriod, false, false, false, null, null, null)

        val offset = date - seg.start
        val inPeriodSpan = offset < seg.periodLen
        val predicted = !isPeriod && inPeriodSpan && date > today
        val inFertile = offset in seg.fertStart..seg.fertEnd
        val isFertile = inFertile && !isPeriod && !predicted
        val isOvulation = offset == seg.ovOffset && !isPeriod && !predicted

        val phase = when {
            isPeriod || inPeriodSpan -> Phase.MENSTRUAL
            offset < seg.fertStart -> Phase.FOLLICULAR
            offset <= seg.fertEnd -> Phase.OVULATION
            else -> Phase.LUTEAL
        }
        val chance = when {
            phase == Phase.MENSTRUAL -> Chance.LOW
            offset == seg.ovOffset || offset == seg.ovOffset - 1 -> Chance.HIGH
            inFertile -> Chance.MEDIUM
            else -> Chance.LOW
        }
        return DayInfo(date, isPeriod, predicted, isFertile, isOvulation, offset + 1, phase, chance)
    }

    /** Estado completo para un día (normalmente hoy). Null si aún no hay datos. */
    fun status(date: Int = today): CycleStatus? {
        val seg = segmentFor(date) ?: return null
        val info = infoFor(date)
        val phase = info.phase ?: return null
        val offset = date - seg.start
        val fertStartDate = seg.start + seg.fertStart
        val inFertile = offset in seg.fertStart..seg.fertEnd && phase != Phase.MENSTRUAL
        return CycleStatus(
            cycleDay = offset + 1,
            cycleLength = seg.expectedEnd - seg.start,
            periodLength = seg.periodLen,
            fertileStartOffset = seg.fertStart,
            fertileEndOffset = seg.fertEnd,
            phase = phase,
            chance = info.chance ?: Chance.LOW,
            daysToPeriod = seg.expectedEnd - date,
            daysToFertile = if (date < fertStartDate) fertStartDate - date else null,
            inFertileWindow = inFertile,
            isOvulationDay = offset == seg.ovOffset && phase != Phase.MENSTRUAL
        )
    }

    /** Historial, del más reciente al más antiguo. */
    fun history(): List<CycleSummary> =
        periods.mapIndexed { i, p ->
            CycleSummary(
                start = p.start,
                periodLength = p.length,
                cycleLength = if (i < periods.lastIndex) periods[i + 1].start - p.start else null
            )
        }.asReversed()

    companion object {
        fun groupPeriods(sortedDays: List<Int>): List<PeriodRecord> {
            if (sortedDays.isEmpty()) return emptyList()
            val out = ArrayList<PeriodRecord>()
            var s = sortedDays[0]
            var e = s
            for (i in 1 until sortedDays.size) {
                val d = sortedDays[i]
                if (d - e <= CycleDefaults.MERGE_GAP) {
                    e = d
                } else {
                    out.add(PeriodRecord(s, e))
                    s = d
                    e = d
                }
            }
            out.add(PeriodRecord(s, e))
            return out
        }
    }
}
