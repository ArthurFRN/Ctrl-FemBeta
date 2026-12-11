package com.example.ctrlfem.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

/** Guarda los registros de una usuaria (períodos y síntomas) cifrados con AES-256-GCM. */
class CycleRepository(context: Context, userKey: String) {

    private val prefs = context.getSharedPreferences("cycle_data_$userKey", Context.MODE_PRIVATE)

    fun load(): Pair<Set<Int>, Map<Int, DayLog>> {
        val periods = HashSet<Int>()
        val logs = HashMap<Int, DayLog>()
        try {
            val rawPeriods = prefs.getString(KEY_PERIODS_ENCRYPTED, null)
            if (rawPeriods != null) {
                val decrypted = CryptoManager.decrypt(rawPeriods)
                val arr = JSONArray(decrypted)
                for (i in 0 until arr.length()) periods.add(arr.getInt(i))
            } else {
                // Compatibilidad previa sin cifrar
                val arr = JSONArray(prefs.getString(KEY_PERIODS, "[]") ?: "[]")
                for (i in 0 until arr.length()) periods.add(arr.getInt(i))
            }

            val rawLogs = prefs.getString(KEY_LOGS_ENCRYPTED, null)
            val logsJsonStr = if (rawLogs != null) CryptoManager.decrypt(rawLogs) else prefs.getString(KEY_LOGS, "{}") ?: "{}"
            val obj = JSONObject(logsJsonStr)
            val keys = obj.keys()
            while (keys.hasNext()) {
                val k = keys.next()
                val o = obj.getJSONObject(k)
                val legacySex = if (o.optBoolean("s", false)) 1 else 0
                val sexProt = o.optInt("sp", legacySex)
                logs[k.toInt()] = DayLog(
                    flow = o.optInt("f", 0),
                    pain = o.optInt("p", 0),
                    mood = o.optInt("m", -1),
                    energy = o.optInt("e", -1),
                    sexProtection = sexProt,
                    notes = o.optString("n", "")
                )
            }
        } catch (e: Exception) {
            // Datos corruptos: se ignoran los registros ilegibles.
        }
        return periods to logs
    }

    fun save(periodDays: Set<Int>, logs: Map<Int, DayLog>) {
        val arr = JSONArray()
        periodDays.sorted().forEach { arr.put(it) }
        val encryptedPeriods = CryptoManager.encrypt(arr.toString())

        val obj = JSONObject()
        for ((day, log) in logs) {
            obj.put(
                day.toString(),
                JSONObject()
                    .put("f", log.flow)
                    .put("p", log.pain)
                    .put("m", log.mood)
                    .put("e", log.energy)
                    .put("sp", log.sexProtection)
                    .put("s", log.sex)
                    .put("n", log.notes)
            )
        }
        val encryptedLogs = CryptoManager.encrypt(obj.toString())

        prefs.edit()
            .putString(KEY_PERIODS_ENCRYPTED, encryptedPeriods)
            .putString(KEY_LOGS_ENCRYPTED, encryptedLogs)
            .apply()
    }

    fun loadNotificationSettings(): NotificationSettings {
        val raw = prefs.getString(KEY_NOTIF_SETTINGS_ENCRYPTED, null)
        val json = if (raw != null) CryptoManager.decrypt(raw) else prefs.getString(KEY_NOTIF_SETTINGS, null) ?: return NotificationSettings()
        return try {
            val o = JSONObject(json)
            NotificationSettings(
                notifyPeriod = o.optBoolean("np", false),
                periodDaysBefore = o.optInt("pdb", 2),
                notifyFertile = o.optBoolean("nf", false),
                notifyDaily = o.optBoolean("nd", false),
                dailyHour = o.optInt("dh", 21),
                dailyMinute = o.optInt("dm", 0)
            )
        } catch (e: Exception) {
            NotificationSettings()
        }
    }

    fun saveNotificationSettings(settings: NotificationSettings) {
        val o = JSONObject()
            .put("np", settings.notifyPeriod)
            .put("pdb", settings.periodDaysBefore)
            .put("nf", settings.notifyFertile)
            .put("nd", settings.notifyDaily)
            .put("dh", settings.dailyHour)
            .put("dm", settings.dailyMinute)

        val encrypted = CryptoManager.encrypt(o.toString())
        prefs.edit().putString(KEY_NOTIF_SETTINGS_ENCRYPTED, encrypted).apply()
    }

    fun loadOnboardingCompleted(): Boolean {
        val raw = prefs.getString(KEY_ONBOARDING_ENCRYPTED, null)
        if (raw != null) {
            val decrypted = CryptoManager.decrypt(raw)
            return decrypted == "true"
        }
        return prefs.getBoolean(KEY_ONBOARDING, false)
    }

    fun saveOnboardingCompleted(completed: Boolean) {
        val encrypted = CryptoManager.encrypt(completed.toString())
        prefs.edit()
            .putString(KEY_ONBOARDING_ENCRYPTED, encrypted)
            .putBoolean(KEY_ONBOARDING, completed)
            .apply()
    }

    fun loadAppearance(): Pair<ThemeMode, AccentPalette> {
        val themeStr = prefs.getString(KEY_THEME_MODE, ThemeMode.SYSTEM.name) ?: ThemeMode.SYSTEM.name
        val paletteStr = prefs.getString(KEY_ACCENT_PALETTE, AccentPalette.PINK.name) ?: AccentPalette.PINK.name
        val themeMode = try { ThemeMode.valueOf(themeStr) } catch (e: Exception) { ThemeMode.SYSTEM }
        val palette = try { AccentPalette.valueOf(paletteStr) } catch (e: Exception) { AccentPalette.PINK }
        return themeMode to palette
    }

    fun saveAppearance(themeMode: ThemeMode, palette: AccentPalette) {
        prefs.edit()
            .putString(KEY_THEME_MODE, themeMode.name)
            .putString(KEY_ACCENT_PALETTE, palette.name)
            .apply()
    }

    fun clearAllLocalData() {
        prefs.edit().clear().apply()
    }

    /** Exporta un respaldo JSON completo cifrado con la contraseña elegida por la usuaria. */
    fun exportEncryptedBackup(password: String): String {
        val (periods, logs) = load()
        val notif = loadNotificationSettings()

        val periodsArr = JSONArray()
        periods.sorted().forEach { periodsArr.put(it) }

        val logsObj = JSONObject()
        for ((day, log) in logs) {
            logsObj.put(
                day.toString(),
                JSONObject()
                    .put("f", log.flow)
                    .put("p", log.pain)
                    .put("m", log.mood)
                    .put("e", log.energy)
                    .put("sp", log.sexProtection)
                    .put("s", log.sex)
                    .put("n", log.notes)
            )
        }

        val notifObj = JSONObject()
            .put("np", notif.notifyPeriod)
            .put("pdb", notif.periodDaysBefore)
            .put("nf", notif.notifyFertile)
            .put("nd", notif.notifyDaily)
            .put("dh", notif.dailyHour)
            .put("dm", notif.dailyMinute)

        val backupObj = JSONObject()
            .put("v", 1)
            .put("periods", periodsArr)
            .put("logs", logsObj)
            .put("notif", notifObj)

        return CryptoManager.encryptWithPassword(backupObj.toString(), password)
    }

    /** Importa y descifra un respaldo con la contraseña dada. Devuelve true si la restauración fue exitosa. */
    fun importEncryptedBackup(encryptedBackupText: String, password: String): Pair<Boolean, Pair<Set<Int>, Map<Int, DayLog>>?> {
        return try {
            val decryptedJson = CryptoManager.decryptWithPassword(encryptedBackupText.trim(), password)
            val backupObj = JSONObject(decryptedJson)

            val periods = HashSet<Int>()
            val periodsArr = backupObj.optJSONArray("periods") ?: JSONArray()
            for (i in 0 until periodsArr.length()) periods.add(periodsArr.getInt(i))

            val logs = HashMap<Int, DayLog>()
            val logsObj = backupObj.optJSONObject("logs") ?: JSONObject()
            val keys = logsObj.keys()
            while (keys.hasNext()) {
                val k = keys.next()
                val o = logsObj.getJSONObject(k)
                val legacySex = if (o.optBoolean("s", false)) 1 else 0
                val sexProt = o.optInt("sp", legacySex)
                logs[k.toInt()] = DayLog(
                    flow = o.optInt("f", 0),
                    pain = o.optInt("p", 0),
                    mood = o.optInt("m", -1),
                    energy = o.optInt("e", -1),
                    sexProtection = sexProt,
                    notes = o.optString("n", "")
                )
            }

            val notifObj = backupObj.optJSONObject("notif")
            val notif = if (notifObj != null) {
                NotificationSettings(
                    notifyPeriod = notifObj.optBoolean("np", false),
                    periodDaysBefore = notifObj.optInt("pdb", 2),
                    notifyFertile = notifObj.optBoolean("nf", false),
                    notifyDaily = notifObj.optBoolean("nd", false),
                    dailyHour = notifObj.optInt("dh", 21),
                    dailyMinute = notifObj.optInt("dm", 0)
                )
            } else NotificationSettings()

            save(periods, logs)
            saveNotificationSettings(notif)
            saveOnboardingCompleted(true)
            true to (periods to logs)
        } catch (e: Exception) {
            false to null
        }
    }

    private companion object {
        const val KEY_PERIODS = "period_days"
        const val KEY_LOGS = "day_logs"
        const val KEY_NOTIF_SETTINGS = "notif_settings"
        const val KEY_ONBOARDING = "onboarding_completed"
        const val KEY_THEME_MODE = "theme_mode"
        const val KEY_ACCENT_PALETTE = "accent_palette"
        const val KEY_PERIODS_ENCRYPTED = "encrypted_period_days"
        const val KEY_LOGS_ENCRYPTED = "encrypted_day_logs"
        const val KEY_NOTIF_SETTINGS_ENCRYPTED = "encrypted_notif_settings"
        const val KEY_ONBOARDING_ENCRYPTED = "encrypted_onboarding_completed"
    }
}
