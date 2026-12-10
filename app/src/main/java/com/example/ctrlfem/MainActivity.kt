package com.example.ctrlfem

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.ctrlfem.notifications.NotificationHelper
import com.example.ctrlfem.ui.CtrlFemApp
import com.example.ctrlfem.ui.theme.CtrlFemTheme

class MainActivity : ComponentActivity() {

    private val appState: AppState by lazy { AppState(applicationContext) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        NotificationHelper.createNotificationChannel(applicationContext)

        // La app usa siempre un fondo claro: iconos oscuros en las barras del sistema.
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
        )
        setContent {
            CtrlFemTheme {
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
