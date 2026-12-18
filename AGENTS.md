# AGENTS.md - StudyHub

## Project
StudyHub is a small student app (notes and tasks) built to demonstrate modular
architecture and dependency injection with Dagger. Base package: com.example.projectstudy

## Language and tools
- Java source only. XML layouts with findViewById. No Kotlin, no Compose, no ViewBinding, no Fragments.
- Java version 11 in every module.
- Dagger 2.60.1 with annotationProcessor. No Hilt, kapt or KSP.
- Plain Dagger only: @Component, @Subcomponent, @Module, @Binds, @Inject, @Scope. No multibindings.
- Tests: JUnit4. Unit tests must not need Dagger or an emulator.

## Modules and dependency rules
- :app -> :feature-notes, :feature-tasks, :data, :core
- :feature-notes -> :core
- :feature-tasks -> :core
- :data -> :core
- :core -> nothing (except dagger via api)
- :feature-tasks is created only in task T5b, with the same rules as :feature-notes.
- Features never depend on each other and never depend on :data.
- Only :app knows every module. It assembles Dagger (AppComponent).
- Nothing else may be added to these dependencies.

## Module contents
- :core: pure Java library (java-library plugin). Holds the models (Note, Task), the repository
  interfaces (NoteRepository, TaskRepository) and scope annotations (@ActivityScope).
  No Android, no Room.
- :data: Android library. Repository implementations, DataModule. Room is allowed only here
  (and only from task T6).
- :feature-notes: Android library. Activities, ViewModel, adapter, layouts, NotesComponent.
  It only sees interfaces from :core.
- :feature-tasks: Android library (from T5b). Same structure as :feature-notes
  (TasksComponent, TasksViewModel, TasksAdapter, TasksActivity).
- :app: Application class, AppComponent, home screen, manifest.

## Build rules
- All dependency versions go in gradle/libs.versions.toml. Do not upgrade existing ones.
- Use `annotationProcessor` for dagger-compiler in :app, :data, :feature-notes and :feature-tasks.
- Each Android library has its own namespace: com.example.projectstudy.data,
  com.example.projectstudy.notes, com.example.projectstudy.tasks.

## UI rules
- All UI text in French, in strings.xml of the module that uses it. No hardcoded strings in layouts or code.

## Working rules
- Do ONLY the requested task. Do not create classes, modules or libraries that were not asked for.
- Do not refactor or modify files unrelated to the task.
- Do not delete existing files unless the task says so.
- After finishing, list every file created or modified.

## Modularity guard (never break these, whatever the task)
- :core is pure Java: no android.*, androidx.* or Room imports in it.
- :feature-notes and :feature-tasks never import com.example.projectstudy.data, and never import each other.
- Room (androidx.room) appears only in :data.
- Features get their dependencies only through Dagger, from interfaces in :core. They never call `new` on a repository.
- Only :app knows every module and assembles Dagger.
- Every new feature goes inside the module of its feature. Never put feature code in :app, except the home screen.
- If a request would break one of these rules, do not do it. Stop and explain why.