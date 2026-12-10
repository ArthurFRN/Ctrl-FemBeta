package com.example.ctrlfem.ui.auth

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
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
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
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ctrlfem.AppState
import com.example.ctrlfem.ui.components.LogoMark
import com.example.ctrlfem.ui.components.PrimaryButton
import com.example.ctrlfem.ui.components.SoftCard
import com.example.ctrlfem.ui.components.cfFieldColors
import com.example.ctrlfem.ui.theme.CfBlush
import com.example.ctrlfem.ui.theme.CfInk
import com.example.ctrlfem.ui.theme.CfMuted
import com.example.ctrlfem.ui.theme.CfPink
import com.example.ctrlfem.ui.theme.CfPinkStrong
import com.example.ctrlfem.ui.theme.CfRose
import com.example.ctrlfem.ui.theme.CfWhite

@Composable
fun AuthScreen(state: AppState) {
    var registerMode by rememberSaveable { mutableStateOf(false) }
    var name by rememberSaveable { mutableStateOf("") }
    var username by rememberSaveable { mutableStateOf("") }
    var secret by remember { mutableStateOf("") }
    var confirm by remember { mutableStateOf("") }
    var showSecret by remember { mutableStateOf(false) }
    var keep by rememberSaveable { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }

    fun submit() {
        error = if (registerMode) {
            if (secret != confirm) "Las contraseñas no coinciden."
            else state.register(name, username, secret, keep)
        } else {
            state.login(username, secret, keep)
        }
    }

    val visual = if (showSecret) VisualTransformation.None else PasswordVisualTransformation()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(CfBlush, CfWhite)))
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(12.dp))
            LogoMark(size = 72.dp)
            Spacer(Modifier.height(14.dp))
            Text(
                text = buildAnnotatedString {
                    append("Ctrl")
                    withStyle(SpanStyle(color = CfPinkStrong)) { append("+") }
                    append("Fem")
                },
                fontSize = 32.sp,
                fontWeight = FontWeight.ExtraBold,
                color = CfInk
            )
            Text("Tu ciclo en sintonía", color = CfMuted, fontSize = 14.sp)
            Spacer(Modifier.height(24.dp))

            SoftCard(modifier = Modifier.fillMaxWidth(), contentPadding = 20.dp) {
                // Selector Iniciar sesión / Crear cuenta
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(CfBlush)
                        .padding(4.dp)
                ) {
                    ModeTab("Iniciar sesión", !registerMode, Modifier.weight(1f)) {
                        registerMode = false; error = null
                    }
                    ModeTab("Crear cuenta", registerMode, Modifier.weight(1f)) {
                        registerMode = true; error = null
                    }
                }
                Spacer(Modifier.height(18.dp))
                Text(
                    text = if (registerMode) "Bienvenida 💗" else "Qué bueno verte de nuevo",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = if (registerMode) "Crea tu cuenta para empezar a seguir tu ciclo."
                    else "Ingresa para ver tu ciclo y tus registros.",
                    color = CfMuted,
                    fontSize = 13.sp
                )
                Spacer(Modifier.height(16.dp))

                if (registerMode) {
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it; error = null },
                        label = { Text("Tu nombre") },
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        colors = cfFieldColors(),
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(12.dp))
                }
                OutlinedTextField(
                    value = username,
                    onValueChange = { username = it; error = null },
                    label = { Text("Usuario") },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    colors = cfFieldColors(),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(12.dp))
                OutlinedTextField(
                    value = secret,
                    onValueChange = { secret = it; error = null },
                    label = { Text("Contraseña o PIN") },
                    singleLine = true,
                    visualTransformation = visual,
                    shape = RoundedCornerShape(16.dp),
                    colors = cfFieldColors(),
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Password,
                        imeAction = if (registerMode) ImeAction.Next else ImeAction.Done
                    ),
                    trailingIcon = {
                        TextButton(onClick = { showSecret = !showSecret }) {
                            Text(if (showSecret) "Ocultar" else "Ver", color = CfRose, fontSize = 13.sp)
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                )
                if (registerMode) {
                    Spacer(Modifier.height(12.dp))
                    OutlinedTextField(
                        value = confirm,
                        onValueChange = { confirm = it; error = null },
                        label = { Text("Repite tu contraseña o PIN") },
                        singleLine = true,
                        visualTransformation = visual,
                        shape = RoundedCornerShape(16.dp),
                        colors = cfFieldColors(),
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Password,
                            imeAction = ImeAction.Done
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(role = Role.Checkbox) { keep = !keep },
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(
                        checked = keep,
                        onCheckedChange = { keep = it },
                        colors = CheckboxDefaults.colors(
                            checkedColor = CfPinkStrong,
                            checkmarkColor = CfInk,
                            uncheckedColor = CfPink
                        )
                    )
                    Text("Mantener sesión iniciada", fontSize = 14.sp)
                }

                val err = error
                if (err != null) {
                    Spacer(Modifier.height(4.dp))
                    Text(err, color = CfRose, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                }

                Spacer(Modifier.height(14.dp))
                PrimaryButton(
                    text = if (registerMode) "Crear mi cuenta" else "Entrar",
                    onClick = { submit() },
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Spacer(Modifier.height(18.dp))
            Text(
                "🔒 Tus datos se guardan solo en este dispositivo.",
                color = CfMuted,
                fontSize = 12.sp,
                textAlign = TextAlign.Center
            )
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
            .background(if (selected) CfWhite else CfBlush)
            .clickable(role = Role.Tab, onClick = onClick)
            .padding(vertical = 11.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            fontSize = 14.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            color = if (selected) CfRose else CfMuted
        )
    }
}
