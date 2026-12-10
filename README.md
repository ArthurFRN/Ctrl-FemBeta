# Ctrl+Fem 🌸

App Android (Kotlin + Jetpack Compose) de seguimiento del ciclo menstrual. 100% en español, sin servidores:
todo se guarda en el dispositivo.

## Funciones
- **Login / Registro** local (contraseña o PIN con hash PBKDF2 + sal), "Mantener sesión iniciada" y cierre de sesión en Perfil.
- **Hoy**: anillo del ciclo (día, fase, días para el próximo período), tira semanal, registro del día, consejo diario,
  botones *Registrar período* y *Registrar síntomas* (flujo, dolor/cólicos, ánimo, energía, notas).
- **Calendario**: vista mensual; toca un día o activa "Marcar días de período". Pinta automáticamente
  período (rosa), próximos períodos estimados (rosa punteado), ventana fértil (cian) y ovulación (cian intenso).
- **Estadísticas**: ciclo y período promedio, gráfico de los últimos ciclos, historial mensual, registros y consejos por fase.
- **Perfil**: editar nombre, mantener sesión, borrar datos, cerrar sesión.

## Motor de predicción (`data/CycleEngine.kt`)
- Ciclo por defecto 28 días y período 5 días; se recalcula con el promedio de los últimos 6 ciclos reales
  (se ignoran ciclos < 15 o > 60 días).
- Ovulación = 14 días antes del siguiente período (día 14 en un ciclo de 28).
- Ventana fértil = 5 días antes de la ovulación hasta 1 día después.
- Si hay retraso, se muestra "X días de retraso" y el siguiente período se proyecta desde mañana.

## Estructura
```
data/       Dates (sin java.time), CycleEngine, AuthStore, CycleRepository, Models
ui/         MainContent (navegación), Format
ui/theme    Colores y tema
ui/home | calendar | stats | profile | auth | dialogs | components
content/    Tips (consejos por fase)
```
No se modificó ninguna versión (compileSdk/targetSdk/minSdk, AGP, Gradle, Kotlin, BOM) ni se añadieron dependencias.

> Ctrl+Fem es informativa: las predicciones son estimaciones y no funcionan como método anticonceptivo.
