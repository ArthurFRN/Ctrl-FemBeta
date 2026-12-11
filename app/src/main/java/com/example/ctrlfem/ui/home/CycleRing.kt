package com.example.ctrlfem.ui.home

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ctrlfem.ui.theme.AppThemeColors
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

/**
 * Anillo del ciclo:
 *  - Anillo grueso: progreso del ciclo (día actual / duración).
 *  - Anillo fino interior: período y ventana fértil.
 */
@Composable
fun CycleRing(
    cycleDay: Int?,
    cycleLength: Int,
    periodLength: Int,
    fertileStart: Int,
    fertileEnd: Int,
    phaseText: String,
    modifier: Modifier = Modifier
) {
    val target = if (cycleDay == null) 0f else min(1f, cycleDay.toFloat() / cycleLength.toFloat())
    val progress by animateFloatAsState(targetValue = target, animationSpec = tween(900), label = "cycleProgress")

    val isDark = AppThemeColors.isDark
    val trackColor = if (isDark) AppThemeColors.blush else AppThemeColors.pinkSoft
    val progressColor = AppThemeColors.primary
    val markerDotColor = if (isDark) AppThemeColors.bg else AppThemeColors.surface
    val innerTrackColor = if (isDark) AppThemeColors.blush else AppThemeColors.pinkSoft
    val innerPeriodColor = AppThemeColors.primaryDark
    val innerFertileColor = AppThemeColors.secondary

    val onSurfaceColor = MaterialTheme.colorScheme.onSurface
    val onSurfaceVariantColor = MaterialTheme.colorScheme.onSurfaceVariant

    Box(modifier = modifier.size(250.dp), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val thick = 18.dp.toPx()
            val thin = 6.dp.toPx()
            val outerDiameter = size.minDimension - thick
            val outerTopLeft = Offset(thick / 2f, thick / 2f)

            // Pista y progreso
            drawArc(
                color = trackColor,
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = outerTopLeft,
                size = Size(outerDiameter, outerDiameter),
                style = Stroke(width = thick)
            )
            if (progress > 0f) {
                drawArc(
                    color = progressColor,
                    startAngle = -90f,
                    sweepAngle = 360f * progress,
                    useCenter = false,
                    topLeft = outerTopLeft,
                    size = Size(outerDiameter, outerDiameter),
                    style = Stroke(width = thick, cap = StrokeCap.Round)
                )
                // Marcador en el punto actual
                val angle = Math.toRadians((-90f + 360f * progress).toDouble())
                val r = outerDiameter / 2f
                val cx = size.width / 2f + r * cos(angle).toFloat()
                val cy = size.height / 2f + r * sin(angle).toFloat()
                drawCircle(markerDotColor, radius = thick * 0.32f, center = Offset(cx, cy))
            }

            // Anillo interior con las fases
            if (cycleDay != null && cycleLength > 0) {
                val inset = thick + 12.dp.toPx() + thin / 2f
                val innerDiameter = size.minDimension - inset * 2f
                val innerTopLeft = Offset(inset, inset)
                val per = 360f / cycleLength

                drawArc(
                    color = innerTrackColor,
                    startAngle = -90f,
                    sweepAngle = 360f,
                    useCenter = false,
                    topLeft = innerTopLeft,
                    size = Size(innerDiameter, innerDiameter),
                    style = Stroke(width = thin)
                )
                drawArc(
                    color = innerPeriodColor,
                    startAngle = -90f,
                    sweepAngle = per * periodLength,
                    useCenter = false,
                    topLeft = innerTopLeft,
                    size = Size(innerDiameter, innerDiameter),
                    style = Stroke(width = thin)
                )
                drawArc(
                    color = innerFertileColor,
                    startAngle = -90f + per * fertileStart,
                    sweepAngle = per * (fertileEnd - fertileStart + 1),
                    useCenter = false,
                    topLeft = innerTopLeft,
                    size = Size(innerDiameter, innerDiameter),
                    style = Stroke(width = thin)
                )
            }
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                "CICLO ACTUAL",
                color = onSurfaceVariantColor,
                fontSize = 11.sp,
                letterSpacing = 1.sp,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = if (cycleDay == null) "—" else "Día $cycleDay",
                color = onSurfaceColor,
                fontSize = 40.sp,
                fontWeight = FontWeight.ExtraBold
            )
            Text(
                text = phaseText,
                color = onSurfaceVariantColor,
                fontSize = 12.sp,
                textAlign = TextAlign.Center
            )
        }
    }
}
