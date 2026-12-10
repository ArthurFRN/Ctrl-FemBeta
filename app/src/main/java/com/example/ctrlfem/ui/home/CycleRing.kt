package com.example.ctrlfem.ui.home

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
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
import com.example.ctrlfem.ui.theme.CfCyanLight
import com.example.ctrlfem.ui.theme.CfInk
import com.example.ctrlfem.ui.theme.CfMuted
import com.example.ctrlfem.ui.theme.CfPink
import com.example.ctrlfem.ui.theme.CfPinkSoft
import com.example.ctrlfem.ui.theme.CfPinkStrong
import com.example.ctrlfem.ui.theme.CfWhite
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

/**
 * Anillo del ciclo:
 *  - Anillo grueso: progreso del ciclo (día actual / duración).
 *  - Anillo fino interior: período (rosa) y ventana fértil (cian).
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

    Box(modifier = modifier.size(250.dp), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val thick = 18.dp.toPx()
            val thin = 6.dp.toPx()
            val outerDiameter = size.minDimension - thick
            val outerTopLeft = Offset(thick / 2f, thick / 2f)

            // Pista y progreso
            drawArc(
                color = CfPinkSoft,
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = outerTopLeft,
                size = Size(outerDiameter, outerDiameter),
                style = Stroke(width = thick)
            )
            if (progress > 0f) {
                drawArc(
                    color = CfPinkStrong,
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
                drawCircle(CfWhite, radius = thick * 0.32f, center = Offset(cx, cy))
            }

            // Anillo interior con las fases
            if (cycleDay != null && cycleLength > 0) {
                val inset = thick + 12.dp.toPx() + thin / 2f
                val innerDiameter = size.minDimension - inset * 2f
                val innerTopLeft = Offset(inset, inset)
                val per = 360f / cycleLength

                drawArc(
                    color = CfPinkSoft,
                    startAngle = -90f,
                    sweepAngle = 360f,
                    useCenter = false,
                    topLeft = innerTopLeft,
                    size = Size(innerDiameter, innerDiameter),
                    style = Stroke(width = thin)
                )
                drawArc(
                    color = CfPink,
                    startAngle = -90f,
                    sweepAngle = per * periodLength,
                    useCenter = false,
                    topLeft = innerTopLeft,
                    size = Size(innerDiameter, innerDiameter),
                    style = Stroke(width = thin)
                )
                drawArc(
                    color = CfCyanLight,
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
            androidx.compose.material3.Text(
                "CICLO ACTUAL",
                color = CfMuted,
                fontSize = 11.sp,
                letterSpacing = 1.sp,
                fontWeight = FontWeight.SemiBold
            )
            androidx.compose.material3.Text(
                text = if (cycleDay == null) "—" else "Día $cycleDay",
                color = CfInk,
                fontSize = 40.sp,
                fontWeight = FontWeight.ExtraBold
            )
            androidx.compose.material3.Text(
                text = phaseText,
                color = CfMuted,
                fontSize = 12.sp,
                textAlign = TextAlign.Center
            )
        }
    }
}
