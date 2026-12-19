# AGENTS.md - StudyHub

## Project
StudyHub is a small student app (notes, tasks, settings, timer, stats) built to demonstrate modular
architecture and dependency injection with Dagger. Base package: com.example.projectstudy

## Language and tools
- Java source only. XML layouts with findViewById. No Kotlin, no Compose, no ViewBinding, no Fragments.
- Java version 11 in every module.
- Dagger 2.60.1 with annotationProcessor. No Hilt, kapt or KSP.
- Plain Dagger only: @Component, @Subcomponent, @Module, @Binds, @Inject, @Scope. No multibindings.
- Material Components are allowed in Android modules (libs.material).
- Tests: JUnit4. Unit tests must not need Dagger or an emulator.

## Modules and dependency rules
- :app -> :feature-notes, :feature-tasks, :feature-settings, :feature-timer, :feature-stats, :data, :core, :ui
- :feature-notes -> :core, :ui
- :feature-tasks -> :core, :ui
- :feature-settings -> :core, :ui
- :feature-timer -> :core, :ui
- :feature-stats -> :core, :ui
- :data -> :core
- :ui -> :core (plus appcompat, material, recyclerview)
- :core -> nothing (except dagger via api; testImplementation libs.junit)
- Features never depend on each other and never depend on :data.
- Only :app knows every module. It assembles Dagger (AppComponent).
- Nothing else may be added to these dependencies.

## Module contents and package structure
- :core: pure Java library (java-library plugin, java.util only, no java.time because minSdk is 24).
  Packages under `com.example.projectstudy.core`:
  - `core.model`: `Note`, `Task`, `DayStudy`, `NoteSort`, `ThemeMode`, `Destination`.
  - `core.repository`: `NoteRepository`, `TaskRepository`, `SettingsRepository`, `StudyLogRepository` (`getDay` and `getRange` alongside `addSession`, `getToday`, `getLastDays`).
  - `core.navigation`: `Navigator`.
  - `core.scope`: `@ActivityScope`, `@IoExecutor`.
  - `core.util`: `StudyDates`, `ActivityLevel` (mirrored tests in `core.util`).
  No Android, no Room.
- :data: Android library (namespace `com.example.projectstudy.data`). Room is allowed only here; schema export is enabled (`data/schemas/`).
  Packages under `com.example.projectstudy.data`:
  - `data.local.db`: `AppDatabase`, `NoteDao`, `NoteEntity`, `TaskDao`, `TaskEntity`.
  - `data.local.prefs`: `PrefsSettingsRepository`, `PrefsStudyLogRepository`.
  - `data.repository`: `RoomNoteRepository`, `RoomTaskRepository`, `InMemoryNoteRepository`, `InMemoryTaskRepository`.
  - `data.di`: `DataModule`.
- :ui: Android library (namespace `com.example.projectstudy.ui`). Holds only the shared design system:
  themes, light/night colors and dimens, bundled Plus Jakarta Sans static TTF fonts (SIL OFL in
  `ui/licenses/`, no Google downloadable fonts/GMS), shapes, text appearances, `ui_`-prefixed vector
  icons/drawables/layouts/strings, and Java classes split into:
  - `ui.view`: `StudyCalendarView`.
  - `ui.nav`: `BottomNavBinder`.
  - `ui.util`: `DayDetailBinder`.
  No Dagger, no Room, no domain logic.
- :feature-notes, :feature-tasks, :feature-settings, :feature-timer, :feature-stats: Android
  libraries with the same package layout under `com.example.projectstudy.<feature>`:
  - `<feature>.ui`: Activity (`NotesActivity`, `TasksActivity`, `SettingsActivity`, `TimerActivity`, `StatsActivity`) and RecyclerView adapters (`NotesAdapter`, `TasksAdapter`).
  - `<feature>.viewmodel`: ViewModel (plus `TimerTicker` and `CountDownTimerTicker` in `:feature-timer`).
  - `<feature>.di`: `@Subcomponent` and `ComponentProvider` interface.
  - `<feature>.model`: UI-only models where needed (e.g., `StatsSummary` in `:feature-stats`).
  - Tests mirror `viewmodel` (`<feature>.viewmodel`) and place test fakes in `<feature>.fake`.
  They only see interfaces/models from :core and shared design resources/views from :ui, and receive Navigator via `@Inject Navigator`. `TimerViewModel` exposes `getTotalSeconds()` as a read-only accessor for the countdown progress ring.
- :app: Application class (`StudyHubApp` at `com.example.projectstudy` root, registering `ActivityLifecycleCallbacks` for navigation), manifest, backup/extraction rules (`backup_rules.xml`, `data_extraction_rules.xml` covering `studyhub_settings.xml`, `studyhub_study_log.xml`, `studyhub.db`), and subpackages:
  - `home`: `HomeActivity`, `HomeViewModel` (mirrored tests in `home`).
  - `di`: `AppComponent`, `NavigationModule` (`@Binds` `@Singleton` `ActivityNavigator` to `Navigator`).
  - `navigation`: `ActivityNavigator`.

## Build rules
- All dependency versions go in gradle/libs.versions.toml. Do not upgrade existing ones.
- Use `annotationProcessor` for dagger-compiler in :app, :data and every feature module.
- Namespaces (unchanged for R class stability): `com.example.projectstudy`, `.data`, `.ui`, `.notes`, `.tasks`, `.settings`, `.timer`, `.stats`
- Room database version stays 1 unless a task explicitly says otherwise, with `exportSchema = true` and `room.schemaLocation = "$projectDir/schemas"`.

## UI and resource rules
- All UI text in French, in strings.xml of the module that uses it. No hardcoded strings in layouts or code.
- Resource naming: snake_case inside the owning module with consistent prefixes (`activity_`, `item_`, `dialog_`, `ic_`; `ui_` in `:ui`).
- Material 3 design system defined in :ui (`Theme.StudyHub`), extended by `Theme.Projectstudy` in :app.
  No chart libraries or calendar libraries: draw simple charts and calendars with plain Views.

## Modularity guard (never break these, whatever the task)
- :core is pure Java: no android.*, androidx.* or Room imports in it.
- Feature modules never import com.example.projectstudy.data, and never import each other.
- Room (androidx.room) appears only in :data.
- Features get their dependencies only through Dagger, from interfaces in :core. They never call `new` on a repository.
- Only :app knows every module and assembles Dagger.
- Every new feature goes inside the module of its feature. Never put feature code in :app, except the home screen.
- Do not change existing contracts (Note, Task, NoteRepository, TaskRepository) or Room entities unless the task says so.
- If a request would break one of these rules, do not do it. Stop and explain why.

## Working rules
- Do ONLY the requested task. Do not create classes, modules or libraries that were not asked for.
- Do not refactor or modify files unrelated to the task.
- Do not delete existing files unless the task says so.
- After finishing, list every file created or modified.
