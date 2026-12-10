package com.example.ctrlfem.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

/** Guarda los registros de una usuaria (períodos y síntomas) en SharedPreferences privadas. */
class CycleRepository(context: Context, userKey: String) {

    private val prefs = context.getSharedPreferences("ctrlfem_data_$userKey", Context.MODE_PRIVATE)

    fun load(): Pair<Set<Int>, Map<Int, DayLog>> {
        val periods = HashSet<Int>()
        val logs = HashMap<Int, DayLog>()
        try {
            val arr = JSONArray(prefs.getString(KEY_PERIODS, "[]") ?: "[]")
            for (i in 0 until arr.length()) periods.add(arr.getInt(i))

            val obj = JSONObject(prefs.getString(KEY_LOGS, "{}") ?: "{}")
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
        prefs.edit()
            .putString(KEY_PERIODS, arr.toString())
            .putString(KEY_LOGS, obj.toString())
            .apply()
    }

    fun loadNotificationSettings(): NotificationSettings {
        val json = prefs.getString(KEY_NOTIF_SETTINGS, null) ?: return NotificationSettings()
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
        prefs.edit().putString(KEY_NOTIF_SETTINGS, o.toString()).apply()
    }

    private companion object {
        const val KEY_PERIODS = "period_days"
        const val KEY_LOGS = "day_logs"
        const val KEY_NOTIF_SETTINGS = "notif_settings"
    }
}
