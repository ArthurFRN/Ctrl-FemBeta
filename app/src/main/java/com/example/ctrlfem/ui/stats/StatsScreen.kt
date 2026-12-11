package com.example.ctrlfem.ui.stats

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ctrlfem.AppState
import com.example.ctrlfem.content.Tips
import com.example.ctrlfem.data.CycleDefaults
import com.example.ctrlfem.data.Dates
import com.example.ctrlfem.data.Labels
import com.example.ctrlfem.ui.components.SoftCard
import com.example.ctrlfem.ui.plural
import com.example.ctrlfem.ui.theme.AppThemeColors

@Composable
fun StatsScreen(state: AppState) {
    val engine = state.engine
    val today = state.today
    val status = engine.status(today)
    val history = engine.history()
    val completedCycles = engine.cycleLengths
    val hasCycles = completedCycles.isNotEmpty()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(AppThemeColors.blush, AppThemeColors.bg)))
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text("Estadísticas", fontSize = 26.sp, fontWeight = FontWeight.ExtraBold, color = AppThemeColors.ink)

            // Resumen
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                StatTile(
                    "CICLO PROMEDIO",
                    plural(engine.avgCycleLength, "día", "días"),
                    if (hasCycles) "Según tus últimos ciclos" else "Valor inicial",
                    Modifier.weight(1f)
                )
                StatTile(
                    "PERÍODO PROMEDIO",
                    plural(engine.avgPeriodLength, "día", "días"),
                    if (engine.periods.size > 1 || (engine.periods.isNotEmpty() && engine.avgPeriodLength != CycleDefaults.PERIOD))
                        "Según tus registros" else "Valor inicial",
                    Modifier.weight(1f)
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                StatTile(
                    "CICLOS COMPLETOS",
                    completedCycles.size.toString(),
                    "Registrados",
                    Modifier.weight(1f)
                )
                StatTile(
                    "ÚLTIMO CICLO",
                    if (hasCycles) plural(completedCycles.last(), "día", "días") else "—",
                    if (hasCycles) "Duración" else "Aún sin datos",
                    Modifier.weight(1f)
                )
            }
            if (!hasCycles) {
                Text(
                    "Usamos 28 días de ciclo y 5 de período hasta que registres al menos dos períodos. " +
                        "Después recalcularemos el promedio con tus datos reales.",
                    color = AppThemeColors.muted,
                    fontSize = 12.sp
                )
            }

            // Métricas de Actividad Sexual
            val totalSexDays = state.logs.values.count { it.sex }
            val protectedSexDays = state.logs.values.count { it.sexProtection == 1 }
            val unprotectedSexDays = state.logs.values.count { it.sexProtection == 2 }

            SoftCard(Modifier.fillMaxWidth()) {
                Text("Actividad sexual", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = AppThemeColors.ink)
                Spacer(Modifier.height(6.dp))
                if (totalSexDays == 0) {
                    Text(
                        "No has registrado actividad sexual todavía.",
                        color = AppThemeColors.muted,
                        fontSize = 13.sp
                    )
                } else {
                    Text(
                        "Total registrado: ${plural(totalSexDays, "día", "días")}",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = AppThemeColors.ink
                    )
                    Spacer(Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        StatTile(
                            "CON PROTECCIÓN",
                            protectedSexDays.toString(),
                            "Días 🛡️",
                            Modifier.weight(1f)
                        )
                        StatTile(
                            "SIN PROTECCIÓN",
                            unprotectedSexDays.toString(),
                            "Días ⚠️",
                            Modifier.weight(1f)
                        )
                    }
                }
            }

            // Gráfico de ciclos
            SoftCard(Modifier.fillMaxWidth()) {
                Text("Duración de tus ciclos", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = AppThemeColors.ink)
                Text("Últimos ${minOf(6, completedCycles.size).coerceAtLeast(0)} ciclos", color = AppThemeColors.muted, fontSize = 12.sp)
                Spacer(Modifier.height(12.dp))
                if (!hasCycles) {
                    Text(
                        "Registra al menos dos períodos para ver cómo varía la duración de tus ciclos.",
                        color = AppThemeColors.muted,
                        fontSize = 13.sp
                    )
                } else {
                    val periods = engine.periods
                    val shown = completedCycles.takeLast(6)
                    val firstIdx = completedCycles.size - shown.size
                    val maxLen = maxOf(shown.maxOrNull() ?: 1, engine.avgCycleLength).toFloat()
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.Bottom
                    ) {
                        shown.forEachIndexed { i, len ->
                            val startDay = periods[firstIdx + i].start
                            Bar(len, maxLen, Dates.monthShort(startDay))
                        }
                    }
                }
            }

            // Historial
            SoftCard(Modifier.fillMaxWidth()) {
                Text("Historial", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = AppThemeColors.ink)
                Spacer(Modifier.height(8.dp))
                if (history.isEmpty()) {
                    Text(
                        "Todavía no hay meses registrados. Marca tu período desde Inicio o Calendario.",
                        color = AppThemeColors.muted,
                        fontSize = 13.sp
                    )
                } else {
                    history.take(24).forEachIndexed { i, h ->
                        if (i > 0) HorizontalDivider(color = AppThemeColors.line)
                        val end = h.start + h.periodLength - 1
                        val civil = Dates.toCivil(h.start)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(AppThemeColors.pinkSoft),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    Dates.monthShort(h.start),
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = AppThemeColors.primaryDark
                                )
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                Text(
                                    "Período del ${Dates.rangeLabel(h.start, end)} ${civil[0]}",
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 14.sp,
                                    color = AppThemeColors.ink
                                )
                                Text(
                                    plural(h.periodLength, "día", "días") + " de período · " +
                                        (h.cycleLength?.let { "ciclo de ${plural(it, "día", "días")}" } ?: "ciclo en curso"),
                                    color = AppThemeColors.muted,
                                    fontSize = 12.sp
                                )
                            }
                        }
                    }
                }
            }

            // Síntomas
            if (state.logs.isNotEmpty()) {
                val moodCounts = state.logs.values.filter { it.mood >= 0 }.groupingBy { it.mood }.eachCount()
                val topMood = moodCounts.maxByOrNull { it.value }?.key
                SoftCard(Modifier.fillMaxWidth()) {
                    Text("Tus registros", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = AppThemeColors.ink)
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "Has registrado síntomas en ${plural(state.logs.size, "día", "días")}.",
                        fontSize = 14.sp,
                        color = AppThemeColors.ink
                    )
                    if (topMood != null && topMood in Labels.MOODS.indices) {
                        Text(
                            "Ánimo más frecuente: ${Labels.MOODS[topMood]}",
                            fontSize = 14.sp,
                            color = AppThemeColors.muted
                        )
                    }
                }
            }

            // Consejos según la fase
            val phase = status?.phase
            Text(
                if (phase != null) "Consejos para tu ${phase.label.lowercase()}" else "Consejos para empezar",
                fontSize = 18.sp,
                fontWeight = FontWeight.ExtraBold,
                color = AppThemeColors.ink
            )
            val daily = Tips.daily(phase, today)
            SoftCard(Modifier.fillMaxWidth(), containerColor = AppThemeColors.pinkSoft, borderColor = AppThemeColors.primary) {
                Text("CONSEJO DEL DÍA", color = AppThemeColors.primaryDark, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.8.sp)
                Spacer(Modifier.height(6.dp))
                Text("${daily.emoji}  ${daily.title}", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = AppThemeColors.ink)
                Spacer(Modifier.height(4.dp))
                Text(daily.body, fontSize = 14.sp, color = AppThemeColors.ink)
            }
            Tips.others(phase, today, 2).forEach { tip ->
                SoftCard(Modifier.fillMaxWidth()) {
                    Text("${tip.emoji}  ${tip.title}", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = AppThemeColors.ink)
                    Spacer(Modifier.height(4.dp))
                    Text(tip.body, fontSize = 13.sp, color = AppThemeColors.muted)
                }
            }

            Spacer(Modifier.height(8.dp))
        }
    }
}

@Composable
private fun StatTile(title: String, value: String, caption: String, modifier: Modifier) {
    SoftCard(modifier = modifier, contentPadding = 14.dp) {
        Text(title, color = AppThemeColors.muted, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.6.sp)
        Spacer(Modifier.height(6.dp))
        Text(value, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, color = AppThemeColors.ink)
        Text(caption, fontSize = 11.sp, color = AppThemeColors.muted)
    }
}

@Composable
private fun Bar(value: Int, max: Float, label: String) {
    val maxHeight: Dp = 110.dp
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value.toString(), fontSize = 12.sp, fontWeight = FontWeight.Bold, color = AppThemeColors.ink)
        Spacer(Modifier.height(4.dp))
        Box(
            modifier = Modifier
                .width(26.dp)
                .height(maxHeight * (value / max).coerceIn(0.1f, 1f))
                .clip(RoundedCornerShape(topStart = 10.dp, topEnd = 10.dp, bottomStart = 4.dp, bottomEnd = 4.dp))
                .background(
                    if (value in CycleDefaults.MIN_CYCLE..CycleDefaults.MAX_CYCLE) AppThemeColors.primary else AppThemeColors.secondary
                )
        )
        Spacer(Modifier.height(4.dp))
        Text(label, fontSize = 11.sp, color = AppThemeColors.muted, textAlign = TextAlign.Center)
    }
}
