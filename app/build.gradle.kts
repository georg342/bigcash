import java.util.Properties

plugins {
    alias(libs.plugins.app.android.application)
    alias(libs.plugins.app.android.application.compose)
    alias(libs.plugins.app.hilt)
    alias(libs.plugins.app.detekt)
}

val keystorePropertiesFile = rootProject.file("keystore.properties")
val keystoreProperties = Properties().apply {
    if (keystorePropertiesFile.exists()) {
        keystorePropertiesFile.inputStream().use { load(it) }
    }
}

android {
    namespace = "com.bigcash.app"

    defaultConfig {
        applicationId = "com.bigcash.app"
        versionCode = 17
        versionName = "1.0.17"
        vectorDrawables.useSupportLibrary = true
    }

    signingConfigs {
        if (keystorePropertiesFile.exists()) {
            create("release") {
                storeFile = rootProject.file(keystoreProperties.getProperty("storeFile"))
                storePassword = keystoreProperties.getProperty("storePassword")
                keyAlias = keystoreProperties.getProperty("keyAlias")
                keyPassword = keystoreProperties.getProperty("keyPassword")
            }
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro",
            )
            if (keystorePropertiesFile.exists()) {
                signingConfig = signingConfigs.getByName("release")
            } else if (System.getenv("CI") != null) {
                // A debug signed APK cannot be installed over the released one, so CI must never ship it.
                throw GradleException(
                    "keystore.properties is missing. CI release builds must use the permanent BigCash key; " +
                        "restore it from the ANDROID_KEYSTORE_BASE64 secret before building.",
                )
            } else {
                logger.warn(
                    "keystore.properties not found: release APK signed with the debug key, installs only after " +
                        "uninstalling the released app.",
                )
                signingConfig = signingConfigs.getByName("debug")
            }
        }
    }

    buildFeatures {
        buildConfig = true
    }

    lint {
        // Release builds skip the vital lint pass: it is run explicitly in CI (./gradlew :app:lintVitalRelease).
        checkReleaseBuilds = false
        abortOnError = false
    }

    packaging {
        resources.excludes += setOf("/META-INF/{AL2.0,LGPL2.1}")
    }
}

dependencies {
    implementation(project(":core:model"))
    implementation(project(":core:parsing"))
    implementation(project(":core:database"))

    implementation(libs.findLibrary("androidx-core").get())
    implementation(libs.findLibrary("androidx-activity-compose").get())
    implementation(libs.findLibrary("androidx-lifecycle-runtime-compose").get())
    implementation(libs.findLibrary("androidx-lifecycle-viewmodel-compose").get())
    implementation(libs.findLibrary("androidx-hilt-lifecycle-viewmodel-compose").get())

    implementation(libs.findBundle("compose").get())
    implementation(libs.findLibrary("androidx-compose-material-icons-core").get())
    implementation(libs.findLibrary("androidx-compose-animation").get())

    implementation(libs.findLibrary("kotlinx-coroutines-core").get())
    implementation(libs.findLibrary("kotlinx-coroutines-android").get())

    testImplementation(libs.findBundle("unit-test").get())
    testImplementation(libs.findLibrary("junit").get())
}
