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
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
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
import com.example.ctrlfem.ui.theme.AppThemeColors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    state: AppState,
    onRegisterPeriod: () -> Unit,
    onSymptoms: (Int) -> Unit
) {
    val engine = state.engine
    val today = state.today
    var selected by rememberSaveable { mutableStateOf(today) }
    var discreetMode by rememberSaveable { mutableStateOf(false) }
    var showPhaseSheet by rememberSaveable { mutableStateOf(false) }

    val status = engine.status(today)
    val civil = Dates.toCivil(today)
    val selectedInfo = engine.infoFor(selected)
    val selectedLog = state.logs[selected]

    val isDelayed = status != null && status.daysToPeriod < -7
    val hasIrregularHistory = engine.cycleLengths.any { it < 21 || it > 35 }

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
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Encabezado con modo discreto
            Row(verticalAlignment = Alignment.CenterVertically) {
                LogoMark(size = 42.dp)
                Spacer(Modifier.size(10.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        text = buildAnnotatedString {
                            append("Ctrl")
                            withStyle(SpanStyle(color = AppThemeColors.primary)) { append("+") }
                            append("Fem")
                        },
                        fontSize = 20.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = AppThemeColors.ink
                    )
                    Text("Tu ciclo en sintonía", color = AppThemeColors.muted, fontSize = 12.sp)
                }
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(if (discreetMode) AppThemeColors.pinkSoft else AppThemeColors.cardBg)
                        .clickable { discreetMode = !discreetMode }
                        .padding(8.dp)
                ) {
                    AppIconView(
                        icon = if (discreetMode) AppIcon.EyeOff else AppIcon.Eye,
                        tint = if (discreetMode) AppThemeColors.primaryDark else AppThemeColors.muted,
                        size = 20.dp
                    )
                }
                Spacer(Modifier.size(6.dp))
                Pill(Dates.monthYearShort(civil[0], civil[1]), AppThemeColors.cardBg, AppThemeColors.ink)
            }

            Text(
                "Hola, ${state.user?.name ?: ""} 👋",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = AppThemeColors.ink
            )

            // Tira semanal
            SoftCard(Modifier.fillMaxWidth(), contentPadding = 8.dp) {
                Row(Modifier.fillMaxWidth()) {
                    for (d in (today - 3)..(today + 3)) {
                        val info = engine.infoFor(d)
                        val dots = ArrayList<Color>()
                        if (info.isPeriod || info.isPredictedPeriod) dots.add(AppThemeColors.primaryDark)
                        if (info.isFertile || info.isOvulation) dots.add(AppThemeColors.secondary)
                        if (state.logs[d]?.sex == true) dots.add(Color(0xFFE53935))
                        else if (state.logs.containsKey(d)) dots.add(AppThemeColors.purple)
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

                    // Insignia interactiva de fase
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(chipBg)
                            .clickable { showPhaseSheet = true }
                            .padding(horizontal = 14.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            if (discreetMode) "Vista discreta 🔒" else (phase?.label ?: "Sin datos todavía"),
                            color = chipFg,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.size(6.dp))
                        AppIconView(AppIcon.Info, chipFg, 14.dp)
                    }

                    Spacer(Modifier.height(12.dp))

                    CycleRing(
                        cycleDay = if (discreetMode) null else status?.cycleDay,
                        cycleLength = status?.cycleLength ?: engine.avgCycleLength,
                        periodLength = status?.periodLength ?: engine.avgPeriodLength,
                        fertileStart = status?.fertileStartOffset ?: 0,
                        fertileEnd = status?.fertileEndOffset ?: 0,
                        phaseText = when {
                            discreetMode -> "Privacidad activa"
                            status == null -> "Registra tu período"
                            status.isOvulationDay -> "Ovulación"
                            status.inFertileWindow -> "Ventana fértil"
                            else -> phase?.label ?: ""
                        }
                    )
                    Spacer(Modifier.height(10.dp))

                    if (discreetMode) {
                        Text(
                            "Predicción protegida en modo discreto",
                            textAlign = TextAlign.Center,
                            color = AppThemeColors.muted,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium
                        )
                    } else if (status == null) {
                        Text(
                            "Marca el primer día de tu último período para empezar a ver tus predicciones.",
                            textAlign = TextAlign.Center,
                            color = AppThemeColors.muted,
                            fontSize = 14.sp
                        )
                    } else {
                        Text(
                            countdownText(status),
                            textAlign = TextAlign.Center,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = AppThemeColors.ink
                        )
                        fertileText(status)?.let {
                            Text(
                                it,
                                textAlign = TextAlign.Center,
                                color = AppThemeColors.secondaryDeep,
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
                            leading = { AppIconView(AppIcon.Drop, if (AppThemeColors.isDark) AppThemeColors.bg else AppThemeColors.ink, 18.dp) }
                        )
                        SoftButton(
                            text = "Registrar síntomas",
                            onClick = { onSymptoms(if (selected > today) today else selected) },
                            modifier = Modifier.weight(1f),
                            leading = { AppIconView(AppIcon.Plus, AppThemeColors.primaryDark, 18.dp) }
                        )
                    }
                }
            }

            // Alerta suave de variación o irregularidad
            if (isDelayed || hasIrregularHistory) {
                SoftCard(
                    Modifier.fillMaxWidth(),
                    containerColor = AppThemeColors.blush,
                    borderColor = AppThemeColors.line
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        AppIconView(AppIcon.Info, AppThemeColors.primaryDark, 22.dp)
                        Spacer(Modifier.size(10.dp))
                        Column {
                            Text(
                                "💡 Notamos una variación en tu patrón habitual",
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = AppThemeColors.ink
                            )
                            Spacer(Modifier.height(2.dp))
                            Text(
                                if (isDelayed) "Tu período lleva un retraso respecto a tu promedio habitual. Factores como estrés, cambios de descanso o rutina son comunes. Si continúa, consulta a tu médico."
                                else "Se han detectado variaciones en la duración de tus ciclos recientes (menores a 21 o mayores a 35 días). Puedes darle seguimiento en tus estadísticas.",
                                fontSize = 12.sp,
                                color = AppThemeColors.muted
                            )
                        }
                    }
                }
            }

            // Alerta si hay relaciones sin protección en ventana fértil / ovulación
            if (selectedLog?.sexProtection == 2 && (selectedInfo.isFertile || selectedInfo.isOvulation)) {
                SoftCard(
                    Modifier.fillMaxWidth(),
                    containerColor = AppThemeColors.pinkSoft,
                    borderColor = AppThemeColors.primaryDark
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        AppIconView(AppIcon.Alert, AppThemeColors.primaryDark, 24.dp)
                        Spacer(Modifier.size(10.dp))
                        Column {
                            Text(
                                "⚠️ Alta probabilidad de embarazo",
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = AppThemeColors.primaryDark
                            )
                            Text(
                                "Has registrado relaciones sin protección durante la ventana fértil u ovulación.",
                                fontSize = 12.sp,
                                color = AppThemeColors.ink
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
                        color = AppThemeColors.muted,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.8.sp
                    )
                    if (selected <= today) {
                        TextButton(onClick = { onSymptoms(selected) }) {
                            Text(
                                if (selectedLog == null) "Agregar" else "Editar",
                                color = AppThemeColors.primaryDark,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
                Text(
                    describeDay(selectedInfo),
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp,
                    color = AppThemeColors.ink
                )
                Spacer(Modifier.height(8.dp))
                if (selected > today) {
                    Text(
                        "Estimación según tu ciclo. Aún no puedes registrar días futuros.",
                        color = AppThemeColors.muted,
                        fontSize = 13.sp
                    )
                } else if (selectedLog == null) {
                    Text("Aún no registras nada para este día.", color = AppThemeColors.muted, fontSize = 13.sp)
                } else {
                    logLabels(selectedLog).chunked(2).forEach { rowChips ->
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.padding(bottom = 6.dp)
                        ) {
                            rowChips.forEach { label ->
                                Pill(
                                    label,
                                    if (label.startsWith("Ánimo")) AppThemeColors.lavender else AppThemeColors.blush,
                                    if (label.startsWith("Ánimo")) AppThemeColors.purple else AppThemeColors.ink
                                )
                            }
                        }
                    }
                    if (selectedLog.notes.isNotBlank()) {
                        Text(
                            selectedLog.notes,
                            color = AppThemeColors.muted,
                            fontSize = 13.sp,
                            modifier = Modifier.padding(top = 2.dp)
                        )
                    }
                }
            }

            // Consejo del día
            val tip = Tips.daily(status?.phase, today)
            SoftCard(Modifier.fillMaxWidth(), containerColor = AppThemeColors.pinkSoft, borderColor = AppThemeColors.primary) {
                Text("CONSEJO DEL DÍA", color = AppThemeColors.primaryDark, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.8.sp)
                Spacer(Modifier.height(6.dp))
                Text("${tip.emoji}  ${tip.title}", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = AppThemeColors.ink)
                Spacer(Modifier.height(4.dp))
                Text(tip.body, fontSize = 14.sp, color = AppThemeColors.ink)
            }

            Spacer(Modifier.height(8.dp))
        }
    }

    if (showPhaseSheet) {
        PhaseInfoBottomSheet(
            initialPhase = status?.phase ?: Phase.MENSTRUAL,
            onDismiss = { showPhaseSheet = false }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PhaseInfoBottomSheet(
    initialPhase: Phase,
    onDismiss: () -> Unit
) {
    var selectedPhase by rememberSaveable { mutableStateOf(initialPhase.ordinal) }
    val phases = Phase.entries.toTypedArray()
    val current = phases[selectedPhase]

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = AppThemeColors.cardBg
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 16.dp)
        ) {
            Text("Guía de Fases del Ciclo", fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, color = AppThemeColors.ink)
            Spacer(Modifier.height(12.dp))

            // Selector de fases
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(AppThemeColors.blush)
                    .padding(4.dp)
            ) {
                phases.forEachIndexed { idx, p ->
                    val sel = idx == selectedPhase
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (sel) AppThemeColors.cardBg else AppThemeColors.blush)
                            .clickable { selectedPhase = idx }
                            .padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            p.label.replace("Fase ", "").replace("de ", ""),
                            fontSize = 11.sp,
                            fontWeight = if (sel) FontWeight.Bold else FontWeight.Medium,
                            color = if (sel) AppThemeColors.primaryDark else AppThemeColors.muted,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }

            Spacer(Modifier.height(16.dp))

            // Detalle de la fase seleccionada
            SoftCard(
                modifier = Modifier.fillMaxWidth(),
                containerColor = AppThemeColors.pinkSoft,
                borderColor = AppThemeColors.primary,
                contentPadding = 16.dp
            ) {
                Text(current.label, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = AppThemeColors.primaryDark)
                Spacer(Modifier.height(8.dp))

                when (current) {
                    Phase.MENSTRUAL -> {
                        Text("🧪 Nivel Hormonal:", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = AppThemeColors.ink)
                        Text("Estrógenos y progesterona en su punto más bajo. El cuerpo renueva el endometrio.", fontSize = 13.sp, color = AppThemeColors.ink)
                        Spacer(Modifier.height(8.dp))
                        Text("✨ Ánimo y Energía:", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = AppThemeColors.ink)
                        Text("Necesidad natural de descanso, introspección y ritmo pausado.", fontSize = 13.sp, color = AppThemeColors.ink)
                        Spacer(Modifier.height(8.dp))
                        Text("🥬 Bienestar y Nutrición:", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = AppThemeColors.ink)
                        Text("Infusiones tibias, alimentos ricos en hierro (espinaca, lentejas) y estiramientos suaves.", fontSize = 13.sp, color = AppThemeColors.ink)
                    }
                    Phase.FOLLICULAR -> {
                        Text("🧪 Nivel Hormonal:", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = AppThemeColors.ink)
                        Text("Los estrógenos comienzan a subir gradualmente.", fontSize = 13.sp, color = AppThemeColors.ink)
                        Spacer(Modifier.height(8.dp))
                        Text("✨ Ánimo y Energía:", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = AppThemeColors.ink)
                        Text("Sensación de ligereza, energía renovada, optimismo y mayor creatividad.", fontSize = 13.sp, color = AppThemeColors.ink)
                        Spacer(Modifier.height(8.dp))
                        Text("🥬 Bienestar y Nutrición:", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = AppThemeColors.ink)
                        Text("Momento ideal para nuevos proyectos, entrenamiento físico y alimentos frescos/al vapor.", fontSize = 13.sp, color = AppThemeColors.ink)
                    }
                    Phase.OVULATION -> {
                        Text("🧪 Nivel Hormonal:", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = AppThemeColors.ink)
                        Text("Pico de estrógenos y hormona luteinizante (LH). Se libera el óvulo.", fontSize = 13.sp, color = AppThemeColors.ink)
                        Spacer(Modifier.height(8.dp))
                        Text("✨ Ánimo y Energía:", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = AppThemeColors.ink)
                        Text("Pico máximo de energía, sociabilidad y comunicación fluida.", fontSize = 13.sp, color = AppThemeColors.ink)
                        Spacer(Modifier.height(8.dp))
                        Text("🥬 Bienestar y Nutrición:", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = AppThemeColors.ink)
                        Text("Ventana fértil del ciclo. Alimentos antioxidantes, vegetales de hoja verde y buena hidratación.", fontSize = 13.sp, color = AppThemeColors.ink)
                    }
                    Phase.LUTEAL -> {
                        Text("🧪 Nivel Hormonal:", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = AppThemeColors.ink)
                        Text("Dominio de la progesterona que prepara el cuerpo.", fontSize = 13.sp, color = AppThemeColors.ink)
                        Spacer(Modifier.height(8.dp))
                        Text("✨ Ánimo y Energía:", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = AppThemeColors.ink)
                        Text("La energía baja progresivamente. Mayor sensibilidad y búsqueda de autocuidado.", fontSize = 13.sp, color = AppThemeColors.ink)
                        Spacer(Modifier.height(8.dp))
                        Text("🥬 Bienestar y Nutrición:", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = AppThemeColors.ink)
                        Text("Carbohidratos complejos (camote, avena), magnesio y ejercicios moderados.", fontSize = 13.sp, color = AppThemeColors.ink)
                    }
                }
            }

            Spacer(Modifier.height(16.dp))
            PrimaryButton(
                text = "Entendido",
                onClick = onDismiss,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(16.dp))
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
            .background(if (selected) AppThemeColors.primary else Color.Transparent)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(letter, fontSize = 11.sp, color = if (selected) (if (AppThemeColors.isDark) AppThemeColors.bg else AppThemeColors.ink) else AppThemeColors.muted, fontWeight = FontWeight.Medium)
        Spacer(Modifier.height(4.dp))
        Text(dayNum.toString(), fontSize = 15.sp, fontWeight = FontWeight.Bold, color = if (selected) (if (AppThemeColors.isDark) AppThemeColors.bg else AppThemeColors.ink) else AppThemeColors.ink)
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
        Chance.LOW -> AppThemeColors.primary
        Chance.MEDIUM -> AppThemeColors.secondary
        Chance.HIGH -> AppThemeColors.secondary
    }
    val bg = if (chance == Chance.LOW) AppThemeColors.blush else AppThemeColors.secondaryBg
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(bg)
            .padding(horizontal = 14.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Dot(dotColor, 8.dp)
        Spacer(Modifier.size(8.dp))
        Text(chanceText(chance), fontSize = 12.sp, fontWeight = FontWeight.Medium, color = AppThemeColors.ink)
    }
}

@Composable
private fun phaseColors(phase: Phase?): Pair<Color, Color> = when (phase) {
    Phase.MENSTRUAL -> AppThemeColors.pinkSoft to AppThemeColors.ink
    Phase.FOLLICULAR -> AppThemeColors.blush to AppThemeColors.primaryDark
    Phase.OVULATION -> AppThemeColors.secondaryBg to AppThemeColors.secondaryDeep
    Phase.LUTEAL -> AppThemeColors.lavender to AppThemeColors.purple
    null -> AppThemeColors.line to AppThemeColors.muted
}
