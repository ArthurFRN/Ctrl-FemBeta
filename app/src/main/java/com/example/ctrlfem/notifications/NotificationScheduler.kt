package com.example.ctrlfem.notifications

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import com.example.ctrlfem.data.AuthStore
import com.example.ctrlfem.data.CycleEngine
import com.example.ctrlfem.data.CycleRepository
import com.example.ctrlfem.data.Dates
import com.example.ctrlfem.data.NotificationSettings
import java.util.Calendar

object NotificationScheduler {

    private const val ID_PERIOD = 2001
    private const val ID_FERTILE = 2002
    private const val ID_OVULATION = 2003
    private const val ID_DAILY = 2004

    fun schedule(context: Context, settings: NotificationSettings, engine: CycleEngine, today: Int) {
        cancelAll(context)

        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return

        // 1. Aviso previo al período
        if (settings.notifyPeriod) {
            val status = engine.status(today)
            val daysToPeriod = status?.daysToPeriod
            if (daysToPeriod != null && daysToPeriod > 0) {
                val notifyDaysAgo = settings.periodDaysBefore
                val daysUntilTrigger = daysToPeriod - notifyDaysAgo
                val triggerDate = if (daysUntilTrigger >= 0) today + daysUntilTrigger else today

                val cal = calendarForDayAtTime(triggerDate, 9, 0)
                if (cal.timeInMillis > System.currentTimeMillis()) {
                    val message = if (notifyDaysAgo == 1) {
                        "Tu próximo período se espera para mañana."
                    } else {
                        "Faltan $notifyDaysAgo días para tu próximo período."
                    }
                    scheduleAlarm(
                        context,
                        alarmManager,
                        ID_PERIOD,
                        cal.timeInMillis,
                        "Ctrl+Fem · Período cercano",
                        message
                    )
                }
            }
        }

        // 2. Ventana fértil / Ovulación
        if (settings.notifyFertile) {
            val status = engine.status(today)
            if (status != null) {
                // Fertile start
                val daysToFertile = status.daysToFertile
                if (daysToFertile != null && daysToFertile >= 0) {
                    val fertileDate = today + daysToFertile
                    val calF = calendarForDayAtTime(fertileDate, 9, 0)
                    if (calF.timeInMillis > System.currentTimeMillis()) {
                        scheduleAlarm(
                            context,
                            alarmManager,
                            ID_FERTILE,
                            calF.timeInMillis,
                            "Ctrl+Fem · Ventana fértil",
                            "Hoy comienza tu ventana fértil. Revisa tus datos en la app."
                        )
                    }
                }

                // Ovulation day
                if (status.cycleLength > 0) {
                    var ovDate: Int? = null
                    for (d in today..(today + 35)) {
                        if (engine.infoFor(d).isOvulation) {
                            ovDate = d
                            break
                        }
                    }
                    if (ovDate != null) {
                        val calO = calendarForDayAtTime(ovDate, 9, 0)
                        if (calO.timeInMillis > System.currentTimeMillis()) {
                            scheduleAlarm(
                                context,
                                alarmManager,
                                ID_OVULATION,
                                calO.timeInMillis,
                                "Ctrl+Fem · Día de Ovulación",
                                "Hoy es tu día estimado de ovulación."
                            )
                        }
                    }
                }
            }
        }

        // 3. Recordatorio diario
        if (settings.notifyDaily) {
            val calDaily = Calendar.getInstance().apply {
                set(Calendar.HOUR_OF_DAY, settings.dailyHour)
                set(Calendar.MINUTE, settings.dailyMinute)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
                if (timeInMillis <= System.currentTimeMillis()) {
                    add(Calendar.DAY_OF_YEAR, 1)
                }
            }
            scheduleAlarm(
                context,
                alarmManager,
                ID_DAILY,
                calDaily.timeInMillis,
                "Ctrl+Fem · Recordatorio diario",
                "Hora de registrar tus síntomas o tomar tu anticonceptivo / bienestar 💕"
            )
        }
    }

    fun rescheduleFromStorage(context: Context) {
        val auth = AuthStore(context)
        val user = auth.savedSession() ?: return
        val repo = CycleRepository(context, auth.userKey(user.username))
        val (periods, _) = repo.load()
        val today = Dates.today()
        val engine = CycleEngine(periods, today)
        val settings = repo.loadNotificationSettings()
        schedule(context, settings, engine, today)
    }

    private fun calendarForDayAtTime(dateInt: Int, hour: Int, minute: Int): Calendar {
        val civil = Dates.toCivil(dateInt)
        return Calendar.getInstance().apply {
            set(Calendar.YEAR, civil[0])
            set(Calendar.MONTH, civil[1] - 1)
            set(Calendar.DAY_OF_MONTH, civil[2])
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
    }

    private fun scheduleAlarm(
        context: Context,
        alarmManager: AlarmManager,
        id: Int,
        timeInMillis: Long,
        title: String,
        message: String
    ) {
        val intent = Intent(context, NotificationReceiver::class.java).apply {
            putExtra(NotificationReceiver.EXTRA_TITLE, title)
            putExtra(NotificationReceiver.EXTRA_MESSAGE, message)
            putExtra(NotificationReceiver.EXTRA_ID, id)
        }

        val pendingIntent = PendingIntent.getBroadcast(
            context,
            id,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, timeInMillis, pendingIntent)
            } else {
                alarmManager.set(AlarmManager.RTC_WAKEUP, timeInMillis, pendingIntent)
            }
        } catch (e: Exception) {
            // Manejo de restricciones del sistema
        }
    }

    fun cancelAll(context: Context) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val ids = listOf(ID_PERIOD, ID_FERTILE, ID_OVULATION, ID_DAILY)
        for (id in ids) {
            val intent = Intent(context, NotificationReceiver::class.java)
            val pendingIntent = PendingIntent.getBroadcast(
                context,
                id,
                intent,
                PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
            )
            if (pendingIntent != null) {
                alarmManager.cancel(pendingIntent)
                pendingIntent.cancel()
            }
        }
    }
}
