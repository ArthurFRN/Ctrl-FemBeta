package com.example.ctrlfem.data

/** Configuración de notificaciones locales y recordatorios. */
data class NotificationSettings(
    val notifyPeriod: Boolean = false,
    val periodDaysBefore: Int = 2, // 1, 2 o 3 días
    val notifyFertile: Boolean = false,
    val notifyDaily: Boolean = false,
    val dailyHour: Int = 21,
    val dailyMinute: Int = 0
)

/** Registro diario de síntomas y actividad sexual. */
data class DayLog(
    val flow: Int = 0,          // 0 sin flujo, 1 ligero, 2 medio, 3 abundante
    val pain: Int = 0,          // 0 sin dolor, 1 leve, 2 moderado, 3 fuerte
    val mood: Int = -1,         // índice en Labels.MOODS
    val energy: Int = -1,       // índice en Labels.ENERGY
    val sexProtection: Int = 0, // 0 = No registrada, 1 = Con protección, 2 = Sin protección
    val notes: String = ""
) {
    val sex: Boolean get() = sexProtection > 0

    val isEmpty: Boolean
        get() = flow == 0 && pain == 0 && mood < 0 && energy < 0 && sexProtection == 0 && notes.isBlank()
}

object Labels {
    val FLOW = listOf("Sin flujo", "Ligero", "Medio", "Abundante")
    val PAIN = listOf("Sin dolor", "Leve", "Moderado", "Fuerte")
    val MOODS = listOf(
        "😊 Feliz", "😌 Tranquila", "🥺 Sensible", "😠 Irritable", "😢 Triste", "😰 Ansiosa"
    )
    val MOOD_NAMES = listOf("Feliz", "Tranquila", "Sensible", "Irritable", "Triste", "Ansiosa")
    val ENERGY = listOf("Baja", "Media", "Alta")
    val SEX_OPTIONS = listOf("No registrar", "Con protección", "Sin protección")
    val SEX_LABELS = listOf("Sin registro", "Con protección 🛡️", "Sin protección ⚠️")
}

data class UserAccount(
    val username: String,
    val name: String,
    val salt: String,
    val hash: String
)
