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
- :app -> :feature-notes, :feature-tasks, :feature-settings, :feature-timer, :feature-stats, :data, :core
- :feature-notes -> :core
- :feature-tasks -> :core
- :feature-settings -> :core
- :feature-timer -> :core
- :feature-stats -> :core
- :data -> :core
- :core -> nothing (except dagger via api)
- Features never depend on each other and never depend on :data.
- Only :app knows every module. It assembles Dagger (AppComponent).
- Nothing else may be added to these dependencies.

## Module contents
- :core: pure Java library (java-library plugin). Holds the models (Note, Task, DayStudy),
  the enums (NoteSort, ThemeMode), the repository interfaces (NoteRepository, TaskRepository,
  SettingsRepository, StudyLogRepository) and scope annotations (@ActivityScope).
  No Android, no Room.
- :data: Android library. Repository implementations (Room for notes and tasks,
  SharedPreferences for settings and the study log) and DataModule.
  Room is allowed only here.
- :feature-notes, :feature-tasks, :feature-settings, :feature-timer, :feature-stats: Android
  libraries with the same structure: Activity, ViewModel, layouts, a @Subcomponent, a
  ComponentProvider interface. They only see interfaces from :core.
- :app: Application class, AppComponent, home screen, manifest.

## Build rules
- All dependency versions go in gradle/libs.versions.toml. Do not upgrade existing ones.
- Use `annotationProcessor` for dagger-compiler in :app, :data and every feature module.
- Namespaces: com.example.projectstudy.data, .notes, .tasks, .settings, .timer, .stats
- Room database version stays 1 unless a task explicitly says otherwise.

## UI rules
- All UI text in French, in strings.xml of the module that uses it. No hardcoded strings in layouts or code.
- Material style consistent with the existing screens. No chart libraries: draw simple charts with plain Views.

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