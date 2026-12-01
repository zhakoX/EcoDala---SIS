import java.util.Properties

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.plugin.compose")


    alias(libs.plugins.google.services)

}

// Local configuration
val localProperties = Properties().apply {
    val file = rootProject.file("local.properties")
    if (file.exists()) {
        file.inputStream().use { load(it) }
    }
}

val keystoreProperties = Properties().apply {
    val file = rootProject.file("keystore.properties")
    if (file.exists()) {
        file.inputStream().use { load(it) }
    }
}

fun secret(name: String): String? {
    return localProperties.getProperty(name)
        ?: keystoreProperties.getProperty(name)
        ?: System.getenv(name)
}

val releaseSigningReady = listOf(
    "ECODALA_RELEASE_STORE_FILE",
    "ECODALA_RELEASE_STORE_PASSWORD",
    "ECODALA_RELEASE_KEY_ALIAS",
    "ECODALA_RELEASE_KEY_PASSWORD"
).all { !secret(it).isNullOrBlank() }

android {
    namespace = "com.ecodala"

    compileSdk = 37
    buildToolsVersion = "37.0.0"

    defaultConfig {
        applicationId = "com.ecodala"

        minSdk = 24
        targetSdk = 37

        versionCode = 4
        versionName = "2.0.2-sis4"
    }

    testOptions {
        unitTests.isReturnDefaultValues = true
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }

    signingConfigs {
        if (releaseSigningReady) {
            create("release") {
                storeFile = file(
                    secret("ECODALA_RELEASE_STORE_FILE").orEmpty()
                )
                storePassword = secret(
                    "ECODALA_RELEASE_STORE_PASSWORD"
                )
                keyAlias = secret(
                    "ECODALA_RELEASE_KEY_ALIAS"
                )
                keyPassword = secret(
                    "ECODALA_RELEASE_KEY_PASSWORD"
                )
            }
        }
    }

    buildTypes {
        debug {
            buildConfigField(
                "Boolean",
                "ECODALA_LOGGING_ENABLED",
                "true"
            )
        }

        release {
            buildConfigField(
                "Boolean",
                "ECODALA_LOGGING_ENABLED",
                "false"
            )

            if (releaseSigningReady) {
                signingConfig = signingConfigs.getByName("release")
            }

            isMinifyEnabled = true
            isShrinkResources = true

            proguardFiles(
                getDefaultProguardFile(
                    "proguard-android-optimize.txt"
                ),
                "proguard-rules.pro"
            )
        }
    }

    compileOptions {
        isCoreLibraryDesugaringEnabled = true

        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

kotlin {
    compilerOptions {
        jvmTarget.set(
            org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17
        )
    }
}

dependencies {
    implementation(platform(libs.koin.bom))
    implementation(libs.koin.android)
    implementation(libs.koin.androidx.compose)
    testImplementation(platform(libs.koin.bom))
    testImplementation(libs.koin.test)

    implementation(platform(libs.firebase.bom))
    implementation(libs.firebase.auth)
    implementation(libs.firebase.firestore)
    implementation(libs.firebase.messaging)
    implementation(libs.firebase.analytics)
    implementation(libs.kotlinx.coroutines.play.services)


    implementation(libs.retrofit)
    implementation(libs.converter.gson)

    // Java API desugaring
    coreLibraryDesugaring(libs.desugarJdkLibs)

    // Jetpack Compose
    implementation(
        platform(libs.compose.bom)
    )

    implementation(libs.composeUi)
    implementation(libs.composePreview)
    implementation(libs.material3)
    implementation(libs.material.icons.extended)

    // AndroidX Activity
    implementation(
        libs.activity.compose
    )

    // AndroidX AppCompat
    implementation(
        libs.appcompat
    )

    // Lifecycle / MVVM
    implementation(
        libs.lifecycle.viewmodel.compose
    )

    implementation(
        libs.lifecycle.runtime.compose
    )

    // Navigation
    implementation(
        libs.navigation.compose
    )

    // DataStore
    implementation(libs.datastore.preferences)

    // Kotlin Coroutines
    implementation(libs.kotlinx.coroutines.android)

    // OpenStreetMap
    implementation(
        libs.osmdroid.android
    )

    // Unit Testing
    testImplementation(
        libs.junit
    )

    testImplementation(libs.kotlinx.coroutines.test)

    // Debug Tools
    debugImplementation(
        libs.composeTooling
    )

}