plugins {
    alias(libs.plugins.android.library)
}

android {
    namespace = "com.example.projectstudy.notes"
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
    implementation(project(":ui"))
    implementation(libs.appcompat)
    implementation(libs.material)
    implementation(libs.lifecycle.viewmodel)
    implementation(libs.lifecycle.livedata)
    implementation(libs.recyclerview)
    annotationProcessor(libs.dagger.compiler)
    testImplementation(libs.junit)
    testImplementation(libs.core.testing)
}
