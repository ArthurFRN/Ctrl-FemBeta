@file:Suppress("RestrictedApi")

package com.example.ctrlfem.widget

import android.content.Context
import androidx.annotation.Keep
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.action.actionStartActivity
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetManager
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import com.example.ctrlfem.MainActivity
import com.example.ctrlfem.data.AccentPalette
import com.example.ctrlfem.data.AuthStore
import com.example.ctrlfem.data.CycleEngine
import com.example.ctrlfem.data.CycleRepository
import com.example.ctrlfem.data.Dates
import com.example.ctrlfem.data.ThemeMode
import com.example.ctrlfem.ui.theme.createCtrlFemColors
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Keep
class CtrlFemWidget : GlanceAppWidget() {

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val auth = AuthStore(context)
        val user = auth.savedSession()

        val (themeMode, accentPalette) = if (user != null) {
            val repo = CycleRepository(context, auth.userKey(user.username))
            repo.loadAppearance()
        } else ThemeMode.SYSTEM to AccentPalette.PINK

        val customColors = createCtrlFemColors(themeMode, accentPalette, false)

        val (cycleDayText, phaseText, daysToPeriodText) = if (user != null && user.emailVerified) {
            val repo = CycleRepository(context, auth.userKey(user.username))
            val (periods, _) = repo.load()
            val today = Dates.today()
            val engine = CycleEngine(periods, today)
            val status = engine.status(today)

            val cd = status?.cycleDay?.let { "Día $it" } ?: "Día —"
            val phase = status?.phase?.label ?: "Sin datos"
            val countdown = when {
                status == null -> "Registra tu período"
                status.daysToPeriod > 1 -> "Faltan ${status.daysToPeriod} días para tu regla"
                status.daysToPeriod == 1 -> "Falta 1 día para tu regla"
                status.daysToPeriod == 0 -> "Tu regla se espera para hoy"
                else -> "Lleva ${-status.daysToPeriod} días de retraso"
            }
            Triple(cd, phase, countdown)
        } else {
            Triple("Ctrl+Fem", "Tu ciclo en sintonía", "Inicia sesión para ver tu ciclo")
        }

        provideContent {
            WidgetContent(
                cycleDayText = cycleDayText,
                phaseText = phaseText,
                daysToPeriodText = daysToPeriodText,
                bgColor = customColors.bg,
                primaryColor = customColors.primary,
                inkColor = customColors.ink,
                mutedColor = customColors.muted
            )
        }
    }

    @Composable
    private fun WidgetContent(
        cycleDayText: String,
        phaseText: String,
        daysToPeriodText: String,
        bgColor: Color,
        primaryColor: Color,
        inkColor: Color,
        mutedColor: Color
    ) {
        val bgPastel = ColorProvider(bgColor)
        val pinkDark = ColorProvider(primaryColor)
        val ink = ColorProvider(inkColor)
        val muted = ColorProvider(mutedColor)

        Box(
            modifier = GlanceModifier
                .fillMaxSize()
                .background(bgPastel)
                .cornerRadius(20.dp)
                .padding(14.dp)
                .clickable(actionStartActivity<MainActivity>()),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Ctrl+Fem",
                    style = TextStyle(
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = pinkDark
                    )
                )
                Spacer(GlanceModifier.height(4.dp))
                Text(
                    text = cycleDayText,
                    style = TextStyle(
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = ink
                    )
                )
                Spacer(GlanceModifier.height(2.dp))
                Text(
                    text = phaseText,
                    style = TextStyle(
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = pinkDark
                    )
                )
                Spacer(GlanceModifier.height(4.dp))
                Text(
                    text = daysToPeriodText,
                    style = TextStyle(
                        fontSize = 11.sp,
                        color = muted
                    )
                )
            }
        }
    }

    companion object {
        fun updateAll(context: Context) {
            CoroutineScope(Dispatchers.IO).launch {
                try {
                    val manager = GlanceAppWidgetManager(context)
                    val glanceIds = manager.getGlanceIds(CtrlFemWidget::class.java)
                    glanceIds.forEach { glanceId ->
                        CtrlFemWidget().update(context, glanceId)
                    }
                } catch (e: Exception) {
                    // Ignorar errores en actualización de widget
                }
            }
        }
    }
}

@Keep
class CtrlFemWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = CtrlFemWidget()
}
