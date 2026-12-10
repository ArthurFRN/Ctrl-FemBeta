package com.example.ctrlfem

import android.content.Context
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.example.ctrlfem.data.AuthStore
import com.example.ctrlfem.data.CycleEngine
import com.example.ctrlfem.data.CycleRepository
import com.example.ctrlfem.data.DayLog
import com.example.ctrlfem.data.Dates
import com.example.ctrlfem.data.NotificationSettings
import com.example.ctrlfem.data.UserAccount
import com.example.ctrlfem.notifications.NotificationScheduler
import kotlin.math.min

/** Estado global de la app (sesión + datos del ciclo). Todo se persiste localmente. */
class AppState(private val context: Context) {

    private val auth = AuthStore(context)
    private var repo: CycleRepository? = null

    var user by mutableStateOf<UserAccount?>(null)
        private set
    var keepSession by mutableStateOf(false)
        private set
    var today by mutableIntStateOf(Dates.today())
        private set
    var periodDays by mutableStateOf<Set<Int>>(emptySet())
        private set
    var logs by mutableStateOf<Map<Int, DayLog>>(emptyMap())
        private set
    var notificationSettings by mutableStateOf(NotificationSettings())
        private set

    val engine: CycleEngine by derivedStateOf { CycleEngine(periodDays, today) }

    init {
        auth.savedSession()?.let { openSession(it, keep = true) }
    }

    private fun openSession(account: UserAccount, keep: Boolean) {
        val r = CycleRepository(context, auth.userKey(account.username))
        val (p, l) = r.load()
        val notif = r.loadNotificationSettings()
        repo = r
        periodDays = p
        logs = l
        notificationSettings = notif
        keepSession = keep
        auth.setSession(if (keep) account.username else null)
        user = account

        NotificationScheduler.schedule(context, notif, engine, today)
    }

    // ---------- Sesión ----------

    /** Devuelve un mensaje de error o null si todo salió bien. */
    fun login(username: String, secret: String, keep: Boolean): String? {
        if (username.isBlank() || secret.isEmpty()) return "Ingresa tu usuario y contraseña."
        val account = auth.login(username, secret)
            ?: return "Usuario o contraseña incorrectos."
        openSession(account, keep)
        return null
    }

    fun register(name: String, username: String, secret: String, keep: Boolean): String? {
        if (name.isBlank()) return "Escribe tu nombre."
        val u = username.trim()
        if (u.length < 3) return "El usuario debe tener al menos 3 caracteres."
        if (u.any { it.isWhitespace() }) return "El usuario no puede contener espacios."
        if (secret.length < 4) return "La contraseña o PIN debe tener al menos 4 caracteres."
        val account = auth.register(name, u, secret) ?: return "Ese usuario ya existe. Prueba con otro."
        openSession(account, keep)
        return null
    }

    fun logout() {
        NotificationScheduler.cancelAll(context)
        auth.setSession(null)
        repo = null
        periodDays = emptySet()
        logs = emptyMap()
        user = null
    }

    fun updateKeepSession(keep: Boolean) {
        val u = user ?: return
        keepSession = keep
        auth.setSession(if (keep) u.username else null)
    }

    fun updateName(name: String) {
        val u = user ?: return
        if (name.isBlank()) return
        auth.updateName(u.username, name)?.let { user = it }
    }

    fun refreshToday() {
        val t = Dates.today()
        if (t != today) {
            today = t
            NotificationScheduler.schedule(context, notificationSettings, engine, today)
        }
    }

    // ---------- Datos del ciclo ----------

    private fun persist() {
        repo?.save(periodDays, logs)
        NotificationScheduler.schedule(context, notificationSettings, engine, today)
    }

    /** Marca o desmarca un día de período. Devuelve false si la fecha es futura. */
    fun togglePeriodDay(date: Int): Boolean {
        if (date > today) return false
        periodDays = if (date in periodDays) periodDays - date else periodDays + date
        persist()
        return true
    }

    /** Marca los días desde [start] hasta [end] (sin pasar de hoy). */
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
        NotificationScheduler.schedule(context, settings, engine, today)
    }

    fun deleteAllData() {
        periodDays = emptySet()
        logs = emptyMap()
        persist()
    }
}
