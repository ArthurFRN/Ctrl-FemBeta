package com.example.ctrlfem

import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.example.ctrlfem.notifications.NotificationHelper
import com.example.ctrlfem.ui.CtrlFemApp
import com.example.ctrlfem.ui.theme.CtrlFemTheme

class MainActivity : ComponentActivity() {

    private val appState: AppState by lazy { AppState(applicationContext) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        NotificationHelper.createNotificationChannel(applicationContext)

        // Protección de pantalla (bloquea capturas y oculta contenido en recientes)
        window.setFlags(
            WindowManager.LayoutParams.FLAG_SECURE,
            WindowManager.LayoutParams.FLAG_SECURE
        )

        setContent {
            CtrlFemTheme(
                themeMode = appState.themeMode,
                accentPalette = appState.accentPalette
            ) {
                CtrlFemApp(appState)
            }
        }
    }

    override fun onResume() {
        super.onResume()
        // Si la app estuvo abierta pasada la medianoche, se actualiza "hoy".
        appState.refreshToday()
    }
}
