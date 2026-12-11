package com.example.ctrlfem

import android.content.Context
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.example.ctrlfem.data.AccentPalette
import com.example.ctrlfem.data.AuthStore
import com.example.ctrlfem.data.CycleEngine
import com.example.ctrlfem.data.CycleRepository
import com.example.ctrlfem.data.DayLog
import com.example.ctrlfem.data.Dates
import com.example.ctrlfem.data.NotificationSettings
import com.example.ctrlfem.data.ThemeMode
import com.example.ctrlfem.data.UserAccount
import com.example.ctrlfem.notifications.NotificationScheduler
import com.example.ctrlfem.widget.CtrlFemWidget
import com.google.firebase.auth.AuthCredential
import kotlin.math.min

/** Estado global de la app (sesión + datos del ciclo). Todo se persiste localmente por UID. */
class AppState(private val context: Context) {

    val auth = AuthStore(context)
    private var repo: CycleRepository? = null

    var user by mutableStateOf<UserAccount?>(null)
        private set
    var keepSession by mutableStateOf(true)
        private set
    var today by mutableIntStateOf(Dates.today())
        private set
    var periodDays by mutableStateOf<Set<Int>>(emptySet())
        private set
    var logs by mutableStateOf<Map<Int, DayLog>>(emptyMap())
        private set
    var notificationSettings by mutableStateOf(NotificationSettings())
        private set
    var hasCompletedOnboarding by mutableStateOf(false)
        private set
    var themeMode by mutableStateOf(ThemeMode.SYSTEM)
        private set
    var accentPalette by mutableStateOf(AccentPalette.PINK)
        private set

    val engine: CycleEngine by derivedStateOf { CycleEngine(periodDays, today) }

    init {
        val saved = auth.savedSession()
        if (saved != null) {
            openSession(saved)
            performSilentBackgroundSync()
        }
    }

    private fun openSession(account: UserAccount) {
        val r = CycleRepository(context, auth.userKey(account.username))
        val (p, l) = r.load()
        val notif = r.loadNotificationSettings()
        var onboardingDone = r.loadOnboardingCompleted()
        if (p.isNotEmpty()) {
            onboardingDone = true
            r.saveOnboardingCompleted(true)
        }
        val (tm, ap) = r.loadAppearance()
        repo = r
        periodDays = p
        logs = l
        notificationSettings = notif
        hasCompletedOnboarding = onboardingDone
        themeMode = tm
        accentPalette = ap
        user = account

        if (account.emailVerified) {
            NotificationScheduler.schedule(context, notif, engine, today)
        }
        CtrlFemWidget.updateAll(context)
    }

    /** Sincronización silenciosa en segundo plano para refrescar datos cuando hay red sin bloquear. */
    fun performSilentBackgroundSync() {
        val u = auth.currentUser() ?: return
        u.reload().addOnSuccessListener {
            val updated = auth.currentUser()
            if (updated != null && user != null) {
                user = UserAccount(
                    username = updated.uid,
                    name = if (!updated.displayName.isNullOrBlank()) updated.displayName!! else user!!.name,
                    email = updated.email ?: "",
                    emailVerified = updated.isEmailVerified
                )
            }
        }.addOnFailureListener {
            // Ignorar silenciosamente errores de red para operar 100% offline
        }
    }

    // ---------- Sesión Firebase ----------

    fun loginWithEmail(email: String, secret: String, onResult: (String?) -> Unit) {
        auth.loginWithEmail(email, secret) { account, err ->
            if (account != null) {
                openSession(account)
                onResult(null)
            } else {
                onResult(err ?: "Error al iniciar sesión.")
            }
        }
    }

    fun registerWithEmail(name: String, email: String, secret: String, onResult: (String?) -> Unit) {
        auth.registerWithEmail(name, email, secret) { account, err ->
            if (account != null) {
                openSession(account)
                onResult(null)
            } else {
                onResult(err ?: "Error al crear la cuenta.")
            }
        }
    }

    fun signInWithGoogleCredential(credential: AuthCredential, onResult: (String?) -> Unit) {
        auth.signInWithGoogleCredential(credential) { account, err ->
            if (account != null) {
                openSession(account)
                onResult(null)
            } else {
                onResult(err ?: "Error al iniciar sesión con Google.")
            }
        }
    }

    fun reloadAndCheckVerification(onResult: (Boolean) -> Unit) {
        auth.reloadAndCheckVerification { isVerified, updatedAccount ->
            if (updatedAccount != null) {
                user = updatedAccount
                if (isVerified && repo != null) {
                    NotificationScheduler.schedule(context, notificationSettings, engine, today)
                }
            }
            onResult(isVerified)
        }
    }

    fun resendVerificationEmail(onResult: (String?) -> Unit) {
        auth.resendVerificationEmail(onResult)
    }

    fun sendPasswordReset(email: String, onResult: (String?) -> Unit) {
        auth.sendPasswordReset(email, onResult)
    }

    /** Limpia en memoria todo el estado reactivo de Compose para aislamiento total entre cuentas. */
    fun resetSessionState() {
        NotificationScheduler.cancelAll(context)
        repo = null
        periodDays = emptySet()
        logs = emptyMap()
        notificationSettings = NotificationSettings()
        hasCompletedOnboarding = false
        themeMode = ThemeMode.SYSTEM
        accentPalette = AccentPalette.PINK
        user = null
        CtrlFemWidget.updateAll(context)
    }

    fun logout() {
        resetSessionState()
        auth.logout()
    }

    fun deleteAccountWithReauth(onResult: (String?) -> Unit) {
        val currentRepo = repo
        auth.deleteAccount { err ->
            if (err == null) {
                currentRepo?.clearAllLocalData()
                resetSessionState()
            }
            onResult(err)
        }
    }

    fun updateName(name: String) {
        auth.updateName(name) { updatedAccount, _ ->
            if (updatedAccount != null) {
                user = updatedAccount
            }
        }
    }

    fun updateAppearance(newThemeMode: ThemeMode, newPalette: AccentPalette) {
        themeMode = newThemeMode
        accentPalette = newPalette
        repo?.saveAppearance(newThemeMode, newPalette)
        CtrlFemWidget.updateAll(context)
    }

    fun refreshToday() {
        val t = Dates.today()
        if (t != today) {
            today = t
            if (user?.emailVerified == true) {
                NotificationScheduler.schedule(context, notificationSettings, engine, today)
            }
        }
    }

    // ---------- Onboarding ----------

    fun finishOnboarding(periodStartDay: Int?, cycleLength: Int, periodLength: Int) {
        val r = repo ?: return
        if (periodStartDay != null && periodStartDay <= today) {
            val endDay = minOf(today, periodStartDay + periodLength - 1)
            markPeriod(periodStartDay, endDay)
        }
        r.saveOnboardingCompleted(true)
        hasCompletedOnboarding = true
    }

    // ---------- Datos del ciclo ----------

    private fun persist() {
        repo?.save(periodDays, logs)
        if (user?.emailVerified == true) {
            NotificationScheduler.schedule(context, notificationSettings, engine, today)
        }
        CtrlFemWidget.updateAll(context)
    }

    /** Marca o desmarca un día de período. Devuelve false si la fecha es futura. Operación 100% offline. */
    fun togglePeriodDay(date: Int): Boolean {
        if (date > today) return false
        periodDays = if (date in periodDays) periodDays - date else periodDays + date
        persist()
        return true
    }

    /** Marca los días desde [start] hasta [end] (sin pasar de hoy). Operación 100% offline. */
    fun markPeriod(start: Int, end: Int) {
        val e = min(end, today)
        if (start > e) return
        periodDays = periodDays + (start..e)
        persist()
    }

    fun saveLog(date: Int, log: DayLog) {
        if (date > today) return
        logs = if (log.isEmpty) logs - date else logs + (date to log)
        persist()
    }

    // ---------- Actividad Sexual ----------

    fun sexProtectionOn(date: Int): Int = logs[date]?.sexProtection ?: 0

    fun hasSexOn(date: Int): Boolean = logs[date]?.sex == true

    fun updateSexProtection(date: Int, sexProtection: Int) {
        if (date > today) return
        val existing = logs[date] ?: DayLog()
        val newLog = existing.copy(sexProtection = sexProtection)
        saveLog(date, newLog)
    }

    // ---------- Notificaciones ----------

    fun updateNotificationSettings(settings: NotificationSettings) {
        notificationSettings = settings
        repo?.saveNotificationSettings(settings)
        if (user?.emailVerified == true) {
            NotificationScheduler.schedule(context, settings, engine, today)
        }
    }

    // ---------- Respaldo Cifrado ----------

    fun exportBackup(password: String): String? {
        val r = repo ?: return null
        return r.exportEncryptedBackup(password)
    }

    fun importBackup(encryptedText: String, password: String): Boolean {
        val r = repo ?: return false
        val (success, restoredData) = r.importEncryptedBackup(encryptedText, password)
        if (success && restoredData != null) {
            periodDays = restoredData.first
            logs = restoredData.second
            notificationSettings = r.loadNotificationSettings()
            hasCompletedOnboarding = true
            if (user?.emailVerified == true) {
                NotificationScheduler.schedule(context, notificationSettings, engine, today)
            }
            CtrlFemWidget.updateAll(context)
            return true
        }
        return false
    }

    /** Borra todos los registros del ciclo localmente (100% offline). */
    fun deleteAllData() {
        periodDays = emptySet()
        logs = emptyMap()
        persist()
    }
}
