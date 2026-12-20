plugins {
    alias(libs.plugins.ksp)
    alias(libs.plugins.androidApplication)
    alias(libs.plugins.kotlinAndroid)
    alias(libs.plugins.kotlinCompose)
}

import java.util.Properties

if (file("google-services.json").isFile) {
    apply(plugin = "com.google.gms.google-services")
}

val localProperties = Properties().apply {
    val file = rootProject.file("local.properties")
    if (file.exists()) {
        file.inputStream().use(::load)
    }
}

val keystoreProperties = Properties().apply {
    val file = rootProject.file("keystore.properties")
    if (file.exists()) {
        file.inputStream().use(::load)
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

    // The in-app language picker must also work offline after bundle installation.
    bundle {
        language { enableSplit = false }
    }

    compileSdk = 35

    defaultConfig {
        applicationId = "com.ecodala"
        minSdk = 24
        targetSdk = 35
        versionCode = 1
        versionName = "1.0"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }

    signingConfigs {
        if (releaseSigningReady) {
            create("release") {
                storeFile = file(secret("ECODALA_RELEASE_STORE_FILE").orEmpty())
                storePassword = secret("ECODALA_RELEASE_STORE_PASSWORD")
                keyAlias = secret("ECODALA_RELEASE_KEY_ALIAS")
                keyPassword = secret("ECODALA_RELEASE_KEY_PASSWORD")
            }
        }
    }

    buildTypes {
        debug {
            buildConfigField("Boolean", "ECODALA_LOGGING_ENABLED", "true")
        }
        release {
            buildConfigField("Boolean", "ECODALA_LOGGING_ENABLED", "false")
            if (releaseSigningReady) {
                signingConfig = signingConfigs.getByName("release")
            }
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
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
    jvmToolchain(17)
}

dependencies {
    implementation(libs.room.runtime)
    implementation(libs.room.ktx)
    ksp(libs.room.compiler)
    coreLibraryDesugaring(libs.desugarJdkLibs)
    implementation(platform(libs.firebaseBom))
    implementation(libs.firebaseAuth)
    implementation(libs.firebaseFirestore)
    implementation(libs.firebaseMessaging)
    implementation(libs.firebaseAnalytics)
    implementation(libs.coroutinesPlayServices)
    implementation(platform(libs.koinBom))
    implementation(libs.koinAndroid)
    implementation(libs.koinCompose)
    implementation(libs.lifecycleRuntimeCompose)
    implementation(platform(libs.composeBom))
    implementation(libs.activityCompose)
    implementation(libs.appcompat)
    implementation(libs.material3)
    implementation(libs.materialIconsExtended)
    implementation(libs.ui)
    implementation(libs.uiToolingPreview)
    implementation(libs.lifecycleViewmodelCompose)
    implementation(libs.navigationCompose)
    implementation(libs.datastorePreferences)
    implementation(libs.kotlinxCoroutinesAndroid)
    implementation(libs.okhttp)
    implementation(libs.retrofit)
    implementation(libs.converterMoshi)
    implementation(libs.moshiKotlin)
    implementation(libs.playServicesLocation)
    implementation(libs.osmdroidAndroid)
    implementation(libs.cameraCore)
    implementation(libs.cameraCamera2)
    implementation(libs.cameraLifecycle)
    implementation(libs.cameraView)

    androidTestImplementation(libs.androidTestJunit)
    androidTestImplementation(libs.androidTestRunner)

    testImplementation(libs.junit)
    testImplementation(libs.kotlinxCoroutinesTest)

    debugImplementation(libs.uiTooling)
    debugImplementation(libs.uiTestManifest)
}
