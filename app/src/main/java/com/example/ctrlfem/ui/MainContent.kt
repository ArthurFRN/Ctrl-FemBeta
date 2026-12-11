package com.example.ctrlfem.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ctrlfem.AppState
import com.example.ctrlfem.ui.auth.AuthScreen
import com.example.ctrlfem.ui.calendar.CalendarScreen
import com.example.ctrlfem.ui.components.AppIcon
import com.example.ctrlfem.ui.components.AppIconView
import com.example.ctrlfem.ui.dialogs.PeriodDialog
import com.example.ctrlfem.ui.dialogs.SymptomsDialog
import com.example.ctrlfem.ui.home.HomeScreen
import com.example.ctrlfem.ui.onboarding.OnboardingScreen
import com.example.ctrlfem.ui.profile.ProfileScreen
import com.example.ctrlfem.ui.stats.StatsScreen
import com.example.ctrlfem.ui.theme.AppThemeColors

@Composable
fun CtrlFemApp(state: AppState) {
    Surface(
        modifier = Modifier.fillMaxSize(),
        color = AppThemeColors.bg,
        contentColor = AppThemeColors.ink
    ) {
        val user = state.user
        if (user == null || !user.emailVerified) {
            AuthScreen(state)
        } else if (!state.hasCompletedOnboarding) {
            OnboardingScreen(state)
        } else {
            MainContent(state)
        }
    }
}

private data class TabItem(val label: String, val icon: AppIcon)

private val tabs = listOf(
    TabItem("Hoy", AppIcon.Home),
    TabItem("Calendario", AppIcon.Calendar),
    TabItem("Estadísticas", AppIcon.Chart),
    TabItem("Perfil", AppIcon.Person)
)

@Composable
private fun MainContent(state: AppState) {
    var tab by rememberSaveable { mutableStateOf(0) }
    var showPeriodDialog by rememberSaveable { mutableStateOf(false) }
    // Día para el que se abre el diálogo de síntomas (null = cerrado)
    var symptomsDay by rememberSaveable { mutableStateOf<Int?>(null) }

    BackHandler(enabled = tab != 0) { tab = 0 }

    Column(modifier = Modifier.fillMaxSize().background(AppThemeColors.bg)) {
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .statusBarsPadding()
        ) {
            when (tab) {
                0 -> HomeScreen(
                    state = state,
                    onRegisterPeriod = { showPeriodDialog = true },
                    onSymptoms = { symptomsDay = it }
                )
                1 -> CalendarScreen(state = state, onSymptoms = { symptomsDay = it })
                2 -> StatsScreen(state)
                else -> ProfileScreen(state)
            }
        }
        BottomBar(selected = tab, onSelect = { tab = it })
    }

    if (showPeriodDialog) {
        PeriodDialog(
            today = state.today,
            averageLength = state.engine.avgPeriodLength,
            todayIsPeriod = state.today in state.periodDays,
            onSave = { start, end ->
                state.markPeriod(start, end)
                showPeriodDialog = false
            },
            onRemoveToday = {
                state.togglePeriodDay(state.today)
                showPeriodDialog = false
            },
            onDismiss = { showPeriodDialog = false }
        )
    }

    val day = symptomsDay
    if (day != null) {
        SymptomsDialog(
            date = day,
            initial = state.logs[day],
            onSave = {
                state.saveLog(day, it)
                symptomsDay = null
            },
            onDismiss = { symptomsDay = null }
        )
    }
}

@Composable
private fun BottomBar(selected: Int, onSelect: (Int) -> Unit) {
    Column(modifier = Modifier.fillMaxWidth().background(AppThemeColors.surface).navigationBarsPadding()) {
        HorizontalDivider(color = AppThemeColors.line)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 8.dp)
        ) {
            tabs.forEachIndexed { index, item ->
                val active = index == selected
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(16.dp))
                        .clickable(role = Role.Tab) { onSelect(index) }
                        .padding(vertical = 4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(14.dp))
                            .background(if (active) AppThemeColors.pinkSoft else AppThemeColors.surface)
                            .padding(horizontal = 16.dp, vertical = 5.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        AppIconView(item.icon, if (active) AppThemeColors.primaryDark else AppThemeColors.muted, 24.dp)
                    }
                    Spacer(Modifier.height(2.dp))
                    Text(
                        item.label,
                        fontSize = 11.sp,
                        fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                        color = if (active) AppThemeColors.primaryDark else AppThemeColors.muted
                    )
                }
            }
        }
    }
}
