# Daily Task Manager

[![Android CI](https://github.com/CatalinDP/DailyTaskManager/actions/workflows/android.yml/badge.svg)](https://github.com/CatalinDP/DailyTaskManager/actions/workflows/android.yml)
[![Licencia: MIT](https://img.shields.io/badge/License-MIT-blue.svg)](LICENSE)

**Tu día, con buen ritmo.** App nativa de Android para construir una rutina diaria. Tiene tareas recurrentes con recordatorios que te acompañan hasta que acaba cada una, un panel que celebra tu progreso y avisos para levantarte y moverte.

[English](README.md)

<p align="center">
  <img src="docs/screenshots/home.png" width="260" alt="home">
  <img src="docs/screenshots/home_dark.png" width="260" alt="home_dark">
</p>

---

## Funcionalidades

### Rutina y tareas
- **Tareas recurrentes**: cada tarea tiene nombre, hora de inicio y de fin, y los días de la semana en que se repite.
- **Vista por día**: consulta las tareas de cualquier día de la semana, ordenadas por hora de inicio.
- **Márcalas al terminar**: marca como hechas las tareas de hoy. Cada día se guarda por separado, así que conservas el historial.
- **Borrar con deshacer**: desliza la tarea o usa *Eliminar tarea* en su hoja de edición (también accesible con TalkBack). Solo se borra cuando se cierra el aviso de "Deshacer".
- **Edición directa**: toca una tarea para modificarla. Las estadísticas pasadas siguen usando los días y las tareas de entonces: editar los días o borrar una tarea nunca reescribe tu historial.
- **Validación**: una tarea necesita un nombre y al menos un día, y tiene que terminar después de empezar.

<p align="center">
  <img src="docs/screenshots/tasks.png" width="260" alt="tasks">
  <img src="docs/screenshots/task_edit.png" width="260" alt="task_edit">
  <img src="docs/screenshots/tasks_dark.png" width="260" alt="tasks_dark">
</p>

### Recordatorios inteligentes
- **Notificación a la hora de inicio**: alarmas exactas cuando el sistema lo permite y, si no, alarmas inexactas automáticamente.
- **Notificación persistente**: sigue visible hasta la hora de fin de la tarea y desaparece sola cuando acaba.
- **Acciones desde la notificación**: *Completar* la tarea o *Posponer 10 min*. El recordatorio pospuesto vuelve a sonar.
- **Aguanta el día a día**: los recordatorios se reprograman al reiniciar el móvil, al actualizar la app, al cambiar la hora o la zona horaria, al cambiar el permiso de alarmas exactas y cada vez que se abre la app (cubre los cierres forzados y las copias restauradas en un móvil nuevo).
- **Avisa cuando no pueden funcionar**: un aviso tras guardar una tarea si las notificaciones están desactivadas, y un consejo si no se permiten las alarmas exactas.

<!-- TODO: captura de la notificación de tarea con sus acciones -->

### Panel de inicio
- **Progreso de hoy**: un anillo animado con el porcentaje de tareas de hoy completadas.
- **Gráfico semanal**: el porcentaje completado de cada día de la semana actual (empezando por el primer día de tu idioma), con el día de hoy resaltado.
- **Racha**: los días seguidos en los que completaste al menos una tarea programada.
- **Próximas tareas**: las tres siguientes que aún te quedan hoy (sin completar y sin terminar).
- **Tarjeta del tiempo** (opcional, desactivada por defecto): temperatura actual, máxima y mínima del día y probabilidad de lluvia, en °C o °F. Usa [Open-Meteo](https://open-meteo.com/) y no necesita clave de API. La ubicación solo se pide al activarla, y antes se explica para qué.

<!-- TODO: captura del panel de Inicio con la tarjeta del tiempo -->

### Recordatorios para levantarte
- Avisos para levantarte y estirarte cada 1, 2, 3 o 4 horas.
- Solo saltan dentro de la franja horaria que elijas, por ejemplo de 09:00 a 21:00.

### Personalización
- **Onboarding** para indicar tu nombre y a qué hora empieza tu día.
- **Tema** del sistema, claro u oscuro, con Material 3 y barras del sistema edge-to-edge.
- **Ajustes**: estado de los permisos de notificaciones, alarmas exactas y ubicación con acceso directo a cada uno, unidad de temperatura, mostrar u ocultar el tiempo y enviar comentarios.
- **Traducida** al inglés y al español, con idioma por app en Android 13+ y horas en el formato de 12/24 h elegido en el sistema.
- **Accesible**: controles etiquetados para TalkBack, zonas táctiles de 48 dp, diseños que crecen con fuentes grandes y colores con contraste WCAG.

<p align="center">
  <img src="docs/screenshots/onboarding.png" width="260" alt="onboarding">
  <img src="docs/screenshots/settings.png" width="260" alt="settings">
</p>

---

## Stack tecnológico

| Área | Tecnología |
| --- | --- |
| Lenguaje | Kotlin 2.2.10 (target Java 17) |
| UI | Jetpack Compose (BOM 2026.09.00), Material 3, Material Icons Extended |
| Navegación | Navigation Compose 2.10.2 con rutas type-safe `@Serializable` |
| Inyección de dependencias | Koin 4.2.2 (`koin-android`, `koin-compose`, `koin-compose-viewmodel`) |
| Base de datos local | Room 2.8.5 (KSP 2.3.4, plugin Gradle de Room con esquemas exportados) |
| Preferencias | Jetpack DataStore Preferences 1.3.0 |
| Red | Ktor Client 3.6.1 (motor OkHttp, content negotiation, timeouts) |
| Serialización | kotlinx.serialization JSON 1.11.0 |
| Asincronía | Kotlin Coroutines y Flow (`StateFlow`, `stateIn`, `shareIn`, `flatMapLatest`) |
| Ubicación | Google Play Services Location 21.4.0 + `kotlinx-coroutines-play-services` |
| Programación de avisos | `AlarmManager` (alarmas exactas o inexactas) y `BroadcastReceiver`s |
| Arranque | AndroidX SplashScreen 1.2.0 |
| Logs | Timber 5.0.1 (solo en builds de debug) |
| Testing | JUnit 4, kotlinx-coroutines-test, Turbine, AndroidX Test, Room Testing |
| Build | Gradle 9.6, Android Gradle Plugin 9.5.0, version catalog (`gradle/libs.versions.toml`), CI con GitHub Actions |

**Niveles de SDK:** `minSdk 26` (Android 8.0) · `targetSdk / compileSdk 37`

---

## Arquitectura

La app es un único módulo (`:app`) con **MVVM y flujo de datos unidireccional**:

```
UI Compose  ──eventos──▶  ViewModel  ──▶  Caso de uso / Repositorio  ──▶  Room · DataStore · Ktor · Play Services
     ▲                        │
     └───── StateFlow ────────┘
```

- **UI (Compose):** cada pantalla recoge un único `StateFlow<…UiState>` con `collectAsStateWithLifecycle()` y envía los eventos del usuario a su ViewModel. Los permisos y los intents del sistema se quedan en la capa de UI.
- **ViewModels:** uno por pantalla. Exponen estado de UI inmutable a partir de los `Flow` de los repositorios con `stateIn(WhileSubscribed)`, guardan el estado de formularios y navegación en `SavedStateHandle` para sobrevivir a la muerte del proceso, y muestran los fallos de escritura como avisos en vez de cerrar la app.
- **Tiempo:** un único `TimeProvider` inyectado alimenta todo lo que depende de la fecha. Escucha el tick de minuto del sistema y los cambios de fecha, hora y zona horaria, así que todas las pantallas coinciden en qué día es "hoy" y los tests pueden fijar el reloj.
- **Orquestación:** `TaskReminderUseCase` mantiene sincronizados la base de datos, las alarmas y las notificaciones publicadas: insertar → programar, actualizar → reprogramar, borrar → cancelar. `TaskStatsUseCase` calcula el gráfico semanal y la racha a partir del historial de días.
- **Datos:**
  - Los repositorios (`TaskRepository`, `UserRepository`, `SettingsRepository`, `LocationRepository`, `WeatherRepository`) aíslan Room, DataStore, el Fused Location Provider y la API de Open-Meteo.
  - Las tareas se borran de forma lógica y una tabla `task_schedule` guarda qué días se repetía cada tarea en cada momento, así que las estadísticas de días pasados no cambian.
  - Los errores de red se traducen en esta capa; la cancelación de corrutinas se relanza.
- **Segundo plano:**
  - `TaskAlarmScheduler` y `StandUpScheduler` programan las alarmas detrás de interfaces pequeñas (`ReminderScheduler`, `StandUpReminderScheduler`, `ReminderNotifier`) que los tests sustituyen por fakes.
  - Los receivers muestran las notificaciones, gestionan sus acciones y reprograman tras un reinicio o un cambio de hora.
- **DI:** un único módulo de Koin (`AppModule.kt`) conecta todas las piezas. Los receivers obtienen sus dependencias con `KoinComponent`.

### Estructura del proyecto

```
app/src/main/java/io/github/catalindp/dailytask/
├── AppModule.kt               # Módulo de Koin
├── DailyTaskApplication.kt    # Koin, Timber, canales de notificación
├── MainActivity.kt            # Splash + tema + navegación
├── components/                # Composables reutilizables (TaskItem, WeeklyStatView, WeatherComponent…)
├── dao/                       # DAOs de Room
├── database/                  # AppDatabase, type converters, migraciones
├── model/                     # Entidades y modelos (Task, TaskCompletion, User, StandUpConfig…)
├── navigation/                # Rutas type-safe, NavHost, destinos de la barra inferior
├── notifications/             # Programador de alarmas, receivers, notificaciones
│   └── standUp/               # Recordatorios para levantarse
├── repository/                # Repositorios y TaskReminderUseCase
├── ui/                        # Tema y mapeo de enums a strings
├── uistate/                   # Clases de estado de UI y errores de validación
├── utils/                     # Fechas, cálculo de próximos avisos y de la racha, intents del sistema
├── viewmodel/                 # Un ViewModel por pantalla + MainViewModel (arranque, reprogramar avisos)
└── views/                     # Pantallas: Onboarding, Inicio, Tareas, Ajustes, hoja de crear tarea

app/src/debug/                 # Datos de ejemplo (solo debug; en release hay una versión vacía)
app/schemas/                   # Esquemas de Room exportados (usados por los tests de migración)
app/src/test/                  # Tests unitarios JVM con fakes en memoria
app/src/androidTest/           # Tests instrumentados (migraciones de base de datos)
```

---

## Cómo ejecutarlo

### Requisitos
- Una versión reciente de **Android Studio** compatible con AGP 9.5.
- **JDK 17** o superior. Vale el JDK que incluye Android Studio.
- Emulador o dispositivo con **Android 8.0 (API 26)** o superior.

No hacen falta claves de API ni configuración extra: la API del tiempo es pública.

### Ejecutar

```bash
git clone <url-del-repositorio>
cd DailyTaskManager
./gradlew :app:installDebug          # Windows: gradlew.bat :app:installDebug
```

O abre el proyecto en Android Studio y pulsa **Run**.

Las builds de debug rellenan una base de datos vacía con tareas y completados de ejemplo, para que el panel tenga datos desde el primer arranque.

### Tests

```bash
./gradlew :app:testDebugUnitTest            # Tests unitarios JVM
./gradlew :app:lintDebug                    # Android lint (falla si hay errores)
./gradlew :app:connectedDebugAndroidTest    # Tests instrumentados, requiere dispositivo/emulador
```

### Permisos

| Permiso | Para qué |
| --- | --- |
| `POST_NOTIFICATIONS` | Recordatorios de tareas y de levantarse (Android 13+) |
| `SCHEDULE_EXACT_ALARM` | Avisos a la hora exacta. Si se deniega, se usan alarmas inexactas |
| `RECEIVE_BOOT_COMPLETED` | Reprogramar los avisos tras reiniciar |
| `ACCESS_COARSE_LOCATION` | Ubicación aproximada para la tarjeta del tiempo (opcional) |
| `INTERNET` | Previsión del tiempo |

### Privacidad

Sin cuentas, analítica, anuncios ni informes de errores. Las tareas y los ajustes se quedan en el dispositivo (y en tu copia de seguridad de Google si la tienes activada). Con la tarjeta del tiempo activada, la ubicación aproximada, redondeada a ~1 km, se envía a Open-Meteo. Política completa: [`docs/privacy-policy.md`](docs/privacy-policy.md), publicada en <https://cdpstudio.es/dailytask/privacy>.

---

## Estado del proyecto

🚧 **En desarrollo activo**, versión `0.5.1`.

- Las funcionalidades principales (tareas, recordatorios, panel, avisos para levantarse, ajustes y onboarding) funcionan.
- Los tests unitarios cubren la programación de avisos, la racha y el historial de días, el almacén de ajustes, el caso de uso de recordatorios y el ViewModel de crear/editar. Los tests instrumentados comprueban las migraciones de la base de datos.
- La CI compila, ejecuta los tests y pasa lint en cada push.

---

## Licencia

[MIT](LICENSE) © 2026 CatalinDP

---

## Próximos pasos

- [ ] **Preparar el release:** verificar la build de release con R8 y configurar la firma.
- [ ] **Más tests:** de DAOs con Room en memoria y de los ViewModels de Inicio y Tareas.
- [ ] **Calidad de código:** añadir ktlint o detekt a la CI.
- [ ] **Avisos con antelación:** notificar 5/10/15 minutos antes de que empiece la tarea.
- [ ] **Tareas que cruzan la medianoche**, por ejemplo de 23:00 a 01:00.
- [ ] **Widget** de pantalla de inicio con el progreso de hoy y la siguiente tarea.
