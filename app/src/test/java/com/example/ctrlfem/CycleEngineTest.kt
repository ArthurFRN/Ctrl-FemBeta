package com.example.ctrlfem

import com.example.ctrlfem.data.Chance
import com.example.ctrlfem.data.CycleEngine
import com.example.ctrlfem.data.Dates
import com.example.ctrlfem.data.Phase
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class CycleEngineTest {

    /** 2026-12-12 */
    private val today = 20799

    private fun period(start: Int, length: Int = 5) = (0 until length).map { start + it }

    @Test
    fun dates_roundTrip() {
        assertEquals(0, Dates.fromCivil(1970, 1, 1))
        assertEquals(today, Dates.fromCivil(2026, 12, 12))
        val c = Dates.toCivil(today)
        assertEquals(2026, c[0]); assertEquals(12, c[1]); assertEquals(12, c[2])
        // 12 dic 2026 es sábado (0 = lunes)
        assertEquals(5, Dates.dayOfWeek(today))
        assertEquals(29, Dates.daysInMonth(2028, 2))
        assertEquals(28, Dates.daysInMonth(2027, 2))
    }

    @Test
    fun withoutData_usesDefaultsAndNoStatus() {
        val e = CycleEngine(emptyList(), today)
        assertEquals(28, e.avgCycleLength)
        assertEquals(5, e.avgPeriodLength)
        assertNull(e.status())
        assertFalse(e.hasData)
    }

    @Test
    fun averageCycle_isRecalculatedFromRealData() {
        // ciclos de 30 y 26 días -> promedio 28
        val e1 = CycleEngine(period(0) + period(30) + period(56), 100)
        assertEquals(listOf(30, 26), e1.cycleLengths)
        assertEquals(28, e1.avgCycleLength)
        // ciclos de 31 y 31 -> 31
        val e2 = CycleEngine(period(0) + period(31) + period(62), 100)
        assertEquals(31, e2.avgCycleLength)
    }

    @Test
    fun outlierCycles_areIgnoredInAverage() {
        // un hueco de 100 días (olvidó registrar) no debe arruinar el promedio
        val e = CycleEngine(period(0) + period(28) + period(128), 200)
        assertEquals(28, e.avgCycleLength)
    }

    @Test
    fun periodLength_averagesCompletedPeriods() {
        val e = CycleEngine(period(0, 4) + period(28, 6), 100)
        assertEquals(5, e.avgPeriodLength)
    }

    @Test
    fun ovulationAndFertileWindow_for28DayCycle() {
        val last = today - 11
        val e = CycleEngine(period(last - 56) + period(last - 28) + period(last), today)

        val ovDays = (last until last + 28).filter { e.infoFor(it).isOvulation }.map { it - last + 1 }
        assertEquals(listOf(14), ovDays)

        val fertile = (last until last + 28).filter {
            val i = e.infoFor(it); i.isFertile || i.isOvulation
        }.map { it - last + 1 }
        assertEquals((9..15).toList(), fertile)

        val s = e.status()
        assertNotNull(s)
        assertEquals(12, s!!.cycleDay)
        assertEquals(Phase.OVULATION, s.phase)
        assertTrue(s.inFertileWindow)
        assertEquals(17, s.daysToPeriod)
        assertEquals(Chance.MEDIUM, s.chance)
    }

    @Test
    fun follicularPhase_countsDaysToFertileWindow() {
        val last = today - 6 // día 7 del ciclo
        val e = CycleEngine(period(last - 28) + period(last), today)
        val s = e.status()!!
        assertEquals(7, s.cycleDay)
        assertEquals(Phase.FOLLICULAR, s.phase)
        assertEquals(2, s.daysToFertile)
        assertEquals(Chance.LOW, s.chance)
    }

    @Test
    fun nextPeriod_isPredictedAfterAverageCycle() {
        val last = today - 11
        val e = CycleEngine(period(last - 28) + period(last), today)
        val predicted = (last + 28 until last + 36).filter { e.infoFor(it).isPredictedPeriod }
        assertEquals(period(last + 28), predicted)
    }

    @Test
    fun ongoingPeriod_predictsRemainingDays() {
        val e = CycleEngine(listOf(today - 2, today - 1, today), today)
        val s = e.status()!!
        assertEquals(3, s.cycleDay)
        assertEquals(Phase.MENSTRUAL, s.phase)
        assertTrue(e.infoFor(today + 1).isPredictedPeriod)
        assertTrue(e.infoFor(today + 2).isPredictedPeriod)
        assertFalse(e.infoFor(today + 3).isPredictedPeriod)
    }

    @Test
    fun latePeriod_reportsNegativeDays() {
        val last = today - 31
        val e = CycleEngine(period(last - 28) + period(last), today)
        val s = e.status()!!
        assertEquals(-3, s.daysToPeriod)
        assertEquals(Phase.LUTEAL, s.phase)
    }

    @Test
    fun history_isNewestFirst() {
        val e = CycleEngine(period(0) + period(28) + period(57), 100)
        val h = e.history()
        assertEquals(3, h.size)
        assertEquals(57, h[0].start)
        assertNull(h[0].cycleLength)
        assertEquals(29, h[1].cycleLength)
        assertEquals(28, h[2].cycleLength)
    }

    @Test
    fun groupPeriods_mergesSmallGaps() {
        val groups = CycleEngine.groupPeriods(listOf(1, 2, 4, 5, 40, 41))
        assertEquals(2, groups.size)
        assertEquals(5, groups[0].length)
        assertEquals(2, groups[1].length)
    }
}
