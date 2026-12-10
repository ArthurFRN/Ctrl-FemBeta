package com.example.ctrlfem.ui.profile

import android.Manifest
import android.app.TimePickerDialog
import android.content.pm.PackageManager
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.ctrlfem.AppState
import com.example.ctrlfem.notifications.NotificationHelper
import com.example.ctrlfem.ui.components.ChoiceRow
import com.example.ctrlfem.ui.components.PrimaryButton
import com.example.ctrlfem.ui.components.SoftButton
import com.example.ctrlfem.ui.components.SoftCard
import com.example.ctrlfem.ui.components.cfFieldColors
import com.example.ctrlfem.ui.theme.CfBlush
import com.example.ctrlfem.ui.theme.CfCyan
import com.example.ctrlfem.ui.theme.CfCyanBg
import com.example.ctrlfem.ui.theme.CfInk
import com.example.ctrlfem.ui.theme.CfMuted
import com.example.ctrlfem.ui.theme.CfPinkStrong
import com.example.ctrlfem.ui.theme.CfRose
import com.example.ctrlfem.ui.theme.CfWhite

@Composable
fun ProfileScreen(state: AppState) {
    val context = LocalContext.current
    val user = state.user
    var editName by remember { mutableStateOf(false) }
    var confirmDelete by remember { mutableStateOf(false) }
    var confirmLogout by remember { mutableStateOf(false) }
    val settings = state.notificationSettings

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            Toast.makeText(context, "Permiso de notificaciones activado", Toast.LENGTH_SHORT).show()
        } else {
            Toast.makeText(context, "Permite notificaciones en Ajustes para recibir alertas", Toast.LENGTH_LONG).show()
        }
    }

    fun requestPermissionIfNeeded() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(CfBlush, CfWhite)))
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text("Perfil", fontSize = 26.sp, fontWeight = FontWeight.ExtraBold)

            // Usuario
            SoftCard(Modifier.fillMaxWidth(), contentPadding = 20.dp) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .clip(CircleShape)
                            .background(Brush.linearGradient(listOf(CfPinkStrong, CfCyan))),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            (user?.name?.trim()?.firstOrNull()?.uppercaseChar() ?: '?').toString(),
                            color = CfWhite,
                            fontSize = 28.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                    Spacer(Modifier.size(16.dp))
                    Column(Modifier.weight(1f)) {
                        Text(user?.name ?: "", fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
                        Text("@${user?.username ?: ""}", color = CfMuted, fontSize = 14.sp)
                    }
                }
                Spacer(Modifier.height(14.dp))
                SoftButton(
                    text = "Editar nombre",
                    onClick = { editName = true },
                    modifier = Modifier.fillMaxWidth()
                )
            }

            // Sección: Notificaciones y Recordatorios
            SoftCard(Modifier.fillMaxWidth()) {
                Text("Notificaciones y Recordatorios", fontWeight = FontWeight.ExtraBold, fontSize = 17.sp)
                Spacer(Modifier.height(12.dp))

                // 1. Aviso previo al período
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("Aviso previo al período", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        Text("Te avisa días antes de tu próxima menstruación.", color = CfMuted, fontSize = 12.sp)
                    }
                    Switch(
                        checked = settings.notifyPeriod,
                        onCheckedChange = { checked ->
                            requestPermissionIfNeeded()
                            val newS = settings.copy(notifyPeriod = checked)
                            state.updateNotificationSettings(newS)
                        },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = CfWhite,
                            checkedTrackColor = CfPinkStrong,
                            uncheckedThumbColor = CfMuted,
                            uncheckedTrackColor = CfBlush
                        )
                    )
                }

                if (settings.notifyPeriod) {
                    Spacer(Modifier.height(8.dp))
                    Text("Días de anticipación:", fontSize = 12.sp, color = CfMuted, fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.height(4.dp))
                    ChoiceRow(
                        options = listOf("1 día antes", "2 días antes", "3 días antes"),
                        selected = (settings.periodDaysBefore - 1).coerceIn(0, 2),
                        onSelect = { idx ->
                            val days = idx + 1
                            val newS = settings.copy(periodDaysBefore = days)
                            state.updateNotificationSettings(newS)
                        },
                        columns = 3
                    )
                }

                Spacer(Modifier.height(14.dp))

                // 2. Ventana fértil / Ovulación
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("Ventana fértil y Ovulación", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        Text("Notifica el inicio de tu ventana fértil y el día de ovulación.", color = CfMuted, fontSize = 12.sp)
                    }
                    Switch(
                        checked = settings.notifyFertile,
                        onCheckedChange = { checked ->
                            requestPermissionIfNeeded()
                            val newS = settings.copy(notifyFertile = checked)
                            state.updateNotificationSettings(newS)
                        },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = CfWhite,
                            checkedTrackColor = CfCyan,
                            uncheckedThumbColor = CfMuted,
                            uncheckedTrackColor = CfCyanBg
                        )
                    )
                }

                Spacer(Modifier.height(14.dp))

                // 3. Recordatorio diario
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("Recordatorio diario", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        Text("Para anticonceptivos, vitaminas o registro de bienestar.", color = CfMuted, fontSize = 12.sp)
                    }
                    Switch(
                        checked = settings.notifyDaily,
                        onCheckedChange = { checked ->
                            requestPermissionIfNeeded()
                            val newS = settings.copy(notifyDaily = checked)
                            state.updateNotificationSettings(newS)
                        },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = CfWhite,
                            checkedTrackColor = CfPinkStrong,
                            uncheckedThumbColor = CfMuted,
                            uncheckedTrackColor = CfBlush
                        )
                    )
                }

                if (settings.notifyDaily) {
                    Spacer(Modifier.height(8.dp))
                    val formattedTime = String.format("%02d:%02d", settings.dailyHour, settings.dailyMinute)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Hora configurada: $formattedTime", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                        SoftButton(
                            text = "Cambiar hora",
                            onClick = {
                                TimePickerDialog(
                                    context,
                                    { _, hourOfDay, minute ->
                                        val newS = settings.copy(dailyHour = hourOfDay, dailyMinute = minute)
                                        state.updateNotificationSettings(newS)
                                    },
                                    settings.dailyHour,
                                    settings.dailyMinute,
                                    true
                                ).show()
                            }
                        )
                    }
                }

                Spacer(Modifier.height(16.dp))

                SoftButton(
                    text = "Probar notificación",
                    onClick = {
                        requestPermissionIfNeeded()
                        NotificationHelper.showNotification(
                            context,
                            "Ctrl+Fem · Prueba de alerta",
                            "¡Las notificaciones de Ctrl+Fem están configuradas correctamente! 💕"
                        )
                    },
                    modifier = Modifier.fillMaxWidth()
                )
            }

            // Sesión
            SoftCard(Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("Mantener sesión iniciada", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        Text(
                            "Si lo desactivas, tendrás que iniciar sesión al volver a abrir la app.",
                            color = CfMuted,
                            fontSize = 12.sp
                        )
                    }
                    Spacer(Modifier.size(12.dp))
                    Switch(
                        checked = state.keepSession,
                        onCheckedChange = { state.updateKeepSession(it) },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = CfWhite,
                            checkedTrackColor = CfPinkStrong,
                            uncheckedThumbColor = CfMuted,
                            uncheckedTrackColor = CfBlush
                        )
                    )
                }
            }

            // Datos
            SoftCard(Modifier.fillMaxWidth()) {
                Text("Tus datos", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                Spacer(Modifier.height(4.dp))
                Text(
                    "Todo se guarda únicamente en este dispositivo: ${state.periodDays.size} días de período " +
                        "y ${state.logs.size} registros de síntomas.",
                    color = CfMuted,
                    fontSize = 13.sp
                )
                Spacer(Modifier.height(10.dp))
                TextButton(onClick = { confirmDelete = true }) {
                    Text("Borrar todos mis registros", color = CfRose, fontWeight = FontWeight.Bold)
                }
            }

            PrimaryButton(
                text = "Cerrar sesión",
                onClick = { confirmLogout = true },
                modifier = Modifier.fillMaxWidth()
            )

            Text(
                "Ctrl+Fem es una herramienta informativa. Las predicciones son estimaciones, no sustituyen " +
                    "la consulta con un profesional de salud ni funcionan como método anticonceptivo.\n\nVersión 1.0",
                color = CfMuted,
                fontSize = 11.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)
            )
        }
    }

    if (editName) {
        var text by remember { mutableStateOf(user?.name ?: "") }
        AlertDialog(
            onDismissRequest = { editName = false },
            containerColor = CfWhite,
            title = { Text("Editar nombre", fontWeight = FontWeight.Bold) },
            text = {
                OutlinedTextField(
                    value = text,
                    onValueChange = { if (it.length <= 40) text = it },
                    singleLine = true,
                    label = { Text("Tu nombre") },
                    shape = RoundedCornerShape(16.dp),
                    colors = cfFieldColors()
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        state.updateName(text)
                        editName = false
                    },
                    enabled = text.isNotBlank()
                ) { Text("Guardar", color = CfRose, fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { editName = false }) { Text("Cancelar", color = CfMuted) }
            }
        )
    }

    if (confirmDelete) {
        AlertDialog(
            onDismissRequest = { confirmDelete = false },
            containerColor = CfWhite,
            title = { Text("¿Borrar tus registros?", fontWeight = FontWeight.Bold) },
            text = { Text("Se eliminarán todos tus períodos y síntomas guardados. Esta acción no se puede deshacer.") },
            confirmButton = {
                TextButton(onClick = {
                    state.deleteAllData()
                    confirmDelete = false
                }) { Text("Borrar", color = CfRose, fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { confirmDelete = false }) { Text("Cancelar", color = CfMuted) }
            }
        )
    }

    if (confirmLogout) {
        AlertDialog(
            onDismissRequest = { confirmLogout = false },
            containerColor = CfWhite,
            title = { Text("¿Cerrar sesión?", fontWeight = FontWeight.Bold) },
            text = { Text("Tus datos seguirán guardados en este dispositivo.") },
            confirmButton = {
                TextButton(onClick = {
                    confirmLogout = false
                    state.logout()
                }) { Text("Cerrar sesión", color = CfRose, fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { confirmLogout = false }) { Text("Cancelar", color = CfMuted) }
            }
        )
    }
}
