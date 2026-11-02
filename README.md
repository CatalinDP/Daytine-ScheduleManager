# Daily Task Manager

[![Android CI](https://github.com/CatalinDP/DailyTaskManager/actions/workflows/android.yml/badge.svg)](https://github.com/CatalinDP/DailyTaskManager/actions/workflows/android.yml)
[![License: MIT](https://img.shields.io/badge/License-MIT-blue.svg)](LICENSE)

**Your day, at a good pace.** A native Android app for building a daily routine: recurring tasks with reminders that stay with you until each task is over, a dashboard that celebrates your progress, and gentle reminders to get up and move.

[Español](README.es.md)

<p align="center">
  <img src="docs/screenshots/home.png" width="260" alt="home">
  <img src="docs/screenshots/home_dark.png" width="260" alt="home_dark">
</p>

---

## Features

### Routine and tasks
- **Recurring tasks**: give each task a name, a start and end time, and the days of the week it repeats.
- **Day-by-day view**: browse the tasks for any weekday, sorted by start time.
- **Check off as you go**: mark today's tasks as done. Completions are stored per day, so your history is kept.
- **Delete with undo**: swipe a task away, or use *Delete task* in its edit sheet (also reachable with TalkBack). It is only deleted once the "Undo" snackbar is gone.
- **Edit in place**: tap a task to change it. Past stats keep using the days and tasks that applied back then: editing the days or deleting a task never rewrites your history.
- **Validation**: a task needs a name and at least one day, and must end after it starts.

<p align="center">
  <img src="docs/screenshots/tasks.png" width="260" alt="tasks">
  <img src="docs/screenshots/task_edit.png" width="260" alt="task_edit">
  <img src="docs/screenshots/tasks_dark.png" width="260" alt="tasks_dark">
</p>

### Smart reminders
- **Notifications at start time**: exact alarms when the system allows them, with an automatic fallback to inexact alarms when it doesn't.
- **Ongoing notification**: stays visible until the task's end time, and dismisses itself when the time is up.
- **Actions from the notification**: *Complete* the task, or *Postpone 10 min*. The snoozed reminder rings again.
- **Survives the real world**: reminders are rescheduled after a reboot, an app update, a time or time-zone change, when the exact-alarm permission changes, and every time the app opens (covering force-stops and backups restored on a new phone).
- **Tells you when they can't work**: a snackbar after saving a task if notifications are off, and a tip when exact alarms are not allowed.

<!-- TODO: screenshot of the task notification with its actions -->

### Dashboard
- **Today's progress**: an animated ring with the percentage of today's tasks completed.
- **Weekly chart**: completion rate for each day of the current week (starting on your locale's first day), with today highlighted.
- **Streak**: consecutive days in which you completed at least one scheduled task.
- **Up next**: the next three tasks still pending today (not completed and not over yet).
- **Weather card** (optional, off by default): current temperature, today's max/min and chance of rain, in °C or °F. Powered by [Open-Meteo](https://open-meteo.com/), with no API key. Location is only requested when you turn it on, with an explanation first.

<!-- TODO: screenshot of the Home dashboard with the weather card -->

### Stand-up reminders
- Reminders to get up and stretch every 1, 2, 3 or 4 hours.
- They only fire within a time window you choose, for example 09:00–21:00.

### Personalisation
- **Onboarding** to set your name and the time your day starts.
- **Theme**: system, light or dark, with Material 3 and edge-to-edge system bars.
- **Settings hub**: see and open the notification, exact-alarm and location permissions, choose the temperature unit, toggle the weather card, and send feedback.
- **Localised** in English and Spanish, with the per-app language setting on Android 13+, and times shown in the 12/24-hour format chosen in the system.
- **Accessible**: labelled controls for TalkBack, 48 dp touch targets, layouts that grow with large fonts, and colour pairs that meet WCAG contrast.

<p align="center">
  <img src="docs/screenshots/onboarding.png" width="260" alt="onboarding">
  <img src="docs/screenshots/settings.png" width="260" alt="settings">
</p>

---

## Tech stack

| Area | Technology |
| --- | --- |
| Language | Kotlin 2.2.10 (Java 17 target) |
| UI | Jetpack Compose (BOM 2026.09.00), Material 3, Material Icons Extended |
| Navigation | Navigation Compose 2.10.2 with type-safe `@Serializable` routes |
| Dependency injection | Koin 4.2.2 (`koin-android`, `koin-compose`, `koin-compose-viewmodel`) |
| Local database | Room 2.8.5 (KSP 2.3.4, Room Gradle plugin with exported schemas) |
| Preferences | Jetpack DataStore Preferences 1.3.0 |
| Networking | Ktor Client 3.6.1 (OkHttp engine, content negotiation, timeouts) |
| Serialization | kotlinx.serialization JSON 1.11.0 |
| Async | Kotlin Coroutines and Flow (`StateFlow`, `stateIn`, `shareIn`, `flatMapLatest`) |
| Location | Google Play Services Location 21.4.0 + `kotlinx-coroutines-play-services` |
| Scheduling | `AlarmManager` (exact or inexact alarms) and `BroadcastReceiver`s |
| App startup | AndroidX SplashScreen 1.2.0 |
| Logging | Timber 5.0.1 (debug builds only) |
| Testing | JUnit 4, kotlinx-coroutines-test, Turbine, AndroidX Test, Room Testing |
| Build | Gradle 9.6, Android Gradle Plugin 9.5.0, version catalog (`gradle/libs.versions.toml`), GitHub Actions CI |

**SDK levels:** `minSdk 26` (Android 8.0) · `targetSdk / compileSdk 37`

---

## Architecture

The app is a single module (`:app`) using **MVVM with unidirectional data flow**:

```
Compose UI  ──events──▶  ViewModel  ──▶  Use case / Repository  ──▶  Room · DataStore · Ktor · Play Services
     ▲                       │
     └──── StateFlow ────────┘
```

- **UI (Compose):** each screen collects one `StateFlow<…UiState>` with `collectAsStateWithLifecycle()` and sends user events to its ViewModel. Permissions and system intents stay in the UI layer.
- **ViewModels:** one per screen. They expose immutable UI state built from repository `Flow`s with `stateIn(WhileSubscribed)`, keep form and navigation state in `SavedStateHandle` so it survives process death, and report failed writes as one-off snackbar messages instead of crashing.
- **Time:** a single injected `TimeProvider` drives every date-dependent flow. It listens to the system minute tick and the date, time and time-zone change broadcasts, so screens agree on "today" past midnight and tests can fix the clock.
- **Domain orchestration:** `TaskReminderUseCase` keeps persistence, alarms and posted notifications in sync: insert → schedule, update → reschedule, delete → cancel. `TaskStatsUseCase` computes the weekly chart and the streak from the schedule history.
- **Data:**
  - Repositories (`TaskRepository`, `UserRepository`, `SettingsRepository`, `LocationRepository`, `WeatherRepository`) hide Room, DataStore, the Fused Location Provider and the Open-Meteo API.
  - Tasks are soft-deleted, and a `task_schedule` table records which days each task repeated on over time, so stats for past days never change.
  - Network errors are mapped at the repository boundary; coroutine cancellation is rethrown.
- **Background:**
  - `TaskAlarmScheduler` and `StandUpScheduler` program alarms behind small interfaces (`ReminderScheduler`, `StandUpReminderScheduler`, `ReminderNotifier`) that tests replace with fakes.
  - Receivers show the notifications, handle their actions, and reschedule after a boot or time change.
- **DI:** a single Koin module (`AppModule.kt`) wires everything together. Receivers get their dependencies through `KoinComponent`.

### Project structure

```
app/src/main/java/io/github/catalindp/dailytask/
├── AppModule.kt               # Koin module
├── DailyTaskApplication.kt    # Koin, Timber, notification channels
├── MainActivity.kt            # Splash + theme + navigation host
├── components/                # Reusable composables (TaskItem, WeeklyStatView, WeatherComponent…)
├── dao/                       # Room DAOs
├── database/                  # AppDatabase, type converters, migrations
├── model/                     # Entities and domain models (Task, TaskCompletion, User, StandUpConfig…)
├── navigation/                # Type-safe routes, NavHost, bottom bar destinations
├── notifications/             # Alarm scheduler, receivers, notifier
│   └── standUp/               # Stand-up reminder scheduling
├── repository/                # Repositories and TaskReminderUseCase
├── ui/                        # Theme and enum → string resource mappers
├── uistate/                   # UI state classes and validation errors
├── utils/                     # Date helpers, trigger-time and streak calculation, system intents
├── viewmodel/                 # One ViewModel per screen + MainViewModel (startup state, reschedule)
└── views/                     # Screens: Onboarding, Home, Tasks, Settings, create-task sheet

app/src/debug/                 # Sample data seeder (debug builds only; release has a no-op)
app/schemas/                   # Exported Room schemas (used by migration tests)
app/src/test/                  # JVM unit tests with in-memory fakes
app/src/androidTest/           # Instrumented tests (database migrations)
```

---

## Getting started

### Requirements
- A recent **Android Studio** release with support for AGP 9.5.
- **JDK 17** or newer. The JDK bundled with Android Studio works.
- An emulator or device running **Android 8.0 (API 26)** or later.

No API keys or extra configuration are needed. The weather API is public.

### Run

```bash
git clone <repository-url>
cd DailyTaskManager
./gradlew :app:installDebug          # Windows: gradlew.bat :app:installDebug
```

Or open the project in Android Studio and press **Run**.

Debug builds fill an empty database with sample tasks and completions, so the dashboard has data to show from the first launch.

### Tests

```bash
./gradlew :app:testDebugUnitTest            # JVM unit tests
./gradlew :app:lintDebug                    # Android lint (fails on errors)
./gradlew :app:connectedDebugAndroidTest    # Instrumented tests, needs a device/emulator
```

### Permissions used

| Permission | Why |
| --- | --- |
| `POST_NOTIFICATIONS` | Task and stand-up reminders (Android 13+) |
| `SCHEDULE_EXACT_ALARM` | Reminders exactly on time. Falls back to inexact alarms if denied |
| `RECEIVE_BOOT_COMPLETED` | Rescheduling reminders after a reboot |
| `ACCESS_COARSE_LOCATION` | Approximate location for the weather card (optional) |
| `INTERNET` | Weather forecast |

### Privacy

No accounts, analytics, ads or crash reporting. Tasks and settings stay on the device (and in your Google backup if enabled). With the weather card on, the approximate location, rounded to about 1 km, is sent to Open-Meteo. Full policy: [`docs/privacy-policy.md`](docs/privacy-policy.md), published at <https://cdpstudio.es/dailytask/privacy>.

---

## Project status

🚧 **In active development**, version `0.5.1`.

- The core features (tasks, reminders, dashboard, stand-up reminders, settings and onboarding) work.
- Unit tests cover scheduling, streak and schedule history, the settings store, the reminder use case and the create/edit ViewModel. Instrumented tests check database migrations.
- CI builds, tests and lints every push.

---

## License

[MIT](LICENSE) © 2026 CatalinDP

---

## Roadmap

- [ ] **Release readiness:** verify the R8 release build and set up signing.
- [ ] **More tests:** DAO tests on in-memory Room and Home/Tasks ViewModel tests.
- [ ] **Code quality:** add ktlint or detekt to CI.
- [ ] **Lead-time reminders:** get notified 5/10/15 minutes before a task starts.
- [ ] **Tasks across midnight**, e.g. 23:00–01:00.
- [ ] **Home screen widget** with today's progress and the next task.
