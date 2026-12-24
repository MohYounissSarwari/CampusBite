plugins {
    alias(libs.plugins.android.application)
}

// Keep the standard sync and Run dependency set identical to StudentDashboardApp.
// The full database and screen tests are enabled only for the requested test build.
val runCampusTests = providers.gradleProperty("campusTests").orNull == "true"
val capturePath = providers.systemProperty("captureDir").orNull.orEmpty()

android {
    namespace = "pk.campusbite"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "pk.campusbite"
        minSdk = 24
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    if (runCampusTests) {
        sourceSets.getByName("test").java.directories.add("src/robolectric/java")
        testOptions.unitTests.isIncludeAndroidResources = true
    }

    buildTypes {
        release {
            optimization {
                enable = false
            }
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
}

dependencies {
    implementation(libs.activity.ktx)
    implementation(libs.appcompat)
    implementation(libs.constraintlayout)
    implementation(libs.material)
    testImplementation(libs.junit)
    if (runCampusTests) {
        testImplementation("org.robolectric:robolectric:4.18.1")
    }
    androidTestImplementation(libs.espresso.core)
    androidTestImplementation(libs.ext.junit)
}

tasks.withType<org.gradle.api.tasks.testing.Test>().configureEach {
    maxHeapSize = "2g"
    systemProperty("captureDir", capturePath)
}
