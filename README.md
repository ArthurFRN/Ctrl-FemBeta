# 🌸 Ctrl+Fem — Tu ciclo en sintonía

**Ctrl+Fem** es una aplicación nativa para Android diseñada para el seguimiento del ciclo menstrual, predicción de fases fértiles y registro diario de síntomas y bienestar, construida con **Kotlin**, **Jetpack Compose** y **Material 3**.

---

## ✨ Características principales

* **Seguimiento visual del ciclo (`Hoy`):**
  * Anillo interactivo del ciclo (`CycleRing`) con indicador de fase actual (Menstruación, Fase Folicular, Ovulación, Fase Lútea), días restantes para el próximo período y estimación de ventana fértil.
  * Vista rápida semanal con indicadores diarios y acceso directo para registrar período o síntomas.
* **Calendario y Estadísticas (`Calendario` / `Estadísticas`):**
  * Vista mensual con código de colores por fase del ciclo.
  * Análisis histórico de duración promedio del ciclo y del período.
* **Personalización completa de apariencia (`Material 3`):**
  * Cambio reactivo en tiempo real entre **Modo Sistema**, **Modo Claro** y **Modo Oscuro**.
  * **4 paletas de color pastel** adaptadas tanto a modo claro como oscuro: **Rosa**, **Lavanda**, **Menta** y **Durazno**.
* **Widget de pantalla de inicio (`Jetpack Glance`):**
  * Widget nativo (`CtrlFemWidget`) sincronizado automáticamente con el estado del ciclo y el tema activo de la aplicación.
* **Recordatorios inteligentes:**
  * Notificaciones locales programables para aviso previo al período, inicio de ventana fértil/ovulación y recordatorio diario (con persistencia tras reinicio del dispositivo mediante `BootReceiver`).
* **Privacidad, seguridad y respaldos:**
  * Autenticación con correo electrónico y Google mediante **Firebase Authentication** (con recuperación de contraseña vía SMTP personalizado y validaciones de formulario en tiempo real).
  * Cifrado local de datos sensibles mediante **Android KeyStore (`AES-256-GCM`)**.
  * Opción para ocultar la vista previa de la pantalla en aplicaciones recientes (`FLAG_SECURE`).
  * Exportación y restauración manual de copias de seguridad locales, además de borrado total de registros o eliminación permanente de cuenta.

---

## 🛠️ Stack tecnológico y arquitectura

* **Lenguaje:** Kotlin
* **UI:** Jetpack Compose + Material Design 3 (Edge-to-Edge)
* **Widgets:** Jetpack Glance (`AppWidget`)
* **Backend & Auth:** Firebase Authentication & Cloud Firestore
* **Seguridad:** Android KeyStore (`CryptoManager`) + R8 / ProGuard habilitado en `release`
* **Notificaciones:** `AlarmManager` / `BroadcastReceiver` + canales de notificación nativos

### Estructura del proyecto

```text
app/src/main/java/com/example/ctrlfem/
├── content/          # Consejos y contenido informativo por fase (Tips.kt)
├── data/             # Motor de cálculo del ciclo (CycleEngine), repositorio, cifrado y modelos
├── notifications/    # Programador y receptores de alertas locales
├── ui/
│   ├── auth/         # Inicio de sesión, registro con validaciones y recuperación de clave
│   ├── calendar/     # Vista mensual del ciclo
│   ├── components/   # Componentes reutilizables e iconografía
│   ├── dialogs/      # Modales de registro de período y síntomas
│   ├── home/         # Pantalla principal y anillo del ciclo (CycleRing)
│   ├── onboarding/   # Configuración inicial del ciclo
│   ├── profile/      # Apariencia, privacidad, respaldos, notificaciones y cuenta
│   ├── stats/        # Estadísticas e historial del ciclo
│   └── theme/        # Sistema de temas Claro/Oscuro y 4 paletas pastel
└── widget/           # Widget de pantalla de inicio con Jetpack Glance
