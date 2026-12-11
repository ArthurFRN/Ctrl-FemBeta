package com.example.ctrlfem.ui.profile

import android.Manifest
import android.app.Activity
import android.app.TimePickerDialog
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.view.WindowManager
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.ctrlfem.AppState
import com.example.ctrlfem.data.AccentPalette
import com.example.ctrlfem.data.ThemeMode
import com.example.ctrlfem.notifications.NotificationHelper
import com.example.ctrlfem.ui.components.ChoiceRow
import com.example.ctrlfem.ui.components.PrimaryButton
import com.example.ctrlfem.ui.components.SoftButton
import com.example.ctrlfem.ui.components.SoftCard
import com.example.ctrlfem.ui.components.cfFieldColors
import com.example.ctrlfem.ui.theme.AppThemeColors
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.common.api.ApiException
import com.google.firebase.auth.GoogleAuthProvider

@Composable
fun ProfileScreen(state: AppState) {
    val context = LocalContext.current
    val user = state.user
    val currentUser = state.auth.currentUser()
    var editName by remember { mutableStateOf(false) }
    var confirmDeleteAccount by remember { mutableStateOf(false) }
    var confirmDeleteData by remember { mutableStateOf(false) }
    var confirmLogout by remember { mutableStateOf(false) }
    var showExportDialog by remember { mutableStateOf(false) }
    var showImportDialog by remember { mutableStateOf(false) }
    var flagSecureEnabled by remember { mutableStateOf(true) }
    val settings = state.notificationSettings

    val webClientId = remember(context) {
        val resId = context.resources.getIdentifier("default_web_client_id", "string", context.packageName)
        if (resId != 0) context.getString(resId) else ""
    }

    val gso = remember(webClientId) {
        GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
            .requestIdToken(webClientId.ifBlank { "dummy" })
            .requestEmail()
            .build()
    }

    val googleSignInClient = remember(gso) {
        GoogleSignIn.getClient(context, gso)
    }

    val googleReauthLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val task = GoogleSignIn.getSignedInAccountFromIntent(result.data)
        try {
            val account = task.getResult(ApiException::class.java)
            val idToken = account?.idToken
            if (idToken != null) {
                val credential = GoogleAuthProvider.getCredential(idToken, null)
                state.auth.reauthenticateWithGoogle(credential) { err ->
                    if (err == null) {
                        state.deleteAccountWithReauth { delErr ->
                            if (delErr != null) {
                                Toast.makeText(context, delErr, Toast.LENGTH_LONG).show()
                            } else {
                                Toast.makeText(context, "Cuenta eliminada con éxito.", Toast.LENGTH_SHORT).show()
                            }
                        }
                    } else {
                        Toast.makeText(context, err, Toast.LENGTH_LONG).show()
                    }
                }
            } else {
                Toast.makeText(context, "No se obtuvo la credencial de Google para reautenticar.", Toast.LENGTH_LONG).show()
            }
        } catch (e: Exception) {
            Toast.makeText(context, "Error al reautenticar con Google.", Toast.LENGTH_LONG).show()
        }
    }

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
            .background(Brush.verticalGradient(listOf(AppThemeColors.blush, AppThemeColors.bg)))
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text("Perfil", fontSize = 26.sp, fontWeight = FontWeight.ExtraBold, color = AppThemeColors.ink)

            // Usuario
            SoftCard(Modifier.fillMaxWidth(), contentPadding = 20.dp) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .clip(CircleShape)
                            .background(Brush.linearGradient(listOf(AppThemeColors.primary, AppThemeColors.secondary))),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            (user?.name?.trim()?.firstOrNull()?.uppercaseChar() ?: '?').toString(),
                            color = AppThemeColors.cardBg,
                            fontSize = 28.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                    Spacer(Modifier.size(16.dp))
                    Column(Modifier.weight(1f)) {
                        Text(user?.name ?: "", fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, color = AppThemeColors.ink)
                        Text(user?.email ?: "", color = AppThemeColors.muted, fontSize = 14.sp)
                        if (user?.emailVerified == true) {
                            Text("✓ Correo verificado", color = AppThemeColors.secondary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
                Spacer(Modifier.height(14.dp))
                SoftButton(
                    text = "Editar nombre",
                    onClick = { editName = true },
                    modifier = Modifier.fillMaxWidth()
                )
            }

            // Sección: Apariencia y Tema
            SoftCard(Modifier.fillMaxWidth()) {
                Text("Apariencia y tema", fontWeight = FontWeight.ExtraBold, fontSize = 17.sp, color = AppThemeColors.ink)
                Spacer(Modifier.height(4.dp))
                Text("Personaliza el modo de tema y tu paleta pastel favorita.", fontSize = 12.sp, color = AppThemeColors.muted)
                Spacer(Modifier.height(14.dp))

                Text("Modo de tema", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = AppThemeColors.ink)
                Spacer(Modifier.height(6.dp))
                ChoiceRow(
                    options = ThemeMode.entries.map { it.label },
                    selected = state.themeMode.ordinal,
                    onSelect = { idx ->
                        if (idx in ThemeMode.entries.indices) {
                            state.updateAppearance(ThemeMode.entries[idx], state.accentPalette)
                        }
                    },
                    columns = 3
                )

                Spacer(Modifier.height(16.dp))

                Text("Paleta pastel", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = AppThemeColors.ink)
                Spacer(Modifier.height(8.dp))

                val paletteColors = listOf(
                    Color(0xFFFF8DA1), // Rosa
                    Color(0xFFB39DDB), // Lavanda
                    Color(0xFF81C784), // Menta
                    Color(0xFFFFAB91)  // Durazno
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    AccentPalette.entries.forEachIndexed { idx, p ->
                        val isSel = state.accentPalette == p
                        val color = paletteColors[idx]
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { state.updateAppearance(state.themeMode, p) }
                                .padding(8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(color)
                                    .then(
                                        if (isSel) Modifier.border(2.5.dp, AppThemeColors.primaryDark, CircleShape) else Modifier
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                if (isSel) {
                                    Text("✓", color = AppThemeColors.cardBg, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                }
                            }
                            Spacer(Modifier.height(4.dp))
                            Text(
                                p.label,
                                fontSize = 12.sp,
                                fontWeight = if (isSel) FontWeight.Bold else FontWeight.Medium,
                                color = if (isSel) AppThemeColors.primaryDark else AppThemeColors.muted
                            )
                        }
                    }
                }
            }

            // Sección: Privacidad y Respaldos
            SoftCard(Modifier.fillMaxWidth()) {
                Text("Privacidad y Respaldos", fontWeight = FontWeight.ExtraBold, fontSize = 17.sp, color = AppThemeColors.ink)
                Spacer(Modifier.height(12.dp))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("Ocultar pantalla en recientes", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = AppThemeColors.ink)
                        Text("Bloquea capturas y oculta la vista previa de la app en aplicaciones recientes.", color = AppThemeColors.muted, fontSize = 12.sp)
                    }
                    Switch(
                        checked = flagSecureEnabled,
                        onCheckedChange = { checked ->
                            flagSecureEnabled = checked
                            (context as? Activity)?.window?.let { window ->
                                if (checked) {
                                    window.setFlags(WindowManager.LayoutParams.FLAG_SECURE, WindowManager.LayoutParams.FLAG_SECURE)
                                } else {
                                    window.clearFlags(WindowManager.LayoutParams.FLAG_SECURE)
                                }
                            }
                        },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = AppThemeColors.cardBg,
                            checkedTrackColor = AppThemeColors.primary,
                            uncheckedThumbColor = AppThemeColors.muted,
                            uncheckedTrackColor = AppThemeColors.blush
                        )
                    )
                }

                Spacer(Modifier.height(14.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    SoftButton(
                        text = "Exportar respaldo",
                        onClick = { showExportDialog = true },
                        modifier = Modifier.weight(1f)
                    )
                    SoftButton(
                        text = "Restaurar respaldo",
                        onClick = { showImportDialog = true },
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Sección: Notificaciones y Recordatorios
            SoftCard(Modifier.fillMaxWidth()) {
                Text("Notificaciones y Recordatorios", fontWeight = FontWeight.ExtraBold, fontSize = 17.sp, color = AppThemeColors.ink)
                Spacer(Modifier.height(12.dp))

                // 1. Aviso previo al período
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("Aviso previo al período", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = AppThemeColors.ink)
                        Text("Te avisa días antes de tu próxima menstruación.", color = AppThemeColors.muted, fontSize = 12.sp)
                    }
                    Switch(
                        checked = settings.notifyPeriod,
                        onCheckedChange = { checked ->
                            requestPermissionIfNeeded()
                            val newS = settings.copy(notifyPeriod = checked)
                            state.updateNotificationSettings(newS)
                        },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = AppThemeColors.cardBg,
                            checkedTrackColor = AppThemeColors.primary,
                            uncheckedThumbColor = AppThemeColors.muted,
                            uncheckedTrackColor = AppThemeColors.blush
                        )
                    )
                }

                if (settings.notifyPeriod) {
                    Spacer(Modifier.height(8.dp))
                    Text("Días de anticipación:", fontSize = 12.sp, color = AppThemeColors.muted, fontWeight = FontWeight.SemiBold)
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
                        Text("Ventana fértil y Ovulación", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = AppThemeColors.ink)
                        Text("Notifica el inicio de tu ventana fértil y el día de ovulación.", color = AppThemeColors.muted, fontSize = 12.sp)
                    }
                    Switch(
                        checked = settings.notifyFertile,
                        onCheckedChange = { checked ->
                            requestPermissionIfNeeded()
                            val newS = settings.copy(notifyFertile = checked)
                            state.updateNotificationSettings(newS)
                        },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = AppThemeColors.cardBg,
                            checkedTrackColor = AppThemeColors.secondary,
                            uncheckedThumbColor = AppThemeColors.muted,
                            uncheckedTrackColor = AppThemeColors.secondaryBg
                        )
                    )
                }

                Spacer(Modifier.height(14.dp))

                // 3. Recordatorio diario
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("Recordatorio diario", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = AppThemeColors.ink)
                        Text("Para anticonceptivos, vitaminas o registro de bienestar.", color = AppThemeColors.muted, fontSize = 12.sp)
                    }
                    Switch(
                        checked = settings.notifyDaily,
                        onCheckedChange = { checked ->
                            requestPermissionIfNeeded()
                            val newS = settings.copy(notifyDaily = checked)
                            state.updateNotificationSettings(newS)
                        },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = AppThemeColors.cardBg,
                            checkedTrackColor = AppThemeColors.primary,
                            uncheckedThumbColor = AppThemeColors.muted,
                            uncheckedTrackColor = AppThemeColors.blush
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
                        Text("Hora configurada: $formattedTime", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = AppThemeColors.ink)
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

            // Datos
            SoftCard(Modifier.fillMaxWidth()) {
                Text("Tus datos del ciclo", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = AppThemeColors.ink)
                Spacer(Modifier.height(4.dp))
                Text(
                    "Tus registros están aislados y cifrados localmente en este dispositivo: ${state.periodDays.size} días de período " +
                        "y ${state.logs.size} registros de síntomas.",
                    color = AppThemeColors.muted,
                    fontSize = 13.sp
                )
                Spacer(Modifier.height(10.dp))
                TextButton(onClick = { confirmDeleteData = true }) {
                    Text("Borrar todos mis registros", color = AppThemeColors.primaryDark, fontWeight = FontWeight.SemiBold)
                }
            }

            PrimaryButton(
                text = "Cerrar sesión",
                onClick = { confirmLogout = true },
                modifier = Modifier.fillMaxWidth()
            )

            // Zona de Peligro: Eliminar mi cuenta
            TextButton(
                onClick = { confirmDeleteAccount = true },
                modifier = Modifier.align(Alignment.CenterHorizontally)
            ) {
                Text("⚠️ Eliminar mi cuenta permanentemente", color = AppThemeColors.primaryDark, fontWeight = FontWeight.Bold, fontSize = 13.sp)
            }

            Text(
                "Ctrl+Fem es una herramienta informativa. Las predicciones son estimaciones, no sustituyen " +
                    "la consulta con un profesional de salud ni funcionan como método anticonceptivo.\n\nVersión 1.0",
                color = AppThemeColors.muted,
                fontSize = 11.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)
            )
        }
    }

    if (showExportDialog) {
        var password by remember { mutableStateOf("") }
        var generatedBackup by remember { mutableStateOf<String?>(null) }

        AlertDialog(
            onDismissRequest = { showExportDialog = false },
            containerColor = AppThemeColors.cardBg,
            title = { Text("Exportar respaldo cifrado 🔒", fontWeight = FontWeight.Bold, color = AppThemeColors.ink) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        "Elige una contraseña para cifrar tu respaldo. Solo podrás restaurarlo con esta misma clave.",
                        fontSize = 13.sp,
                        color = AppThemeColors.muted
                    )
                    OutlinedTextField(
                        value = password,
                        onValueChange = { password = it },
                        label = { Text("Contraseña del respaldo") },
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        colors = cfFieldColors(),
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (generatedBackup != null) {
                        Text(
                            "¡Respaldo cifrado generado! Cópialo y guárdalo en un lugar seguro:",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = AppThemeColors.primaryDark
                        )
                        OutlinedTextField(
                            value = generatedBackup ?: "",
                            onValueChange = {},
                            readOnly = true,
                            maxLines = 4,
                            shape = RoundedCornerShape(12.dp),
                            colors = cfFieldColors(),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            },
            confirmButton = {
                if (generatedBackup == null) {
                    TextButton(
                        onClick = {
                            val backup = state.exportBackup(password)
                            if (backup != null) {
                                generatedBackup = backup
                                val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                                val clip = ClipData.newPlainText("CtrlFem_Backup", backup)
                                clipboard?.setPrimaryClip(clip)
                                Toast.makeText(context, "Respaldo copiado al portapapeles", Toast.LENGTH_SHORT).show()
                            }
                        },
                        enabled = password.length >= 4
                    ) { Text("Generar y Copiar", color = AppThemeColors.primaryDark, fontWeight = FontWeight.Bold) }
                } else {
                    TextButton(onClick = { showExportDialog = false }) {
                        Text("Listo", color = AppThemeColors.primaryDark, fontWeight = FontWeight.Bold)
                    }
                }
            },
            dismissButton = {
                TextButton(onClick = { showExportDialog = false }) { Text("Cancelar", color = AppThemeColors.muted) }
            }
        )
    }

    if (showImportDialog) {
        var password by remember { mutableStateOf("") }
        var backupText by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { showImportDialog = false },
            containerColor = AppThemeColors.cardBg,
            title = { Text("Restaurar respaldo cifrado 📥", fontWeight = FontWeight.Bold, color = AppThemeColors.ink) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        "Pega el texto de tu respaldo cifrado e ingresa la contraseña con la que lo creaste.",
                        fontSize = 13.sp,
                        color = AppThemeColors.muted
                    )
                    OutlinedTextField(
                        value = backupText,
                        onValueChange = { backupText = it },
                        label = { Text("Texto del respaldo cifrado") },
                        minLines = 3,
                        maxLines = 5,
                        shape = RoundedCornerShape(16.dp),
                        colors = cfFieldColors(),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = password,
                        onValueChange = { password = it },
                        label = { Text("Contraseña del respaldo") },
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        colors = cfFieldColors(),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val success = state.importBackup(backupText, password)
                        if (success) {
                            Toast.makeText(context, "¡Respaldo restaurado con éxito! 💕", Toast.LENGTH_SHORT).show()
                            showImportDialog = false
                        } else {
                            Toast.makeText(context, "Contraseña incorrecta o formato de respaldo no válido.", Toast.LENGTH_LONG).show()
                        }
                    },
                    enabled = backupText.isNotBlank() && password.isNotBlank()
                ) { Text("Restaurar", color = AppThemeColors.primaryDark, fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { showImportDialog = false }) { Text("Cancelar", color = AppThemeColors.muted) }
            }
        )
    }

    if (editName) {
        var text by remember { mutableStateOf(user?.name ?: "") }
        AlertDialog(
            onDismissRequest = { editName = false },
            containerColor = AppThemeColors.cardBg,
            title = { Text("Editar nombre", fontWeight = FontWeight.Bold, color = AppThemeColors.ink) },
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
                ) { Text("Guardar", color = AppThemeColors.primaryDark, fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { editName = false }) { Text("Cancelar", color = AppThemeColors.muted) }
            }
        )
    }

    if (confirmDeleteData) {
        AlertDialog(
            onDismissRequest = { confirmDeleteData = false },
            containerColor = AppThemeColors.cardBg,
            title = { Text("¿Borrar tus registros?", fontWeight = FontWeight.Bold, color = AppThemeColors.ink) },
            text = { Text("Se eliminarán todos tus períodos y síntomas guardados localmente. Esta acción no se puede deshacer.", color = AppThemeColors.ink) },
            confirmButton = {
                TextButton(onClick = {
                    state.deleteAllData()
                    confirmDeleteData = false
                    Toast.makeText(context, "Registros borrados correctamente.", Toast.LENGTH_SHORT).show()
                }) { Text("Borrar", color = AppThemeColors.primaryDark, fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { confirmDeleteData = false }) { Text("Cancelar", color = AppThemeColors.muted) }
            }
        )
    }

    if (confirmDeleteAccount) {
        val isGoogleUser = currentUser?.providerData?.any { it.providerId == "google.com" } == true
        var passwordInput by remember { mutableStateOf("") }
        var errorMessage by remember { mutableStateOf<String?>(null) }

        AlertDialog(
            onDismissRequest = { confirmDeleteAccount = false },
            containerColor = AppThemeColors.cardBg,
            title = { Text("⚠️ Eliminar cuenta permanentemente", fontWeight = FontWeight.Bold, color = AppThemeColors.ink) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        "Esta acción eliminará tu cuenta en la nube (Firebase Auth y Firestore) y todos tus registros cifrados en este dispositivo de forma irreversible.",
                        fontSize = 13.sp,
                        color = AppThemeColors.ink
                    )

                    if (!isGoogleUser) {
                        Text(
                            "Por seguridad, ingresa tu contraseña actual para reautenticarte:",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = AppThemeColors.muted
                        )
                        OutlinedTextField(
                            value = passwordInput,
                            onValueChange = { passwordInput = it; errorMessage = null },
                            label = { Text("Contraseña actual") },
                            singleLine = true,
                            visualTransformation = PasswordVisualTransformation(),
                            shape = RoundedCornerShape(16.dp),
                            colors = cfFieldColors(),
                            modifier = Modifier.fillMaxWidth()
                        )
                    } else {
                        Text(
                            "Para confirmar, deberás seleccionar nuevamente tu cuenta de Google para reautenticarte.",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = AppThemeColors.muted
                        )
                    }

                    val err = errorMessage
                    if (err != null) {
                        Text(err, color = AppThemeColors.primaryDark, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        errorMessage = null
                        if (isGoogleUser) {
                            val intent = googleSignInClient.signInIntent
                            googleReauthLauncher.launch(intent)
                        } else {
                            if (passwordInput.isBlank()) {
                                errorMessage = "Ingresa tu contraseña."
                                return@TextButton
                            }
                            state.auth.reauthenticateWithPassword(passwordInput) { reauthErr ->
                                if (reauthErr == null) {
                                    confirmDeleteAccount = false
                                    state.deleteAccountWithReauth { delErr ->
                                        if (delErr != null) {
                                            Toast.makeText(context, delErr, Toast.LENGTH_LONG).show()
                                        } else {
                                            Toast.makeText(context, "Cuenta eliminada correctamente.", Toast.LENGTH_SHORT).show()
                                        }
                                    }
                                } else {
                                    errorMessage = reauthErr
                                }
                            }
                        }
                    }
                ) { Text(if (isGoogleUser) "Reautenticar con Google y Eliminar" else "Reautenticar y Eliminar", color = AppThemeColors.primaryDark, fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { confirmDeleteAccount = false }) { Text("Cancelar", color = AppThemeColors.muted) }
            }
        )
    }

    if (confirmLogout) {
        AlertDialog(
            onDismissRequest = { confirmLogout = false },
            containerColor = AppThemeColors.cardBg,
            title = { Text("¿Cerrar sesión?", fontWeight = FontWeight.Bold, color = AppThemeColors.ink) },
            text = { Text("Tus datos seguirán guardados y cifrados localmente en este dispositivo.", color = AppThemeColors.ink) },
            confirmButton = {
                TextButton(onClick = {
                    confirmLogout = false
                    state.logout()
                }) { Text("Cerrar sesión", color = AppThemeColors.primaryDark, fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { confirmLogout = false }) { Text("Cancelar", color = AppThemeColors.muted) }
            }
        )
    }
}
