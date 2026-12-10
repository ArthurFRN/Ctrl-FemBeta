package com.example.ctrlfem.content

import com.example.ctrlfem.data.Phase

data class Tip(val emoji: String, val title: String, val body: String)

object Tips {

    private val menstrual = listOf(
        Tip("💧", "Hidrátate y descansa", "Tomar suficiente agua y dormir bien ayuda a que tu cuerpo se sienta mejor durante estos días."),
        Tip("🔥", "Calor para los cólicos", "Una compresa tibia sobre el abdomen puede aliviar la molestia. Si el dolor es muy fuerte o te impide hacer tu rutina, consulta a un profesional de salud."),
        Tip("🧘", "Movimiento suave", "Caminar o estirar con calma puede ayudarte con la hinchazón y la tensión. Escucha a tu cuerpo y descansa cuando lo necesites."),
        Tip("🥬", "Alimentos con hierro", "Lentejas, espinacas o carnes magras ayudan a reponer hierro. Combínalos con vitamina C (cítricos) para absorberlo mejor."),
        Tip("💗", "Sé amable contigo", "Es normal sentir más cansancio o sensibilidad. Date permiso para bajar el ritmo.")
    )

    private val follicular = listOf(
        Tip("⚡", "Tu energía va en aumento", "En esta fase muchas personas se sienten con más ánimo y concentración. Buen momento para empezar proyectos nuevos."),
        Tip("🏃", "Aprovecha para entrenar", "Si te sientes con ganas, es un buen momento para ejercicio más intenso o para probar una actividad distinta."),
        Tip("🥗", "Come variado y con proteína", "Incluye proteínas, verduras y granos integrales para sostener tu energía durante el día."),
        Tip("📅", "Planifica", "Con el ánimo arriba, puede ser buen momento para organizar tareas importantes o reuniones sociales."),
        Tip("😴", "Mantén tu rutina de sueño", "Dormir a horarios regulares ayuda a que tu energía se mantenga estable durante todo el ciclo.")
    )

    private val ovulation = listOf(
        Tip("✨", "Ventana fértil", "Estos son tus días más fértiles. Si buscas un embarazo, son los mejores; si no, recuerda que Ctrl+Fem no es un método anticonceptivo."),
        Tip("💧", "Cambios normales", "Notar flujo más claro y elástico en estos días es normal y suele relacionarse con la ovulación."),
        Tip("😊", "Ánimo y energía altos", "Muchas personas se sienten más sociables y con más energía ahora. Aprovecha para actividades que disfrutes."),
        Tip("🥤", "Hidratación", "Beber agua con frecuencia te ayuda a mantener tu energía, sobre todo si haces ejercicio."),
        Tip("🩺", "Escucha a tu cuerpo", "Algunas personas sienten una leve molestia en un costado del abdomen al ovular. Si es intensa o persistente, consulta.")
    )

    private val luteal = listOf(
        Tip("🌙", "Posible síndrome premenstrual", "Hinchazón, sensibilidad o cambios de ánimo pueden aparecer en los días previos a tu período. Registrarlos te ayudará a reconocer tus patrones."),
        Tip("🥜", "Magnesio y buena comida", "Frutos secos, semillas, plátano o chocolate amargo pueden acompañarte en estos días. Reducir la sal puede ayudar con la hinchazón."),
        Tip("🚶", "Ejercicio moderado", "Caminar, yoga o natación suave pueden ayudarte a manejar la tensión y mejorar el ánimo."),
        Tip("😴", "Cuida tu sueño", "Intenta dormir a horas regulares y reducir la cafeína por la tarde para descansar mejor."),
        Tip("📝", "Registra cómo te sientes", "Anotar tus síntomas te permite ver cómo cambia tu ánimo y energía de un ciclo a otro.")
    )

    private val general = listOf(
        Tip("📅", "Empieza registrando tu último período", "Marca los días en los que te llegó la regla y Ctrl+Fem calculará tus predicciones."),
        Tip("📝", "Registra síntomas", "Anotar ánimo, energía y dolor te ayuda a conocer mejor tu cuerpo."),
        Tip("💗", "Cada ciclo es distinto", "Mientras más datos registres, más precisas serán las estimaciones de tu ciclo.")
    )

    fun forPhase(phase: Phase?): List<Tip> = when (phase) {
        Phase.MENSTRUAL -> menstrual
        Phase.FOLLICULAR -> follicular
        Phase.OVULATION -> ovulation
        Phase.LUTEAL -> luteal
        null -> general
    }

    /** Un consejo distinto cada día, estable durante todo el día. */
    fun daily(phase: Phase?, epochDay: Int): Tip {
        val list = forPhase(phase)
        return list[Math.floorMod(epochDay, list.size)]
    }

    /** Otros consejos de la fase, sin repetir el del día. */
    fun others(phase: Phase?, epochDay: Int, count: Int = 2): List<Tip> {
        val list = forPhase(phase)
        val start = Math.floorMod(epochDay, list.size)
        return (1..count.coerceAtMost(list.size - 1)).map { list[(start + it) % list.size] }
    }
}
