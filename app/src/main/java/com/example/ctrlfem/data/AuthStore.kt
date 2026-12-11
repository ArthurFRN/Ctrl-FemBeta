package com.example.ctrlfem.data

import android.content.Context
import com.google.firebase.Timestamp
import com.google.firebase.auth.AuthCredential
import com.google.firebase.auth.EmailAuthProvider
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.auth.FirebaseAuthRecentLoginRequiredException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.UserProfileChangeRequest
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import java.util.Locale

/**
 * Gestor de Autenticación con Firebase Auth y Cloud Firestore.
 */
class AuthStore(private val context: Context) {

    val auth: FirebaseAuth = FirebaseAuth.getInstance()
    val firestore: FirebaseFirestore = FirebaseFirestore.getInstance()

    fun normalize(email: String): String = email.trim().lowercase(Locale.ROOT)

    /** Clave estable (hex/uid) para aislar los datos locales cifrados de cada usuaria. */
    fun userKey(uidOrEmail: String): String =
        normalize(uidOrEmail).toByteArray(Charsets.UTF_8).joinToString("") { "%02x".format(it) }

    fun currentUser(): FirebaseUser? = auth.currentUser

    fun isUserLoggedInAndVerified(): Boolean {
        val u = auth.currentUser ?: return false
        return u.isEmailVerified
    }

    fun savedSession(): UserAccount? {
        val u = auth.currentUser ?: return null
        return toAccount(u)
    }

    private fun toAccount(user: FirebaseUser, fallbackName: String? = null): UserAccount {
        val name = when {
            !user.displayName.isNullOrBlank() -> user.displayName!!
            !fallbackName.isNullOrBlank() -> fallbackName
            !user.email.isNullOrBlank() -> user.email!!.substringBefore("@")
            else -> "Usuaria"
        }
        return UserAccount(
            username = user.uid,
            name = name,
            email = user.email ?: "",
            emailVerified = user.isEmailVerified
        )
    }

    /** Valida correo @gmail.com real con reglas de longitud (6-30 caracteres antes del @) y exclusión de pruebas. */
    fun validateGmail(email: String): String? {
        val trimmed = email.trim().lowercase(Locale.ROOT)
        if (!trimmed.endsWith("@gmail.com")) {
            return "Debes ingresar una dirección válida de correo @gmail.com."
        }
        val localPart = trimmed.substringBefore("@gmail.com")
        if (localPart.length < 6 || localPart.length > 30) {
            return "El nombre de usuario del correo debe tener entre 6 y 30 caracteres."
        }
        if (localPart.matches(Regex("^[0-9]+$"))) {
            return "El correo no puede contener únicamente números."
        }
        val forbidden = listOf("prueba", "test", "123456", "demo", "ejemplo", "fake")
        if (forbidden.any { localPart.contains(it) }) {
            return "Ingresa un correo personal @gmail.com real y no de prueba."
        }
        return null
    }

    /** Registro con correo @gmail.com y envío de enlace de verificación obligatoria. */
    fun registerWithEmail(
        name: String,
        email: String,
        secret: String,
        onResult: (UserAccount?, String?) -> Unit
    ) {
        val validationError = validateGmail(email)
        if (validationError != null) {
            onResult(null, validationError)
            return
        }

        auth.createUserWithEmailAndPassword(email.trim(), secret)
            .addOnSuccessListener { result ->
                val user = result.user
                if (user != null) {
                    val profileUpdates = UserProfileChangeRequest.Builder()
                        .setDisplayName(name.trim())
                        .build()

                    user.updateProfile(profileUpdates).addOnCompleteListener {
                        user.sendEmailVerification()

                        val userMap = hashMapOf(
                            "uid" to user.uid,
                            "name" to name.trim(),
                            "email" to email.trim().lowercase(Locale.ROOT),
                            "emailVerified" to false,
                            "createdAt" to Timestamp.now(),
                            "updatedAt" to Timestamp.now()
                        )
                        firestore.collection("users").document(user.uid).set(userMap)

                        onResult(toAccount(user, name.trim()), null)
                    }
                } else {
                    onResult(null, "No se pudo crear el usuario.")
                }
            }
            .addOnFailureListener { e ->
                onResult(null, parseFirebaseError(e))
            }
    }

    /** Inicio de sesión con credencial de Google. */
    fun signInWithGoogleCredential(
        credential: AuthCredential,
        onResult: (UserAccount?, String?) -> Unit
    ) {
        auth.signInWithCredential(credential)
            .addOnSuccessListener { result ->
                val user = result.user
                if (user != null) {
                    val userMap = hashMapOf(
                        "uid" to user.uid,
                        "name" to (user.displayName ?: "Usuaria"),
                        "email" to (user.email ?: ""),
                        "emailVerified" to true,
                        "updatedAt" to Timestamp.now()
                    )
                    firestore.collection("users").document(user.uid)
                        .set(userMap, SetOptions.merge())

                    onResult(toAccount(user), null)
                } else {
                    onResult(null, "No se obtuvo la cuenta de Google.")
                }
            }
            .addOnFailureListener { e ->
                onResult(null, parseFirebaseError(e))
            }
    }

    /** Inicio de sesión con correo y contraseña. */
    fun loginWithEmail(
        email: String,
        secret: String,
        onResult: (UserAccount?, String?) -> Unit
    ) {
        if (email.isBlank() || secret.isEmpty()) {
            onResult(null, "Ingresa tu correo y contraseña.")
            return
        }
        auth.signInWithEmailAndPassword(email.trim(), secret)
            .addOnSuccessListener { result ->
                val user = result.user
                if (user != null) {
                    onResult(toAccount(user), null)
                } else {
                    onResult(null, "No se encontró el usuario.")
                }
            }
            .addOnFailureListener { e ->
                onResult(null, parseFirebaseError(e))
            }
    }

    /** Reautenticación con contraseña para acciones sensibles como eliminar cuenta. */
    fun reauthenticateWithPassword(password: String, onResult: (String?) -> Unit) {
        val user = auth.currentUser
        val email = user?.email
        if (user == null || email.isNullOrBlank()) {
            onResult("No hay ningún usuario autenticado.")
            return
        }
        val credential = EmailAuthProvider.getCredential(email, password)
        user.reauthenticate(credential)
            .addOnSuccessListener { onResult(null) }
            .addOnFailureListener { e -> onResult(parseFirebaseError(e)) }
    }

    /** Reautenticación con credencial de Google para acciones sensibles. */
    fun reauthenticateWithGoogle(credential: AuthCredential, onResult: (String?) -> Unit) {
        val user = auth.currentUser
        if (user == null) {
            onResult("No hay ningún usuario autenticado.")
            return
        }
        user.reauthenticate(credential)
            .addOnSuccessListener { onResult(null) }
            .addOnFailureListener { e -> onResult(parseFirebaseError(e)) }
    }

    /** Recarga el estado del usuario para comprobar si ya verificó el correo. */
    fun reloadAndCheckVerification(onResult: (Boolean, UserAccount?) -> Unit) {
        val user = auth.currentUser
        if (user == null) {
            onResult(false, null)
            return
        }
        user.reload().addOnCompleteListener {
            val updatedUser = auth.currentUser
            if (updatedUser != null && updatedUser.isEmailVerified) {
                firestore.collection("users").document(updatedUser.uid)
                    .update("emailVerified", true)
                onResult(true, toAccount(updatedUser))
            } else {
                onResult(false, updatedUser?.let { toAccount(it) })
            }
        }
    }

    /** Reenvía el correo de verificación. */
    fun resendVerificationEmail(onResult: (String?) -> Unit) {
        val user = auth.currentUser
        if (user == null) {
            onResult("No hay ninguna sesión activa.")
            return
        }
        user.sendEmailVerification()
            .addOnSuccessListener { onResult(null) }
            .addOnFailureListener { e -> onResult(parseFirebaseError(e)) }
    }

    /** Envía correo de recuperación de contraseña. */
    fun sendPasswordReset(email: String, onResult: (String?) -> Unit) {
        if (email.isBlank()) {
            onResult("Escribe tu correo electrónico.")
            return
        }
        auth.sendPasswordResetEmail(email.trim())
            .addOnSuccessListener { onResult(null) }
            .addOnFailureListener { e -> onResult(parseFirebaseError(e)) }
    }

    /** Cierra la sesión en Firebase Auth. */
    fun logout() {
        auth.signOut()
    }

    /** Elimina la cuenta en Cloud Firestore y en Firebase Auth. */
    fun deleteAccount(onResult: (String?) -> Unit) {
        val user = auth.currentUser
        if (user == null) {
            onResult("No hay ningún usuario activo para eliminar.")
            return
        }
        val uid = user.uid
        firestore.collection("users").document(uid).delete().addOnCompleteListener {
            user.delete()
                .addOnSuccessListener { onResult(null) }
                .addOnFailureListener { e -> onResult(parseFirebaseError(e)) }
        }
    }

    /** Actualiza el nombre en el perfil. */
    fun updateName(name: String, onResult: (UserAccount?, String?) -> Unit) {
        val user = auth.currentUser ?: return
        val profileUpdates = UserProfileChangeRequest.Builder()
            .setDisplayName(name.trim())
            .build()

        user.updateProfile(profileUpdates).addOnCompleteListener { task ->
            if (task.isSuccessful) {
                firestore.collection("users").document(user.uid)
                    .update("name", name.trim(), "updatedAt", Timestamp.now())
                onResult(toAccount(user, name.trim()), null)
            } else {
                onResult(null, parseFirebaseError(task.exception))
            }
        }
    }

    /** Traduce los códigos de error de Firebase a mensajes legibles en español. */
    fun parseFirebaseError(e: Exception?): String {
        if (e == null) return "Ocurrió un error inesperado."
        return when (e) {
            is FirebaseAuthWeakPasswordException -> "La contraseña debe tener al menos 6 caracteres."
            is FirebaseAuthInvalidCredentialsException -> "Correo o contraseña incorrectos."
            is FirebaseAuthUserCollisionException -> "Este correo ya tiene una cuenta registrada."
            is FirebaseAuthInvalidUserException -> "Correo o contraseña incorrectos."
            is FirebaseAuthRecentLoginRequiredException -> "Por seguridad, debes reautenticarte antes de continuar."
            else -> {
                val msg = e.localizedMessage ?: ""
                when {
                    msg.contains("ERROR_INVALID_EMAIL") -> "Ingresa un correo electrónico válido."
                    msg.contains("ERROR_WRONG_PASSWORD") || msg.contains("ERROR_INVALID_CREDENTIAL") -> "Correo o contraseña incorrectos."
                    msg.contains("ERROR_USER_NOT_FOUND") -> "Correo o contraseña incorrectos."
                    msg.contains("ERROR_EMAIL_ALREADY_IN_USE") -> "Este correo ya tiene una cuenta registrada."
                    msg.contains("ERROR_WEAK_PASSWORD") -> "La contraseña debe tener al menos 6 caracteres."
                    msg.contains("network error") || msg.contains("A network error") || msg.contains("ERROR_NETWORK_REQUEST_FAILED") ->
                        "Sin conexión a internet."
                    msg.contains("Too many unsuccessful login attempts") || msg.contains("TOO_MANY_ATTEMPTS_TRY_LATER") ->
                        "Demasiados intentos fallidos. Inténtalo de nuevo más tarde por seguridad."
                    else -> msg.ifBlank { "Ocurrió un error al procesar tu solicitud." }
                }
            }
        }
    }
}
