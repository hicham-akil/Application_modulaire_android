plugins {
    alias(libs.plugins.android.application)
}

android {
    namespace = "com.example.projectstudy"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "com.example.projectstudy"
        minSdk = 24
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            optimization {
                enable = true
                packageScope = setOf("androidx.**", "kotlin.**", "kotlinx.**")
            }
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
}

dependencies {
    implementation(project(":feature-notes"))
    implementation(project(":feature-tasks"))
    implementation(project(":feature-settings"))
    implementation(project(":feature-timer"))
    implementation(project(":feature-stats"))
    implementation(project(":data"))
    implementation(project(":core"))
    annotationProcessor(libs.dagger.compiler)
    implementation(libs.activity.ktx)
    implementation(libs.appcompat)
    implementation(libs.constraintlayout)
    implementation(libs.material)
    testImplementation(libs.junit)
    androidTestImplementation(libs.espresso.core)
    androidTestImplementation(libs.ext.junit)
}