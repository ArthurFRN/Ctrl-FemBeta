package com.example.ctrlfem.ui.auth

import android.util.Patterns
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ctrlfem.AppState
import com.example.ctrlfem.ui.components.LogoMark
import com.example.ctrlfem.ui.components.Pill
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
fun AuthScreen(state: AppState) {
    val context = LocalContext.current
    val user = state.user

    var registerMode by rememberSaveable { mutableStateOf(false) }
    var name by rememberSaveable { mutableStateOf("") }
    var email by rememberSaveable { mutableStateOf("") }
    var secret by remember { mutableStateOf("") }
    var confirm by remember { mutableStateOf("") }
    var showSecret by remember { mutableStateOf(false) }
    var showConfirm by remember { mutableStateOf(false) }

    var submittedOnce by rememberSaveable { mutableStateOf(false) }
    var nameTouched by rememberSaveable { mutableStateOf(false) }
    var emailTouched by rememberSaveable { mutableStateOf(false) }
    var secretTouched by rememberSaveable { mutableStateOf(false) }
    var confirmTouched by rememberSaveable { mutableStateOf(false) }

    var isLoading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var showResetDialog by remember { mutableStateOf(false) }
    var resetEmailInput by remember { mutableStateOf("") }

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

    val googleLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val task = GoogleSignIn.getSignedInAccountFromIntent(result.data)
        try {
            val account = task.getResult(ApiException::class.java)
            val idToken = account?.idToken
            if (idToken != null) {
                isLoading = true
                val credential = GoogleAuthProvider.getCredential(idToken, null)
                state.signInWithGoogleCredential(credential) { err ->
                    isLoading = false
                    error = err
                }
            } else {
                error = "No se pudo obtener el token de inicio de sesión de Google."
            }
        } catch (e: ApiException) {
            error = "Error al conectar con Google (${e.statusCode}). Inténtalo de nuevo."
        } catch (e: Exception) {
            error = "No se pudo completar el inicio de sesión con Google."
        }
    }

    // Si el usuario existe pero no ha verificado su correo
    if (user != null && !user.emailVerified) {
        UnverifiedEmailCard(state = state)
        return
    }

    // Validaciones en tiempo real
    val nameError = if (registerMode && (nameTouched || submittedOnce)) {
        if (name.isBlank() || name.trim().length < 2) "Ingresa tu nombre" else null
    } else null

    val emailError = if (emailTouched || submittedOnce) {
        when {
            email.isBlank() -> "Ingresa tu correo electrónico"
            !Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches() -> "Ingresa un correo electrónico válido"
            else -> null
        }
    } else null

    val secretHasMinLength = secret.length >= 6
    val secretHasLetterAndNumber = secret.any { it.isLetter() } && secret.any { it.isDigit() }

    val secretError = if (secretTouched || submittedOnce) {
        if (registerMode) {
            when {
                !secretHasMinLength -> "La contraseña debe tener al menos 6 caracteres"
                !secretHasLetterAndNumber -> "Incluye al menos una letra y un número"
                else -> null
            }
        } else {
            if (secret.isEmpty()) "Ingresa tu contraseña" else null
        }
    } else null

    val confirmError = if (registerMode && (confirmTouched || submittedOnce)) {
        if (confirm != secret) "Las contraseñas no coinciden" else null
    } else null

    fun resetErrors() {
        error = null
        submittedOnce = false
        nameTouched = false
        emailTouched = false
        secretTouched = false
        confirmTouched = false
    }

    fun submit() {
        submittedOnce = true
        error = null

        val cleanEmail = email.trim()

        if (registerMode) {
            if (name.isBlank() || name.trim().length < 2) {
                error = "Ingresa tu nombre."
                return
            }
            if (!Patterns.EMAIL_ADDRESS.matcher(cleanEmail).matches()) {
                error = "Ingresa un correo electrónico válido."
                return
            }
            if (!secretHasMinLength) {
                error = "La contraseña debe tener al menos 6 caracteres."
                return
            }
            if (!secretHasLetterAndNumber) {
                error = "Incluye al menos una letra y un número en tu contraseña."
                return
            }
            if (secret != confirm) {
                error = "Las contraseñas no coinciden."
                return
            }

            isLoading = true
            state.registerWithEmail(name.trim(), cleanEmail, secret) { err ->
                isLoading = false
                error = err
            }
        } else {
            if (!Patterns.EMAIL_ADDRESS.matcher(cleanEmail).matches() || secret.isEmpty()) {
                error = "Ingresa tu correo y contraseña válidos."
                return
            }

            isLoading = true
            state.loginWithEmail(cleanEmail, secret) { err ->
                isLoading = false
                error = err
            }
        }
    }

    val visual = if (showSecret) VisualTransformation.None else PasswordVisualTransformation()
    val visualConfirm = if (showConfirm) VisualTransformation.None else PasswordVisualTransformation()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(AppThemeColors.blush, AppThemeColors.bg)))
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            LogoMark(size = 72.dp)
            Spacer(Modifier.height(12.dp))
            Text(
                text = buildAnnotatedString {
                    append("Ctrl")
                    withStyle(SpanStyle(color = AppThemeColors.primary)) { append("+") }
                    append("Fem")
                },
                fontSize = 32.sp,
                fontWeight = FontWeight.ExtraBold,
                color = AppThemeColors.ink
            )
            Text("Tu ciclo en sintonía", color = AppThemeColors.muted, fontSize = 14.sp)
            Spacer(Modifier.height(20.dp))

            SoftCard(modifier = Modifier.fillMaxWidth(), contentPadding = 20.dp) {
                // 1. Selector de pestañas: "Iniciar sesión" | "Crear cuenta"
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(AppThemeColors.blush)
                        .padding(4.dp)
                ) {
                    ModeTab("Iniciar sesión", !registerMode, Modifier.weight(1f)) {
                        registerMode = false
                        resetErrors()
                    }
                    ModeTab("Crear cuenta", registerMode, Modifier.weight(1f)) {
                        registerMode = true
                        resetErrors()
                    }
                }
                Spacer(Modifier.height(18.dp))

                // 2. Encabezado de la pestaña
                Text(
                    text = if (registerMode) "Bienvenida 🩷" else "Qué bueno verte de nuevo",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = AppThemeColors.ink
                )
                Text(
                    text = if (registerMode) "Crea tu cuenta para comenzar a registrar tu ciclo."
                    else "Ingresa tus datos para ver tu ciclo y registros.",
                    color = AppThemeColors.muted,
                    fontSize = 13.sp
                )
                Spacer(Modifier.height(16.dp))

                // 3. Campos de texto de credenciales
                if (registerMode) {
                    OutlinedTextField(
                        value = name,
                        onValueChange = {
                            name = it
                            nameTouched = true
                            error = null
                        },
                        label = { Text("Tu nombre") },
                        singleLine = true,
                        isError = nameError != null,
                        supportingText = nameError?.let { { Text(it, color = MaterialTheme.colorScheme.error) } },
                        shape = RoundedCornerShape(16.dp),
                        colors = cfFieldColors(),
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(12.dp))

                    OutlinedTextField(
                        value = email,
                        onValueChange = {
                            email = it
                            emailTouched = true
                            error = null
                        },
                        label = { Text("Correo electrónico") },
                        placeholder = { Text("ejemplo@correo.com") },
                        singleLine = true,
                        isError = emailError != null,
                        supportingText = emailError?.let { { Text(it, color = MaterialTheme.colorScheme.error) } },
                        shape = RoundedCornerShape(16.dp),
                        colors = cfFieldColors(),
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Email,
                            imeAction = ImeAction.Next
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(12.dp))

                    OutlinedTextField(
                        value = secret,
                        onValueChange = {
                            secret = it
                            secretTouched = true
                            error = null
                        },
                        label = { Text("Contraseña") },
                        singleLine = true,
                        isError = secretError != null,
                        supportingText = secretError?.let { { Text(it, color = MaterialTheme.colorScheme.error) } },
                        visualTransformation = visual,
                        shape = RoundedCornerShape(16.dp),
                        colors = cfFieldColors(),
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Password,
                            imeAction = ImeAction.Next
                        ),
                        trailingIcon = {
                            TextButton(onClick = { showSecret = !showSecret }) {
                                Text(if (showSecret) "Ocultar" else "Ver", color = AppThemeColors.primaryDark, fontSize = 13.sp)
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    )

                    // Indicador de fortaleza de contraseña
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val activeBg = Color(0xFF4CAF50).copy(alpha = 0.15f)
                        val activeFg = Color(0xFF2E7D32)
                        val inactiveBg = AppThemeColors.blush
                        val inactiveFg = AppThemeColors.muted

                        Pill(
                            text = if (secretHasMinLength) "✓ Mínimo 6 caracteres" else "• Mínimo 6 caracteres",
                            background = if (secretHasMinLength) activeBg else inactiveBg,
                            foreground = if (secretHasMinLength) activeFg else inactiveFg,
                            modifier = Modifier.weight(1f)
                        )
                        Pill(
                            text = if (secretHasLetterAndNumber) "✓ Letras y números" else "• Letras y números",
                            background = if (secretHasLetterAndNumber) activeBg else inactiveBg,
                            foreground = if (secretHasLetterAndNumber) activeFg else inactiveFg,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Spacer(Modifier.height(8.dp))

                    OutlinedTextField(
                        value = confirm,
                        onValueChange = {
                            confirm = it
                            confirmTouched = true
                            error = null
                        },
                        label = { Text("Confirmar contraseña") },
                        singleLine = true,
                        isError = confirmError != null,
                        supportingText = confirmError?.let { { Text(it, color = MaterialTheme.colorScheme.error) } },
                        visualTransformation = visualConfirm,
                        shape = RoundedCornerShape(16.dp),
                        colors = cfFieldColors(),
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Password,
                            imeAction = ImeAction.Done
                        ),
                        trailingIcon = {
                            TextButton(onClick = { showConfirm = !showConfirm }) {
                                Text(if (showConfirm) "Ocultar" else "Ver", color = AppThemeColors.primaryDark, fontSize = 13.sp)
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                } else {
                    OutlinedTextField(
                        value = email,
                        onValueChange = {
                            email = it
                            emailTouched = true
                            error = null
                        },
                        label = { Text("Correo electrónico") },
                        placeholder = { Text("ejemplo@correo.com") },
                        singleLine = true,
                        isError = emailError != null,
                        supportingText = emailError?.let { { Text(it, color = MaterialTheme.colorScheme.error) } },
                        shape = RoundedCornerShape(16.dp),
                        colors = cfFieldColors(),
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Email,
                            imeAction = ImeAction.Next
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(12.dp))

                    OutlinedTextField(
                        value = secret,
                        onValueChange = {
                            secret = it
                            secretTouched = true
                            error = null
                        },
                        label = { Text("Contraseña") },
                        singleLine = true,
                        isError = secretError != null,
                        supportingText = secretError?.let { { Text(it, color = MaterialTheme.colorScheme.error) } },
                        visualTransformation = visual,
                        shape = RoundedCornerShape(16.dp),
                        colors = cfFieldColors(),
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Password,
                            imeAction = ImeAction.Done
                        ),
                        trailingIcon = {
                            TextButton(onClick = { showSecret = !showSecret }) {
                                Text(if (showSecret) "Ocultar" else "Ver", color = AppThemeColors.primaryDark, fontSize = 13.sp)
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(Modifier.height(4.dp))
                    TextButton(
                        onClick = {
                            resetEmailInput = email
                            showResetDialog = true
                        },
                        modifier = Modifier.align(Alignment.End)
                    ) {
                        Text("¿Olvidaste tu contraseña?", color = AppThemeColors.primaryDark, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    }
                }

                // 4. Mensajes de error/feedback de Firebase o general
                val err = error
                if (err != null) {
                    Spacer(Modifier.height(4.dp))
                    Text(err, color = MaterialTheme.colorScheme.error, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                }

                Spacer(Modifier.height(14.dp))

                PrimaryButton(
                    text = when {
                        isLoading -> "Cargando..."
                        registerMode -> "Crear mi cuenta"
                        else -> "Entrar"
                    },
                    onClick = { submit() },
                    enabled = !isLoading,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(Modifier.height(16.dp))

                // 5. Separador horizontal: con el texto centrado "o continúa con"
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Spacer(
                        Modifier
                            .weight(1f)
                            .height(1.dp)
                            .background(AppThemeColors.blush)
                    )
                    Text(
                        "  o continúa con  ",
                        fontSize = 12.sp,
                        color = AppThemeColors.muted,
                        fontWeight = FontWeight.Medium
                    )
                    Spacer(
                        Modifier
                            .weight(1f)
                            .height(1.dp)
                            .background(AppThemeColors.blush)
                    )
                }

                Spacer(Modifier.height(16.dp))

                // 6. Botón de Google: El botón "Continuar con Google" al final de la tarjeta
                SoftButton(
                    text = "🌐 Continuar con Google",
                    onClick = {
                        error = null
                        val intent = googleSignInClient.signInIntent
                        googleLauncher.launch(intent)
                    },
                    enabled = !isLoading,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }

    if (showResetDialog) {
        var resetMsg by remember { mutableStateOf<String?>(null) }
        AlertDialog(
            onDismissRequest = { showResetDialog = false },
            containerColor = AppThemeColors.cardBg,
            title = { Text("Recuperar contraseña", fontWeight = FontWeight.Bold, color = AppThemeColors.ink) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        "Ingresa tu correo electrónico para enviarte un enlace de restablecimiento.",
                        fontSize = 13.sp,
                        color = AppThemeColors.muted
                    )
                    OutlinedTextField(
                        value = resetEmailInput,
                        onValueChange = { resetEmailInput = it; resetMsg = null },
                        label = { Text("Correo electrónico") },
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        colors = cfFieldColors(),
                        modifier = Modifier.fillMaxWidth()
                    )
                    val msg = resetMsg
                    if (msg != null) {
                        Text(msg, color = MaterialTheme.colorScheme.error, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        state.sendPasswordReset(resetEmailInput.trim()) { err ->
                            if (err == null) {
                                Toast.makeText(context, "Se envió el correo de recuperación. Revisa tu bandeja de entrada.", Toast.LENGTH_LONG).show()
                                showResetDialog = false
                            } else {
                                resetMsg = err
                            }
                        }
                    },
                    enabled = resetEmailInput.isNotBlank()
                ) { Text("Enviar enlace", color = AppThemeColors.primaryDark, fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { showResetDialog = false }) { Text("Cancelar", color = AppThemeColors.muted) }
            }
        )
    }
}

@Composable
private fun UnverifiedEmailCard(state: AppState) {
    val context = LocalContext.current
    var message by remember { mutableStateOf<String?>(null) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(AppThemeColors.blush, AppThemeColors.bg)))
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        SoftCard(modifier = Modifier.fillMaxWidth(), contentPadding = 24.dp) {
            Text("Verifica tu correo 📧", fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, color = AppThemeColors.ink)
            Spacer(Modifier.height(8.dp))
            Text(
                "Enviamos un enlace de verificación a ${state.user?.email ?: ""}.\n\n" +
                    "Por favor, abre tu correo, toca el enlace de confirmación y luego presiona el botón de abajo para continuar.",
                fontSize = 14.sp,
                color = AppThemeColors.ink
            )
            Spacer(Modifier.height(16.dp))

            val msg = message
            if (msg != null) {
                Text(msg, color = MaterialTheme.colorScheme.error, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(10.dp))
            }

            PrimaryButton(
                text = "Ya verifiqué mi correo",
                onClick = {
                    state.reloadAndCheckVerification { isVerified ->
                        if (isVerified) {
                            Toast.makeText(context, "¡Correo verificado con éxito! 💕", Toast.LENGTH_SHORT).show()
                        } else {
                            message = "Aún no se detecta la verificación. Asegúrate de pulsar el enlace en tu correo."
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(10.dp))
            SoftButton(
                text = "Reenviar enlace de verificación",
                onClick = {
                    state.resendVerificationEmail { err ->
                        if (err == null) {
                            message = "Se reenvió el correo de verificación. Revisa tu bandeja o carpeta de spam."
                        } else {
                            message = err
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(10.dp))
            TextButton(
                onClick = { state.logout() },
                modifier = Modifier.align(Alignment.CenterHorizontally)
            ) {
                Text("Usar otro correo / Cerrar sesión", color = AppThemeColors.primaryDark, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun ModeTab(
    label: String,
    selected: Boolean,
    modifier: Modifier,
    onClick: () -> Unit
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(if (selected) AppThemeColors.cardBg else AppThemeColors.blush)
            .clickable(role = Role.Tab, onClick = onClick)
            .padding(vertical = 11.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            fontSize = 14.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            color = if (selected) AppThemeColors.primaryDark else AppThemeColors.muted
        )
    }
}
