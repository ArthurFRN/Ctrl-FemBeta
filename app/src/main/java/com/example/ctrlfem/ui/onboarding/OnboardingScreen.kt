package com.example.ctrlfem.ui.onboarding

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ctrlfem.AppState
import com.example.ctrlfem.data.Dates
import com.example.ctrlfem.ui.components.AppIcon
import com.example.ctrlfem.ui.components.AppIconView
import com.example.ctrlfem.ui.components.LogoMark
import com.example.ctrlfem.ui.components.Pill
import com.example.ctrlfem.ui.components.PrimaryButton
import com.example.ctrlfem.ui.components.SoftButton
import com.example.ctrlfem.ui.components.SoftCard
import com.example.ctrlfem.ui.plural
import com.example.ctrlfem.ui.theme.AppThemeColors

@Composable
fun OnboardingScreen(state: AppState) {
    val today = state.today
    val todayCivil = Dates.toCivil(today)

    var currentStep by rememberSaveable { mutableIntStateOf(1) }
    var selectedStartDay by rememberSaveable { mutableStateOf<Int?>(null) }
    var cycleLength by rememberSaveable { mutableIntStateOf(28) }
    var periodLength by rememberSaveable { mutableIntStateOf(5) }

    // Estado del calendario del paso 1
    var calendarYear by rememberSaveable { mutableIntStateOf(todayCivil[0]) }
    var calendarMonth by rememberSaveable { mutableIntStateOf(todayCivil[1]) }

    fun shiftMonth(delta: Int) {
        var m = calendarMonth + delta
        var y = calendarYear
        if (m > 12) { m = 1; y++ } else if (m < 1) { m = 12; y-- }
        calendarMonth = m
        calendarYear = y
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
                .padding(horizontal = 20.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Encabezado con Progreso y Omitir
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    LogoMark(size = 32.dp)
                    Spacer(Modifier.size(8.dp))
                    Pill("Paso $currentStep de 2", AppThemeColors.pinkSoft, AppThemeColors.primaryDark)
                }
                TextButton(onClick = { state.finishOnboarding(null, 28, 5) }) {
                    Text("Omitir por ahora", color = AppThemeColors.muted, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                }
            }

            Spacer(Modifier.height(10.dp))

            if (currentStep == 1) {
                // Paso 1: Último período
                SoftCard(modifier = Modifier.fillMaxWidth(), contentPadding = 20.dp) {
                    Text("Configura tu ciclo", color = AppThemeColors.primaryDark, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(4.dp))
                    Text("¿Cuándo comenzó tu último período?", fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, color = AppThemeColors.ink)
                    Text("Selecciona el primer día de tu última regla.", color = AppThemeColors.muted, fontSize = 13.sp)

                    Spacer(Modifier.height(16.dp))

                    // Calendario compacto
                    SoftCard(
                        modifier = Modifier.fillMaxWidth(),
                        containerColor = AppThemeColors.blush,
                        borderColor = AppThemeColors.line,
                        contentPadding = 12.dp
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            NavArrow(AppIcon.ChevronLeft, "Mes anterior", true) { shiftMonth(-1) }
                            Text(
                                Dates.monthYear(calendarYear, calendarMonth),
                                modifier = Modifier.weight(1f),
                                textAlign = TextAlign.Center,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = AppThemeColors.ink
                            )
                            val isCurrentMonth = calendarYear == todayCivil[0] && calendarMonth == todayCivil[1]
                            NavArrow(AppIcon.ChevronRight, "Mes siguiente", !isCurrentMonth) { shiftMonth(1) }
                        }

                        Row(Modifier.fillMaxWidth().padding(top = 6.dp)) {
                            Dates.WEEKDAY_LETTERS.forEach {
                                Text(
                                    it,
                                    modifier = Modifier.weight(1f),
                                    textAlign = TextAlign.Center,
                                    color = AppThemeColors.muted,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                        Spacer(Modifier.height(4.dp))

                        val first = Dates.fromCivil(calendarYear, calendarMonth, 1)
                        val offset = Dates.dayOfWeek(first)
                        val daysInMonth = Dates.daysInMonth(calendarYear, calendarMonth)
                        val rows = (offset + daysInMonth + 6) / 7

                        for (r in 0 until rows) {
                            Row(Modifier.fillMaxWidth()) {
                                for (c in 0 until 7) {
                                    val dayNum = r * 7 + c - offset + 1
                                    if (dayNum in 1..daysInMonth) {
                                        val date = first + dayNum - 1
                                        val isFuture = date > today
                                        val isSelected = date == selectedStartDay
                                        val isToday = date == today

                                        CompactDayCell(
                                            dayNumber = dayNum,
                                            isSelected = isSelected,
                                            isToday = isToday,
                                            isFuture = isFuture,
                                            onClick = {
                                                if (!isFuture) {
                                                    selectedStartDay = date
                                                }
                                            }
                                        )
                                    } else {
                                        Spacer(Modifier.weight(1f).aspectRatio(1f))
                                    }
                                }
                            }
                        }
                    }

                    Spacer(Modifier.height(12.dp))

                    val startDay = selectedStartDay
                    if (startDay != null) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(AppThemeColors.pinkSoft)
                                .padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                "Seleccionado: ${Dates.longDate(startDay)}",
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = AppThemeColors.ink,
                                modifier = Modifier.weight(1f)
                            )
                            TextButton(onClick = { selectedStartDay = null }) {
                                Text("Quitar", color = AppThemeColors.primaryDark, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    } else {
                        SoftButton(
                            text = "No lo recuerdo / Aún no ha llegado",
                            onClick = { selectedStartDay = null },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    Spacer(Modifier.height(18.dp))

                    PrimaryButton(
                        text = "Continuar ➔",
                        onClick = { currentStep = 2 },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            } else {
                // Paso 2: Duración habitual
                SoftCard(modifier = Modifier.fillMaxWidth(), contentPadding = 20.dp) {
                    Text("Configura tu ciclo", color = AppThemeColors.primaryDark, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(4.dp))
                    Text("¿Cómo suele ser tu ciclo?", fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, color = AppThemeColors.ink)
                    Text("Ajusta los valores promedio para personalizar tus predicciones.", color = AppThemeColors.muted, fontSize = 13.sp)

                    Spacer(Modifier.height(20.dp))

                    // Duración del ciclo (21 a 40 días)
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Duración del ciclo", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = AppThemeColors.ink)
                            Pill(plural(cycleLength, "día", "días"), AppThemeColors.primary, if (AppThemeColors.isDark) AppThemeColors.bg else AppThemeColors.ink)
                        }
                        Text("Días transcurridos entre el primer día de una regla y la siguiente.", fontSize = 12.sp, color = AppThemeColors.muted)
                        Spacer(Modifier.height(8.dp))
                        Slider(
                            value = cycleLength.toFloat(),
                            onValueChange = { cycleLength = it.toInt() },
                            valueRange = 21f..40f,
                            steps = 18,
                            colors = SliderDefaults.colors(
                                thumbColor = AppThemeColors.primary,
                                activeTrackColor = AppThemeColors.primary,
                                inactiveTrackColor = AppThemeColors.pinkSoft
                            )
                        )
                    }

                    Spacer(Modifier.height(18.dp))

                    // Duración del período (2 a 10 días)
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Duración del sangrado", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = AppThemeColors.ink)
                            Pill(plural(periodLength, "día", "días"), AppThemeColors.secondaryBg, AppThemeColors.secondaryDeep)
                        }
                        Text("Días que suele durar tu sangrado menstrual.", fontSize = 12.sp, color = AppThemeColors.muted)
                        Spacer(Modifier.height(8.dp))
                        Slider(
                            value = periodLength.toFloat(),
                            onValueChange = { periodLength = it.toInt() },
                            valueRange = 2f..10f,
                            steps = 7,
                            colors = SliderDefaults.colors(
                                thumbColor = AppThemeColors.secondary,
                                activeTrackColor = AppThemeColors.secondary,
                                inactiveTrackColor = AppThemeColors.secondaryBg
                            )
                        )
                    }

                    Spacer(Modifier.height(20.dp))

                    // Resumen informativo
                    SoftCard(
                        modifier = Modifier.fillMaxWidth(),
                        containerColor = AppThemeColors.pinkSoft,
                        borderColor = AppThemeColors.line,
                        contentPadding = 14.dp
                    ) {
                        val start = selectedStartDay
                        if (start != null) {
                            val end = minOf(today, start + periodLength - 1)
                            Text(
                                "Registraremos tu último período del ${Dates.rangeLabel(start, end)} " +
                                    "y calcularemos tus fases a partir de esta fecha.",
                                fontSize = 13.sp,
                                color = AppThemeColors.ink,
                                fontWeight = FontWeight.Medium
                            )
                        } else {
                            Text(
                                "Usaremos $cycleLength días de ciclo y $periodLength de sangrado como referencia " +
                                    "hasta que registres tu primer período.",
                                fontSize = 13.sp,
                                color = AppThemeColors.ink,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }

                    Spacer(Modifier.height(20.dp))

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        SoftButton(
                            text = "Atrás",
                            onClick = { currentStep = 1 },
                            modifier = Modifier.weight(1f)
                        )
                        PrimaryButton(
                            text = "Comenzar mi seguimiento 💕",
                            onClick = {
                                state.finishOnboarding(selectedStartDay, cycleLength, periodLength)
                            },
                            modifier = Modifier.weight(2f)
                        )
                    }
                }
            }

            Spacer(Modifier.height(18.dp))
            Text(
                "🔒 Tus preferencias se cifran localmente y solo tú tienes acceso a ellas.",
                color = AppThemeColors.muted,
                fontSize = 12.sp,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun NavArrow(icon: AppIcon, description: String, enabled: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .size(36.dp)
            .clip(CircleShape)
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick)
            .semantics { contentDescription = description },
        contentAlignment = Alignment.Center
    ) {
        AppIconView(icon, if (enabled) AppThemeColors.primaryDark else AppThemeColors.line, 20.dp)
    }
}

@Composable
private fun RowScope.CompactDayCell(
    dayNumber: Int,
    isSelected: Boolean,
    isToday: Boolean,
    isFuture: Boolean,
    onClick: () -> Unit
) {
    val bg = when {
        isSelected -> AppThemeColors.primary
        else -> Color.Transparent
    }
    val fg = when {
        isSelected -> if (AppThemeColors.isDark) AppThemeColors.bg else AppThemeColors.ink
        isFuture -> AppThemeColors.muted
        else -> AppThemeColors.ink
    }

    Box(
        modifier = Modifier
            .weight(1f)
            .aspectRatio(1f)
            .padding(2.dp)
            .clip(CircleShape)
            .background(bg)
            .then(if (isToday) Modifier.border(1.5.dp, AppThemeColors.primaryDark, CircleShape) else Modifier)
            .clickable(enabled = !isFuture, role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(
            dayNumber.toString(),
            color = fg,
            fontSize = 12.sp,
            fontWeight = if (isSelected || isToday) FontWeight.Bold else FontWeight.Medium
        )
    }
}
