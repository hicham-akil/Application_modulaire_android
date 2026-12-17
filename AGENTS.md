The project already exists (module :app). Read the namespace in app/build.gradle.kts and call it BASE. Add three modules and NOTHING else:
- :core, a plain java-library (java-library plugin only: no Android plugin, no Kotlin plugin, no AndroidManifest, no Room)
- :data, an Android library, namespace BASE.data
- :feature-notes, an Android library, namespace BASE.notes

Dependencies: :app -> :feature-notes, :data, :core; :data -> :core; :feature-notes -> :core. :feature-notes must NOT depend on :data.
:core exposes dagger with `api`. :data, :feature-notes and :app use `annotationProcessor` with dagger-compiler (version 2.60.1, defined in gradle/libs.versions.toml). Use the same Java version everywhere. Register the modules in settings.gradle.kts.

Strict limits: do NOT create any .java or .xml files (except the manifests an Android library needs, if any). Do NOT add Room, ViewBinding, Fragments or any extra library. Do NOT modify MainActivity or any existing layout. Then list the files changed.