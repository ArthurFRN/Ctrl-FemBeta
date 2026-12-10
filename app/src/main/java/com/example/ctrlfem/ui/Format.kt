package com.example.ctrlfem.ui

import com.example.ctrlfem.data.Chance
import com.example.ctrlfem.data.CycleStatus
import com.example.ctrlfem.data.DayInfo
import com.example.ctrlfem.data.DayLog
import com.example.ctrlfem.data.Labels

fun plural(n: Int, one: String, many: String): String = if (n == 1) "$n $one" else "$n $many"

fun describeDay(info: DayInfo): String = when {
    info.isPeriod -> "Día de período"
    info.isPredictedPeriod -> "Período estimado"
    info.isOvulation -> "Día estimado de ovulación"
    info.isFertile -> "Ventana fértil"
    info.phase != null -> info.phase.label
    else -> "Sin datos del ciclo"
}

fun countdownText(s: CycleStatus): String = when {
    s.daysToPeriod > 1 -> "Faltan ${s.daysToPeriod} días para tu próximo período"
    s.daysToPeriod == 1 -> "Falta 1 día para tu próximo período"
    s.daysToPeriod == 0 -> "Tu período se espera para hoy"
    else -> "Tu período lleva ${plural(-s.daysToPeriod, "día", "días")} de retraso"
}

fun fertileText(s: CycleStatus): String? = when {
    s.isOvulationDay -> "Hoy es tu día estimado de ovulación"
    s.inFertileWindow -> "Estás en tu ventana fértil"
    s.daysToFertile != null && s.daysToFertile > 0 ->
        if (s.daysToFertile == 1) "Tu ventana fértil empieza mañana"
        else "Tu ventana fértil empieza en ${s.daysToFertile} días"
    else -> null
}

fun chanceText(c: Chance): String = when (c) {
    Chance.LOW -> "Probabilidad baja de embarazo"
    Chance.MEDIUM -> "Probabilidad media de embarazo"
    Chance.HIGH -> "Probabilidad alta de embarazo"
}

/** Etiquetas cortas del registro de un día (para mostrar como chips). */
fun logLabels(log: DayLog): List<String> {
    val out = ArrayList<String>()
    when (log.sexProtection) {
        1 -> out.add("🛡️ Con protección")
        2 -> out.add("⚠️ Sin protección")
    }
    if (log.flow > 0) out.add("Flujo: ${Labels.FLOW[log.flow].lowercase()}")
    if (log.pain > 0) out.add("Dolor: ${Labels.PAIN[log.pain].lowercase()}")
    if (log.mood in Labels.MOOD_NAMES.indices) out.add("Ánimo: ${Labels.MOOD_NAMES[log.mood]}")
    if (log.energy in Labels.ENERGY.indices) out.add("Energía ${Labels.ENERGY[log.energy].lowercase()}")
    if (log.notes.isNotBlank()) out.add("Con notas")
    return out
}
