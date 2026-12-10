package com.example.ctrlfem.data

import java.util.TimeZone

/**
 * Utilidades de fecha sin java.time (minSdk 24 no lo incluye sin desugaring).
 * Una fecha se representa como "epoch day": días desde 1970-01-01 (hora local).
 */
object Dates {
    private val MONTHS = arrayOf(
        "enero", "febrero", "marzo", "abril", "mayo", "junio",
        "julio", "agosto", "septiembre", "octubre", "noviembre", "diciembre"
    )
    private val MONTHS_SHORT = arrayOf(
        "ene", "feb", "mar", "abr", "may", "jun", "jul", "ago", "sep", "oct", "nov", "dic"
    )
    private val WEEKDAYS = arrayOf(
        "lunes", "martes", "miércoles", "jueves", "viernes", "sábado", "domingo"
    )
    val WEEKDAY_LETTERS = arrayOf("L", "M", "M", "J", "V", "S", "D")

    /** Día de hoy según la zona horaria del dispositivo. */
    fun today(): Int {
        val now = System.currentTimeMillis()
        val offset = TimeZone.getDefault().getOffset(now)
        return Math.floorDiv(now + offset, 86_400_000L).toInt()
    }

    fun fromCivil(year: Int, month: Int, day: Int): Int {
        val y = if (month <= 2) year - 1 else year
        val era = Math.floorDiv(y, 400)
        val yoe = y - era * 400
        val mp = (month + 9) % 12
        val doy = (153 * mp + 2) / 5 + day - 1
        val doe = yoe * 365 + yoe / 4 - yoe / 100 + doy
        return era * 146097 + doe - 719468
    }

    /** Devuelve [año, mes (1-12), día]. */
    fun toCivil(epochDay: Int): IntArray {
        val z = epochDay + 719468
        val era = Math.floorDiv(z, 146097)
        val doe = z - era * 146097
        val yoe = (doe - doe / 1460 + doe / 36524 - doe / 146096) / 365
        val y = yoe + era * 400
        val doy = doe - (365 * yoe + yoe / 4 - yoe / 100)
        val mp = (5 * doy + 2) / 153
        val d = doy - (153 * mp + 2) / 5 + 1
        val m = if (mp < 10) mp + 3 else mp - 9
        return intArrayOf(if (m <= 2) y + 1 else y, m, d)
    }

    /** 0 = lunes ... 6 = domingo. */
    fun dayOfWeek(epochDay: Int): Int = Math.floorMod(epochDay + 3, 7)

    fun daysInMonth(year: Int, month: Int): Int {
        val ny = if (month == 12) year + 1 else year
        val nm = if (month == 12) 1 else month + 1
        return fromCivil(ny, nm, 1) - fromCivil(year, month, 1)
    }

    private fun cap(s: String): String = s.replaceFirstChar { it.uppercase() }

    fun monthName(month: Int): String = cap(MONTHS[month - 1])

    fun monthYear(year: Int, month: Int): String = "${monthName(month)} $year"

    fun monthYearShort(year: Int, month: Int): String = "${cap(MONTHS_SHORT[month - 1])} $year"

    fun monthShort(epochDay: Int): String = cap(MONTHS_SHORT[toCivil(epochDay)[1] - 1])

    /** Ej: "12 dic". */
    fun shortDate(epochDay: Int): String {
        val c = toCivil(epochDay)
        return "${c[2]} ${MONTHS_SHORT[c[1] - 1]}"
    }

    /** Ej: "Sábado, 12 de diciembre". */
    fun longDate(epochDay: Int): String {
        val c = toCivil(epochDay)
        return "${cap(WEEKDAYS[dayOfWeek(epochDay)])}, ${c[2]} de ${MONTHS[c[1] - 1]}"
    }

    /** Ej: "3 – 7 dic" o "28 nov – 2 dic". */
    fun rangeLabel(start: Int, end: Int): String {
        if (start == end) return shortDate(start)
        val a = toCivil(start)
        val b = toCivil(end)
        return if (a[0] == b[0] && a[1] == b[1]) {
            "${a[2]} – ${b[2]} ${MONTHS_SHORT[b[1] - 1]}"
        } else {
            "${shortDate(start)} – ${shortDate(end)}"
        }
    }
}
