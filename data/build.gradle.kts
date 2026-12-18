plugins {
    alias(libs.plugins.android.library)
}

android {
    namespace = "com.example.projectstudy.data"
    compileSdk = 37

    defaultConfig {
        minSdk = 24
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
}

dependencies {
    implementation(project(":core"))
    implementation(libs.room.runtime)
    annotationProcessor(libs.room.compiler)
    annotationProcessor(libs.dagger.compiler)
    testImplementation(libs.junit)
}
