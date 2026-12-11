package com.example.ctrlfem.ui.dialogs

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.ctrlfem.data.DayLog
import com.example.ctrlfem.data.Dates
import com.example.ctrlfem.data.Labels
import com.example.ctrlfem.ui.components.ChoiceRow
import com.example.ctrlfem.ui.components.PrimaryButton
import com.example.ctrlfem.ui.components.SoftButton
import com.example.ctrlfem.ui.components.cfFieldColors
import com.example.ctrlfem.ui.plural
import com.example.ctrlfem.ui.theme.AppThemeColors

@Composable
private fun DialogFrame(
    onDismiss: () -> Unit,
    content: @Composable () -> Unit
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 24.dp),
            shape = RoundedCornerShape(28.dp),
            color = AppThemeColors.cardBg,
            contentColor = AppThemeColors.ink
        ) {
            content()
        }
    }
}

@Composable
private fun Label(text: String) {
    Text(
        text,
        fontSize = 13.sp,
        fontWeight = FontWeight.Bold,
        color = AppThemeColors.muted,
        modifier = Modifier.padding(bottom = 8.dp, top = 14.dp)
    )
}

/** Registro de síntomas de un día: actividad sexual, flujo, dolor/cólicos, ánimo, energía y notas privadas. */
@Composable
fun SymptomsDialog(
    date: Int,
    initial: DayLog?,
    onSave: (DayLog) -> Unit,
    onDismiss: () -> Unit
) {
    val start = initial ?: DayLog()
    var sexProtection by remember { mutableIntStateOf(start.sexProtection) }
    var flow by remember { mutableIntStateOf(start.flow) }
    var pain by remember { mutableIntStateOf(start.pain) }
    var mood by remember { mutableIntStateOf(start.mood) }
    var energy by remember { mutableIntStateOf(start.energy) }
    var notes by remember { mutableStateOf(start.notes) }

    DialogFrame(onDismiss) {
        Column(
            modifier = Modifier
                .heightIn(max = 640.dp)
                .verticalScroll(rememberScrollState())
                .padding(22.dp)
        ) {
            Text("Registrar síntomas", fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, color = AppThemeColors.ink)
            Text(Dates.longDate(date), color = AppThemeColors.muted, fontSize = 14.sp)

            Label("Actividad sexual")
            ChoiceRow(
                options = listOf("No registrar", "Con protección 🛡️", "Sin protección ⚠️"),
                selected = sexProtection,
                onSelect = { sexProtection = if (it < 0) 0 else it },
                columns = 3
            )

            Label("Intensidad de flujo")
            ChoiceRow(Labels.FLOW, flow, { flow = if (it < 0) 0 else it }, columns = 2)

            Label("Dolor / cólicos")
            ChoiceRow(Labels.PAIN, pain, { pain = if (it < 0) 0 else it }, columns = 2)

            Label("Estado de ánimo")
            ChoiceRow(Labels.MOODS, mood, { mood = it }, columns = 3)

            Label("Energía")
            ChoiceRow(Labels.ENERGY, energy, { energy = it }, columns = 3)

            Label("Nota privada (${notes.length}/150)")
            OutlinedTextField(
                value = notes,
                onValueChange = { if (it.length <= 150) notes = it },
                placeholder = { Text("Nota privada breve...") },
                minLines = 2,
                maxLines = 4,
                shape = RoundedCornerShape(16.dp),
                colors = cfFieldColors(),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.size(20.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                SoftButton("Cancelar", onDismiss, Modifier.weight(1f))
                PrimaryButton(
                    text = "Guardar",
                    onClick = {
                        onSave(
                            DayLog(
                                flow = flow,
                                pain = pain,
                                mood = mood,
                                energy = energy,
                                sexProtection = sexProtection,
                                notes = notes.trim()
                            )
                        )
                    },
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

/** Registro rápido de período: primer día (hasta 14 días atrás) y duración. */
@Composable
fun PeriodDialog(
    today: Int,
    averageLength: Int,
    todayIsPeriod: Boolean,
    onSave: (start: Int, end: Int) -> Unit,
    onRemoveToday: () -> Unit,
    onDismiss: () -> Unit
) {
    var daysAgo by remember { mutableIntStateOf(0) }
    var duration by remember { mutableIntStateOf(averageLength.coerceIn(1, 10)) }

    val startDay = today - daysAgo
    val endDay = minOf(today, startDay + duration - 1)

    DialogFrame(onDismiss) {
        Column(
            modifier = Modifier
                .verticalScroll(rememberScrollState())
                .padding(22.dp)
        ) {
            Text("Registrar período", fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, color = AppThemeColors.ink)
            Text(
                "Elige cuándo empezó tu período y cuántos días suele durarte.",
                color = AppThemeColors.muted,
                fontSize = 14.sp
            )

            Label("Primer día")
            Stepper(
                text = when (daysAgo) {
                    0 -> "Hoy · ${Dates.shortDate(startDay)}"
                    1 -> "Ayer · ${Dates.shortDate(startDay)}"
                    else -> "Hace $daysAgo días · ${Dates.shortDate(startDay)}"
                },
                onMinus = { if (daysAgo < 14) daysAgo++ },
                onPlus = { if (daysAgo > 0) daysAgo-- },
                minusEnabled = daysAgo < 14,
                plusEnabled = daysAgo > 0
            )

            Label("Duración")
            Stepper(
                text = plural(duration, "día", "días"),
                onMinus = { if (duration > 1) duration-- },
                onPlus = { if (duration < 10) duration++ },
                minusEnabled = duration > 1,
                plusEnabled = duration < 10
            )

            Spacer(Modifier.size(12.dp))
            Text(
                "Se marcará: ${Dates.rangeLabel(startDay, endDay)}" +
                    if (startDay + duration - 1 > today) " (los días siguientes se estimarán)" else "",
                color = AppThemeColors.primaryDark,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold
            )

            Spacer(Modifier.size(20.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                SoftButton("Cancelar", onDismiss, Modifier.weight(1f))
                PrimaryButton(
                    text = "Guardar",
                    onClick = { onSave(startDay, endDay) },
                    modifier = Modifier.weight(1f)
                )
            }
            if (todayIsPeriod) {
                TextButton(
                    onClick = onRemoveToday,
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                ) {
                    Text("Quitar el registro de hoy", color = AppThemeColors.primaryDark, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

@Composable
private fun Stepper(
    text: String,
    onMinus: () -> Unit,
    onPlus: () -> Unit,
    minusEnabled: Boolean,
    plusEnabled: Boolean
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(AppThemeColors.blush)
            .padding(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        StepButton("−", minusEnabled, onMinus)
        Text(
            text,
            modifier = Modifier.weight(1f),
            textAlign = TextAlign.Center,
            fontWeight = FontWeight.Bold,
            fontSize = 15.sp,
            color = AppThemeColors.ink
        )
        StepButton("+", plusEnabled, onPlus)
    }
}

@Composable
private fun StepButton(symbol: String, enabled: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .size(44.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(if (enabled) AppThemeColors.pinkSoft else AppThemeColors.blush)
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(
            symbol,
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            color = if (enabled) AppThemeColors.ink else AppThemeColors.muted
        )
    }
}
