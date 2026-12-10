package com.example.ctrlfem.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ctrlfem.AppState
import com.example.ctrlfem.content.Tips
import com.example.ctrlfem.data.Chance
import com.example.ctrlfem.data.Dates
import com.example.ctrlfem.data.Phase
import com.example.ctrlfem.ui.chanceText
import com.example.ctrlfem.ui.components.AppIcon
import com.example.ctrlfem.ui.components.AppIconView
import com.example.ctrlfem.ui.components.Dot
import com.example.ctrlfem.ui.components.LogoMark
import com.example.ctrlfem.ui.components.Pill
import com.example.ctrlfem.ui.components.PrimaryButton
import com.example.ctrlfem.ui.components.SoftButton
import com.example.ctrlfem.ui.components.SoftCard
import com.example.ctrlfem.ui.countdownText
import com.example.ctrlfem.ui.describeDay
import com.example.ctrlfem.ui.fertileText
import com.example.ctrlfem.ui.logLabels
import com.example.ctrlfem.ui.theme.CfBlush
import com.example.ctrlfem.ui.theme.CfCyan
import com.example.ctrlfem.ui.theme.CfCyanBg
import com.example.ctrlfem.ui.theme.CfCyanDeep
import com.example.ctrlfem.ui.theme.CfCyanLight
import com.example.ctrlfem.ui.theme.CfInk
import com.example.ctrlfem.ui.theme.CfLavender
import com.example.ctrlfem.ui.theme.CfLine
import com.example.ctrlfem.ui.theme.CfMuted
import com.example.ctrlfem.ui.theme.CfPink
import com.example.ctrlfem.ui.theme.CfPinkSoft
import com.example.ctrlfem.ui.theme.CfPinkStrong
import com.example.ctrlfem.ui.theme.CfPurple
import com.example.ctrlfem.ui.theme.CfRose
import com.example.ctrlfem.ui.theme.CfWhite

@Composable
fun HomeScreen(
    state: AppState,
    onRegisterPeriod: () -> Unit,
    onSymptoms: (Int) -> Unit
) {
    val engine = state.engine
    val today = state.today
    var selected by rememberSaveable { mutableStateOf(today) }
    val status = engine.status(today)
    val civil = Dates.toCivil(today)
    val selectedInfo = engine.infoFor(selected)
    val selectedLog = state.logs[selected]

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(CfBlush, CfWhite)))
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Encabezado
            Row(verticalAlignment = Alignment.CenterVertically) {
                LogoMark(size = 42.dp)
                Spacer(Modifier.size(10.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        text = buildAnnotatedString {
                            append("Ctrl")
                            withStyle(SpanStyle(color = CfPinkStrong)) { append("+") }
                            append("Fem")
                        },
                        fontSize = 20.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text("Tu ciclo en sintonía", color = CfMuted, fontSize = 12.sp)
                }
                Pill(Dates.monthYearShort(civil[0], civil[1]), CfWhite, CfInk)
            }

            Text(
                "Hola, ${state.user?.name ?: ""} 👋",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )

            // Tira semanal
            SoftCard(Modifier.fillMaxWidth(), contentPadding = 8.dp) {
                Row(Modifier.fillMaxWidth()) {
                    for (d in (today - 3)..(today + 3)) {
                        val info = engine.infoFor(d)
                        val dots = ArrayList<Color>()
                        if (info.isPeriod || info.isPredictedPeriod) dots.add(CfRose)
                        if (info.isFertile || info.isOvulation) dots.add(CfCyan)
                        if (state.logs[d]?.sex == true) dots.add(Color(0xFFE53935))
                        else if (state.logs.containsKey(d)) dots.add(CfPurple)
                        WeekDayCell(
                            date = d,
                            selected = d == selected,
                            dots = dots,
                            onClick = { selected = d }
                        )
                    }
                }
            }

            // Tarjeta principal del ciclo
            SoftCard(Modifier.fillMaxWidth(), contentPadding = 20.dp) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    val phase = status?.phase
                    val (chipBg, chipFg) = phaseColors(phase)
                    Pill(phase?.label ?: "Sin datos todavía", chipBg, chipFg)
                    Spacer(Modifier.height(12.dp))

                    CycleRing(
                        cycleDay = status?.cycleDay,
                        cycleLength = status?.cycleLength ?: engine.avgCycleLength,
                        periodLength = status?.periodLength ?: engine.avgPeriodLength,
                        fertileStart = status?.fertileStartOffset ?: 0,
                        fertileEnd = status?.fertileEndOffset ?: 0,
                        phaseText = when {
                            status == null -> "Registra tu período"
                            status.isOvulationDay -> "Ovulación"
                            status.inFertileWindow -> "Ventana fértil"
                            else -> phase?.label ?: ""
                        }
                    )
                    Spacer(Modifier.height(10.dp))

                    if (status == null) {
                        Text(
                            "Marca el primer día de tu último período para empezar a ver tus predicciones.",
                            textAlign = TextAlign.Center,
                            color = CfMuted,
                            fontSize = 14.sp
                        )
                    } else {
                        Text(
                            countdownText(status),
                            textAlign = TextAlign.Center,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
                        )
                        fertileText(status)?.let {
                            Text(
                                it,
                                textAlign = TextAlign.Center,
                                color = CfCyanDeep,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 13.sp,
                                modifier = Modifier.padding(top = 2.dp)
                            )
                        }
                        Spacer(Modifier.height(12.dp))
                        ChancePill(status.chance)
                    }

                    Spacer(Modifier.height(18.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        PrimaryButton(
                            text = "Registrar período",
                            onClick = onRegisterPeriod,
                            modifier = Modifier.weight(1f),
                            leading = { AppIconView(AppIcon.Drop, CfInk, 18.dp) }
                        )
                        SoftButton(
                            text = "Registrar síntomas",
                            onClick = { onSymptoms(if (selected > today) today else selected) },
                            modifier = Modifier.weight(1f),
                            leading = { AppIconView(AppIcon.Plus, CfRose, 18.dp) }
                        )
                    }
                }
            }

            // Alerta si hay relaciones sin protección en ventana fértil / ovulación
            if (selectedLog?.sexProtection == 2 && (selectedInfo.isFertile || selectedInfo.isOvulation)) {
                SoftCard(
                    Modifier.fillMaxWidth(),
                    containerColor = CfPinkSoft,
                    borderColor = CfRose
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        AppIconView(AppIcon.Alert, CfRose, 24.dp)
                        Spacer(Modifier.size(10.dp))
                        Column {
                            Text(
                                "⚠️ Alta probabilidad de embarazo",
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = CfRose
                            )
                            Text(
                                "Has registrado relaciones sin protección durante la ventana fértil u ovulación.",
                                fontSize = 12.sp,
                                color = CfInk
                            )
                        }
                    }
                }
            }

            // Registro del día seleccionado
            SoftCard(Modifier.fillMaxWidth()) {
                val cycleDay = selectedInfo.cycleDay
                val title = when {
                    selected == today && cycleDay != null -> "TU REGISTRO DE HOY · DÍA $cycleDay"
                    selected == today -> "TU REGISTRO DE HOY"
                    cycleDay != null -> "TU REGISTRO · ${Dates.shortDate(selected).uppercase()} · DÍA $cycleDay"
                    else -> "TU REGISTRO · ${Dates.shortDate(selected).uppercase()}"
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        title,
                        modifier = Modifier.weight(1f),
                        color = CfMuted,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.8.sp
                    )
                    if (selected <= today) {
                        TextButton(onClick = { onSymptoms(selected) }) {
                            Text(
                                if (selectedLog == null) "Agregar" else "Editar",
                                color = CfRose,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
                Text(
                    describeDay(selectedInfo),
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp
                )
                Spacer(Modifier.height(8.dp))
                if (selected > today) {
                    Text(
                        "Estimación según tu ciclo. Aún no puedes registrar días futuros.",
                        color = CfMuted,
                        fontSize = 13.sp
                    )
                } else if (selectedLog == null) {
                    Text("Aún no registras nada para este día.", color = CfMuted, fontSize = 13.sp)
                } else {
                    logLabels(selectedLog).chunked(2).forEach { rowChips ->
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.padding(bottom = 6.dp)
                        ) {
                            rowChips.forEach { label ->
                                Pill(
                                    label,
                                    if (label.startsWith("Ánimo")) CfLavender else CfBlush,
                                    if (label.startsWith("Ánimo")) CfPurple else CfInk
                                )
                            }
                        }
                    }
                    if (selectedLog.notes.isNotBlank()) {
                        Text(
                            selectedLog.notes,
                            color = CfMuted,
                            fontSize = 13.sp,
                            modifier = Modifier.padding(top = 2.dp)
                        )
                    }
                }
            }

            // Consejo del día
            val tip = Tips.daily(status?.phase, today)
            SoftCard(Modifier.fillMaxWidth(), containerColor = CfPinkSoft, borderColor = CfPink) {
                Text("CONSEJO DEL DÍA", color = CfRose, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.8.sp)
                Spacer(Modifier.height(6.dp))
                Text("${tip.emoji}  ${tip.title}", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Spacer(Modifier.height(4.dp))
                Text(tip.body, fontSize = 14.sp, color = CfInk)
            }

            Spacer(Modifier.height(8.dp))
        }
    }
}

@Composable
private fun RowScope.WeekDayCell(
    date: Int,
    selected: Boolean,
    dots: List<Color>,
    onClick: () -> Unit
) {
    val dayNum = Dates.toCivil(date)[2]
    val letter = Dates.WEEKDAY_LETTERS[Dates.dayOfWeek(date)]
    Column(
        modifier = Modifier
            .weight(1f)
            .padding(horizontal = 2.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(if (selected) CfPinkStrong else Color.Transparent)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(letter, fontSize = 11.sp, color = if (selected) CfInk else CfMuted, fontWeight = FontWeight.Medium)
        Spacer(Modifier.height(4.dp))
        Text(dayNum.toString(), fontSize = 15.sp, fontWeight = FontWeight.Bold, color = CfInk)
        Spacer(Modifier.height(4.dp))
        Row(
            modifier = Modifier.height(6.dp),
            horizontalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            dots.forEach { Dot(it, 5.dp) }
        }
    }
}

@Composable
private fun ChancePill(chance: Chance) {
    val dotColor = when (chance) {
        Chance.LOW -> CfPinkStrong
        Chance.MEDIUM -> CfCyanLight
        Chance.HIGH -> CfCyan
    }
    val bg = if (chance == Chance.LOW) CfBlush else CfCyanBg
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(bg)
            .padding(horizontal = 14.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Dot(dotColor, 8.dp)
        Spacer(Modifier.size(8.dp))
        Text(chanceText(chance), fontSize = 12.sp, fontWeight = FontWeight.Medium, color = CfInk)
    }
}

private fun phaseColors(phase: Phase?): Pair<Color, Color> = when (phase) {
    Phase.MENSTRUAL -> CfPink to CfInk
    Phase.FOLLICULAR -> CfPinkSoft to CfRose
    Phase.OVULATION -> CfCyanBg to CfCyanDeep
    Phase.LUTEAL -> CfLavender to CfPurple
    null -> CfLine to CfMuted
}
