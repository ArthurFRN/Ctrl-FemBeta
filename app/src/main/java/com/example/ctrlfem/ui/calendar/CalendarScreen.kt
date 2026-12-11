package com.example.ctrlfem.ui.calendar

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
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
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ctrlfem.AppState
import com.example.ctrlfem.data.DayInfo
import com.example.ctrlfem.data.Dates
import com.example.ctrlfem.ui.components.AppIcon
import com.example.ctrlfem.ui.components.AppIconView
import com.example.ctrlfem.ui.components.Pill
import com.example.ctrlfem.ui.components.PrimaryButton
import com.example.ctrlfem.ui.components.SoftButton
import com.example.ctrlfem.ui.components.SoftCard
import com.example.ctrlfem.ui.describeDay
import com.example.ctrlfem.ui.logLabels
import com.example.ctrlfem.ui.theme.AppThemeColors

@Composable
fun CalendarScreen(state: AppState, onSymptoms: (Int) -> Unit) {
    val context = LocalContext.current
    val today = state.today
    val engine = state.engine
    val t = Dates.toCivil(today)

    var year by rememberSaveable { mutableStateOf(t[0]) }
    var month by rememberSaveable { mutableStateOf(t[1]) }
    var selected by rememberSaveable { mutableStateOf(today) }
    var editMode by rememberSaveable { mutableStateOf(false) }

    val monthsFromToday = (year - t[0]) * 12 + (month - t[1])
    fun shiftMonth(delta: Int) {
        var m = month + delta
        var y = year
        if (m > 12) { m = 1; y++ } else if (m < 1) { m = 12; y-- }
        month = m
        year = y
    }

    val first = Dates.fromCivil(year, month, 1)
    val offset = Dates.dayOfWeek(first)
    val daysInMonth = Dates.daysInMonth(year, month)
    val rows = (offset + daysInMonth + 6) / 7

    fun onDayTap(date: Int) {
        selected = date
        if (editMode) {
            if (!state.togglePeriodDay(date)) {
                Toast.makeText(context, "No puedes registrar días futuros.", Toast.LENGTH_SHORT).show()
            }
        }
    }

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
            Text("Calendario", fontSize = 26.sp, fontWeight = FontWeight.ExtraBold, color = AppThemeColors.ink)

            SoftCard(Modifier.fillMaxWidth(), contentPadding = 12.dp) {
                // Navegación de mes
                Row(verticalAlignment = Alignment.CenterVertically) {
                    NavArrow(AppIcon.ChevronLeft, "Mes anterior", monthsFromToday > -60) { shiftMonth(-1) }
                    Text(
                        Dates.monthYear(year, month),
                        modifier = Modifier.weight(1f),
                        textAlign = TextAlign.Center,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = AppThemeColors.ink
                    )
                    NavArrow(AppIcon.ChevronRight, "Mes siguiente", monthsFromToday < 12) { shiftMonth(1) }
                }
                if (monthsFromToday != 0) {
                    TextButton(
                        onClick = { year = t[0]; month = t[1]; selected = today },
                        modifier = Modifier.align(Alignment.CenterHorizontally)
                    ) {
                        Text("Ir a hoy", color = AppThemeColors.primaryDark, fontWeight = FontWeight.Bold)
                    }
                }

                // Días de la semana
                Row(Modifier.fillMaxWidth().padding(top = 6.dp)) {
                    Dates.WEEKDAY_LETTERS.forEach {
                        Text(
                            it,
                            modifier = Modifier.weight(1f),
                            textAlign = TextAlign.Center,
                            color = AppThemeColors.muted,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
                Spacer(Modifier.height(4.dp))

                // Cuadrícula
                for (r in 0 until rows) {
                    Row(Modifier.fillMaxWidth()) {
                        for (c in 0 until 7) {
                            val dayNum = r * 7 + c - offset + 1
                            if (dayNum in 1..daysInMonth) {
                                val date = first + dayNum - 1
                                DayCell(
                                    dayNumber = dayNum,
                                    info = engine.infoFor(date),
                                    isToday = date == today,
                                    isSelected = date == selected,
                                    hasLog = state.logs.containsKey(date),
                                    sexProtection = state.logs[date]?.sexProtection ?: 0,
                                    onClick = { onDayTap(date) }
                                )
                            } else {
                                Spacer(Modifier.weight(1f).aspectRatio(1f))
                            }
                        }
                    }
                }
            }

            // Leyenda
            SoftCard(Modifier.fillMaxWidth(), contentPadding = 12.dp) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    LegendItem("Período", Modifier.weight(1f)) { LegendSwatch(AppThemeColors.primary) }
                    LegendItem("Período estimado", Modifier.weight(1.3f)) { LegendSwatch(AppThemeColors.pinkSoft, dashed = true) }
                }
                Spacer(Modifier.height(8.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    LegendItem("Ventana fértil", Modifier.weight(1f)) { LegendSwatch(AppThemeColors.secondaryBg, border = AppThemeColors.secondary) }
                    LegendItem("Ovulación", Modifier.weight(1.3f)) { LegendSwatch(AppThemeColors.secondary) }
                }
                Spacer(Modifier.height(8.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    LegendItem("Relaciones sexuales", Modifier.weight(1f)) {
                        AppIconView(AppIcon.Heart, Color(0xFFE53935), 16.dp)
                    }
                }
            }

            // Modo edición rápida
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(if (editMode) AppThemeColors.pinkSoft else AppThemeColors.cardBg)
                    .border(1.dp, if (editMode) AppThemeColors.primary else AppThemeColors.line, RoundedCornerShape(20.dp))
                    .clickable(role = Role.Switch) { editMode = !editMode }
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                AppIconView(AppIcon.Drop, if (editMode) AppThemeColors.primaryDark else AppThemeColors.primaryDark, 20.dp)
                Spacer(Modifier.size(10.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        if (editMode) "Marcando período: toca los días" else "Marcar días de período",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = AppThemeColors.ink
                    )
                    Text(
                        if (editMode) "Toca de nuevo un día para quitarlo. Pulsa aquí para terminar."
                        else "Actívalo y toca los días en que te llegó la regla.",
                        fontSize = 12.sp,
                        color = AppThemeColors.muted
                    )
                }
                if (editMode) AppIconView(AppIcon.Check, AppThemeColors.primaryDark, 22.dp)
            }

            // Detalle del día seleccionado
            val info = engine.infoFor(selected)
            val log = state.logs[selected]
            val future = selected > today
            SoftCard(Modifier.fillMaxWidth()) {
                Text(Dates.longDate(selected), fontWeight = FontWeight.ExtraBold, fontSize = 17.sp, color = AppThemeColors.ink)
                val cd = info.cycleDay
                Text(
                    describeDay(info) + if (cd != null) " · Día $cd del ciclo" else "",
                    color = AppThemeColors.muted,
                    fontSize = 13.sp
                )
                if (log != null) {
                    Spacer(Modifier.height(8.dp))
                    logLabels(log).chunked(2).forEach { rowChips ->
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
                    if (log.sexProtection == 2 && (info.isFertile || info.isOvulation)) {
                        Text(
                            "⚠️ Relaciones sin protección en ventana fértil (alta probabilidad de embarazo)",
                            color = AppThemeColors.primaryDark,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }
                }
                Spacer(Modifier.height(10.dp))
                if (future) {
                    Text(
                        "Los días futuros solo muestran estimaciones; no se pueden registrar.",
                        color = AppThemeColors.muted,
                        fontSize = 13.sp
                    )
                } else {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        PrimaryButton(
                            text = if (info.isPeriod) "Quitar período" else "Marcar período",
                            onClick = { state.togglePeriodDay(selected) },
                            modifier = Modifier.weight(1f),
                            leading = { AppIconView(AppIcon.Drop, if (AppThemeColors.isDark) AppThemeColors.bg else AppThemeColors.ink, 16.dp) }
                        )
                        SoftButton(
                            text = if (log == null) "Agregar síntomas" else "Editar síntomas",
                            onClick = { onSymptoms(selected) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            Text(
                "Las fechas estimadas se recalculan con el promedio real de tus ciclos. " +
                    "Son una referencia y no sustituyen la consulta médica ni sirven como método anticonceptivo.",
                color = AppThemeColors.muted,
                fontSize = 11.sp
            )
            Spacer(Modifier.height(8.dp))
        }
    }
}

@Composable
private fun NavArrow(icon: AppIcon, description: String, enabled: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .size(44.dp)
            .clip(CircleShape)
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick)
            .semantics { contentDescription = description },
        contentAlignment = Alignment.Center
    ) {
        AppIconView(icon, if (enabled) AppThemeColors.primaryDark else AppThemeColors.line, 24.dp)
    }
}

private fun Modifier.dashedCircleBorder(color: Color): Modifier = this.drawBehind {
    val sw = 1.5.dp.toPx()
    drawCircle(
        color = color,
        radius = (size.minDimension - sw) / 2f,
        style = Stroke(width = sw, pathEffect = PathEffect.dashPathEffect(floatArrayOf(9f, 7f), 0f))
    )
}

@Composable
private fun RowScope.DayCell(
    dayNumber: Int,
    info: DayInfo,
    isToday: Boolean,
    isSelected: Boolean,
    hasLog: Boolean,
    sexProtection: Int,
    onClick: () -> Unit
) {
    val bg: Color
    val fg: Color
    when {
        info.isPeriod -> { bg = AppThemeColors.primary; fg = if (AppThemeColors.isDark) AppThemeColors.bg else AppThemeColors.ink }
        info.isOvulation -> { bg = AppThemeColors.secondary; fg = AppThemeColors.ink }
        info.isFertile -> { bg = AppThemeColors.secondaryBg; fg = AppThemeColors.secondaryDeep }
        info.isPredictedPeriod -> { bg = AppThemeColors.pinkSoft; fg = AppThemeColors.primaryDark }
        else -> { bg = Color.Transparent; fg = AppThemeColors.ink }
    }
    val description = "$dayNumber, ${describeDay(info)}" + when (sexProtection) {
        1 -> ", relaciones con protección"
        2 -> ", relaciones sin protección"
        else -> ""
    }

    val heartColor = Color(0xFFE53935)

    Box(
        modifier = Modifier
            .weight(1f)
            .aspectRatio(1f)
            .padding(2.dp),
        contentAlignment = Alignment.Center
    ) {
        // Círculo interactivo del día
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(CircleShape)
                .background(bg)
                .then(
                    if (info.isFertile && !info.isOvulation) Modifier.border(1.dp, AppThemeColors.secondary, CircleShape)
                    else Modifier
                )
                .then(if (info.isPredictedPeriod) Modifier.dashedCircleBorder(AppThemeColors.primary) else Modifier)
                .then(
                    when {
                        isSelected -> Modifier.border(2.dp, AppThemeColors.ink, CircleShape)
                        isToday -> Modifier.border(1.5.dp, AppThemeColors.primaryDark, CircleShape)
                        else -> Modifier
                    }
                )
                .clickable(role = Role.Button, onClick = onClick)
                .semantics { contentDescription = description },
            contentAlignment = Alignment.Center
        ) {
            Text(
                dayNumber.toString(),
                color = fg,
                fontSize = 14.sp,
                fontWeight = if (isToday || info.isPeriod || info.isOvulation) FontWeight.Bold else FontWeight.Medium
            )

            if (hasLog) {
                Box(
                    Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 3.dp)
                        .size(4.dp)
                        .background(AppThemeColors.purple, CircleShape)
                )
            }
        }

        // Ícono de corazón en la esquina superior derecha del círculo
        if (sexProtection > 0) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .offset(x = 2.dp, y = (-2).dp)
                    .size(15.dp)
                    .clip(CircleShape)
                    .background(AppThemeColors.cardBg)
                    .border(1.dp, AppThemeColors.cardBg, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                AppIconView(
                    AppIcon.Heart,
                    heartColor,
                    12.dp
                )
            }
        }
    }
}

@Composable
private fun LegendItem(label: String, modifier: Modifier, swatch: @Composable () -> Unit) {
    Row(modifier = modifier, verticalAlignment = Alignment.CenterVertically) {
        swatch()
        Spacer(Modifier.size(8.dp))
        Text(label, fontSize = 12.sp, color = AppThemeColors.ink)
    }
}

@Composable
private fun LegendSwatch(color: Color, dashed: Boolean = false, border: Color? = null) {
    Box(
        modifier = Modifier
            .size(18.dp)
            .clip(CircleShape)
            .background(color)
            .then(if (dashed) Modifier.dashedCircleBorder(AppThemeColors.primary) else Modifier)
            .then(if (border != null) Modifier.border(1.dp, border, CircleShape) else Modifier)
    )
}
