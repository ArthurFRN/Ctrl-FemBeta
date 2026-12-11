package com.example.ctrlfem.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

enum class AppIcon { Home, Calendar, Chart, Person, Drop, Plus, ChevronLeft, ChevronRight, Check, Heart, Shield, Alert, Eye, EyeOff, Info }

/** Iconos dibujados con Canvas (evita depender de material-icons-extended). */
@Composable
fun AppIconView(icon: AppIcon, tint: Color, size: Dp = 24.dp, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val stroke = Stroke(width = w * 0.09f, cap = StrokeCap.Round, join = StrokeJoin.Round)
        when (icon) {
            AppIcon.Home -> {
                val roof = Path().apply {
                    moveTo(w * 0.14f, h * 0.48f)
                    lineTo(w * 0.5f, h * 0.17f)
                    lineTo(w * 0.86f, h * 0.48f)
                }
                val body = Path().apply {
                    moveTo(w * 0.26f, h * 0.42f)
                    lineTo(w * 0.26f, h * 0.83f)
                    lineTo(w * 0.74f, h * 0.83f)
                    lineTo(w * 0.74f, h * 0.42f)
                }
                drawPath(roof, tint, style = stroke)
                drawPath(body, tint, style = stroke)
            }
            AppIcon.Calendar -> {
                drawRoundRect(
                    color = tint,
                    topLeft = Offset(w * 0.16f, h * 0.22f),
                    size = Size(w * 0.68f, h * 0.62f),
                    cornerRadius = CornerRadius(w * 0.1f, w * 0.1f),
                    style = stroke
                )
                drawLine(tint, Offset(w * 0.16f, h * 0.42f), Offset(w * 0.84f, h * 0.42f), stroke.width, StrokeCap.Round)
                drawLine(tint, Offset(w * 0.34f, h * 0.12f), Offset(w * 0.34f, h * 0.29f), stroke.width, StrokeCap.Round)
                drawLine(tint, Offset(w * 0.66f, h * 0.12f), Offset(w * 0.66f, h * 0.29f), stroke.width, StrokeCap.Round)
            }
            AppIcon.Chart -> {
                drawLine(tint, Offset(w * 0.25f, h * 0.84f), Offset(w * 0.25f, h * 0.56f), stroke.width * 1.5f, StrokeCap.Round)
                drawLine(tint, Offset(w * 0.5f, h * 0.84f), Offset(w * 0.5f, h * 0.22f), stroke.width * 1.5f, StrokeCap.Round)
                drawLine(tint, Offset(w * 0.75f, h * 0.84f), Offset(w * 0.75f, h * 0.42f), stroke.width * 1.5f, StrokeCap.Round)
            }
            AppIcon.Person -> {
                drawCircle(tint, radius = w * 0.17f, center = Offset(w * 0.5f, h * 0.32f), style = stroke)
                drawArc(
                    color = tint,
                    startAngle = 180f,
                    sweepAngle = 180f,
                    useCenter = false,
                    topLeft = Offset(w * 0.2f, h * 0.58f),
                    size = Size(w * 0.6f, h * 0.5f),
                    style = stroke
                )
            }
            AppIcon.Drop -> {
                val drop = Path().apply {
                    moveTo(w * 0.5f, h * 0.08f)
                    cubicTo(w * 0.62f, h * 0.3f, w * 0.82f, h * 0.46f, w * 0.82f, h * 0.65f)
                    cubicTo(w * 0.82f, h * 0.83f, w * 0.67f, h * 0.93f, w * 0.5f, h * 0.93f)
                    cubicTo(w * 0.33f, h * 0.93f, w * 0.18f, h * 0.83f, w * 0.18f, h * 0.65f)
                    cubicTo(w * 0.18f, h * 0.46f, w * 0.38f, h * 0.3f, w * 0.5f, h * 0.08f)
                    close()
                }
                drawPath(drop, tint)
            }
            AppIcon.Plus -> {
                drawLine(tint, Offset(w * 0.5f, h * 0.2f), Offset(w * 0.5f, h * 0.8f), stroke.width, StrokeCap.Round)
                drawLine(tint, Offset(w * 0.2f, h * 0.5f), Offset(w * 0.8f, h * 0.5f), stroke.width, StrokeCap.Round)
            }
            AppIcon.ChevronLeft -> {
                val p = Path().apply {
                    moveTo(w * 0.64f, h * 0.2f)
                    lineTo(w * 0.36f, h * 0.5f)
                    lineTo(w * 0.64f, h * 0.8f)
                }
                drawPath(p, tint, style = stroke)
            }
            AppIcon.ChevronRight -> {
                val p = Path().apply {
                    moveTo(w * 0.36f, h * 0.2f)
                    lineTo(w * 0.64f, h * 0.5f)
                    lineTo(w * 0.36f, h * 0.8f)
                }
                drawPath(p, tint, style = stroke)
            }
            AppIcon.Check -> {
                val p = Path().apply {
                    moveTo(w * 0.2f, h * 0.52f)
                    lineTo(w * 0.42f, h * 0.72f)
                    lineTo(w * 0.8f, h * 0.3f)
                }
                drawPath(p, tint, style = stroke)
            }
            AppIcon.Heart -> {
                val heart = Path().apply {
                    moveTo(w * 0.5f, h * 0.8f)
                    cubicTo(w * 0.12f, h * 0.54f, w * 0.04f, h * 0.28f, w * 0.28f, h * 0.16f)
                    cubicTo(w * 0.42f, h * 0.08f, w * 0.5f, h * 0.26f, w * 0.5f, h * 0.26f)
                    cubicTo(w * 0.5f, h * 0.26f, w * 0.58f, h * 0.08f, w * 0.72f, h * 0.16f)
                    cubicTo(w * 0.96f, h * 0.28f, w * 0.88f, h * 0.54f, w * 0.5f, h * 0.8f)
                    close()
                }
                drawPath(heart, tint)
            }
            AppIcon.Shield -> {
                val shield = Path().apply {
                    moveTo(w * 0.5f, h * 0.12f)
                    lineTo(w * 0.82f, h * 0.25f)
                    lineTo(w * 0.82f, h * 0.52f)
                    cubicTo(w * 0.82f, h * 0.74f, w * 0.5f, h * 0.9f, w * 0.5f, h * 0.9f)
                    cubicTo(w * 0.5f, h * 0.9f, w * 0.18f, h * 0.74f, w * 0.18f, h * 0.52f)
                    lineTo(w * 0.18f, h * 0.25f)
                    close()
                }
                drawPath(shield, tint, style = stroke)
            }
            AppIcon.Alert -> {
                val tri = Path().apply {
                    moveTo(w * 0.5f, h * 0.12f)
                    lineTo(w * 0.88f, h * 0.82f)
                    lineTo(w * 0.12f, h * 0.82f)
                    close()
                }
                drawPath(tri, tint, style = stroke)
                drawLine(tint, Offset(w * 0.5f, h * 0.38f), Offset(w * 0.5f, h * 0.58f), stroke.width, StrokeCap.Round)
                drawCircle(tint, radius = w * 0.04f, center = Offset(w * 0.5f, h * 0.7f))
            }
            AppIcon.Eye -> {
                drawArc(
                    color = tint,
                    startAngle = 210f,
                    sweepAngle = 120f,
                    useCenter = false,
                    topLeft = Offset(w * 0.12f, h * 0.28f),
                    size = Size(w * 0.76f, h * 0.54f),
                    style = stroke
                )
                drawArc(
                    color = tint,
                    startAngle = 30f,
                    sweepAngle = 120f,
                    useCenter = false,
                    topLeft = Offset(w * 0.12f, h * 0.18f),
                    size = Size(w * 0.76f, h * 0.54f),
                    style = stroke
                )
                drawCircle(tint, radius = w * 0.12f, center = Offset(w * 0.5f, h * 0.5f))
            }
            AppIcon.EyeOff -> {
                drawArc(
                    color = tint,
                    startAngle = 210f,
                    sweepAngle = 120f,
                    useCenter = false,
                    topLeft = Offset(w * 0.12f, h * 0.28f),
                    size = Size(w * 0.76f, h * 0.54f),
                    style = stroke
                )
                drawArc(
                    color = tint,
                    startAngle = 30f,
                    sweepAngle = 120f,
                    useCenter = false,
                    topLeft = Offset(w * 0.12f, h * 0.18f),
                    size = Size(w * 0.76f, h * 0.54f),
                    style = stroke
                )
                drawLine(tint, Offset(w * 0.2f, h * 0.2f), Offset(w * 0.8f, h * 0.8f), stroke.width * 1.2f, StrokeCap.Round)
            }
            AppIcon.Info -> {
                drawCircle(tint, radius = w * 0.38f, center = Offset(w * 0.5f, h * 0.5f), style = stroke)
                drawCircle(tint, radius = w * 0.04f, center = Offset(w * 0.5f, h * 0.32f))
                drawLine(tint, Offset(w * 0.5f, h * 0.44f), Offset(w * 0.5f, h * 0.68f), stroke.width, StrokeCap.Round)
            }
        }
    }
}
