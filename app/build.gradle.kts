import com.android.build.gradle.internal.cxx.configure.gradleLocalProperties


plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
    id("com.google.devtools.ksp")
    id("vkid.manifest.placeholders")
    id("ru.ok.tracer") version "1.6.0"
}

val lp = gradleLocalProperties(rootDir, providers)

android {
    compileSdk = 36

    defaultConfig {
        applicationId = "pro.progr.saveanowl"
        minSdk = 26
        targetSdk = 36
        versionCode = 10
        versionName = "2.4"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        vectorDrawables {
            useSupportLibrary = true
        }
        buildConfigField("String", "GOOGLE_WEB_CLIENT_ID", "\"${lp.getProperty("GOOGLE_WEB_CLIENT_ID", "")}\"")
        buildConfigField("String", "KEY_SERVICE_BASE_URL", "\"${lp.getProperty("KEY_SERVICE_BASE_URL", "")}\"")
        buildConfigField("String", "AUTH_API_BASE_URL", "\"${lp.getProperty("AUTH_API_BASE_URL", "")}\"")
        buildConfigField("String", "OWL_GAME_API_BASE_URL", "\"${lp.getProperty("OWL_GAME_API_BASE_URL", "")}\"")
        buildConfigField("String", "TODOS_API_BASE_URL", "\"${lp.getProperty("TODOS_API_BASE_URL", "")}\"")
    }
    signingConfigs {
        create("release") {
            storeFile = file(lp.getProperty("RELEASE_STORE_FILE") ?: "")
            storePassword = lp.getProperty("RELEASE_STORE_PASSWORD")
            keyAlias = lp.getProperty("RELEASE_KEY_ALIAS")
            keyPassword = lp.getProperty("RELEASE_KEY_PASSWORD")
        }
    }

    buildTypes {
        getByName("release") {
            isMinifyEnabled = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
            signingConfig = signingConfigs.getByName("release")
        }
        getByName("debug") {
            isMinifyEnabled = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }

    composeOptions {
        kotlinCompilerExtensionVersion = "1.5.15"
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions {
        jvmTarget = "17"
    }

    namespace = "pro.progr.saveanowl"
}

configurations.all {
    resolutionStrategy.dependencySubstitution {
        substitute(module("com.vk.id:tracking-tracer"))
            .using(module("com.vk.id:tracking-noop:2.5.1"))
    }
}

val tracerPluginToken = lp.getProperty("TRACER_PLUGIN_TOKEN")
val tracerAppToken = lp.getProperty("TRACER_APP_TOKEN")

tracer {
    create("defaultConfig") {
        pluginToken = tracerPluginToken
        appToken = tracerAppToken
        uploadMapping = true
    }
}

dependencies {
    implementation("androidx.core:core-ktx:1.17.0")
    implementation("androidx.appcompat:appcompat:1.7.1")
    implementation("com.google.android.material:material:1.13.0")
    implementation("androidx.constraintlayout:constraintlayout:2.2.1")
    testImplementation("junit:junit:4.13.2")
    androidTestImplementation("androidx.test.ext:junit:1.3.0")
    androidTestImplementation("androidx.test.espresso:espresso-core:3.7.0")

    implementation("androidx.compose.ui:ui:1.9.5")
    implementation("androidx.compose.ui:ui-tooling:1.9.5")
    implementation("androidx.compose.material:material:1.9.5")
    implementation("androidx.compose.material:material-icons-extended:1.7.8")
    implementation("androidx.compose.foundation:foundation:1.9.5")
    implementation("androidx.activity:activity-compose:1.12.0")
    implementation("com.google.accompanist:accompanist-insets:0.30.1")

    implementation("androidx.room:room-runtime:2.8.4")
    implementation("androidx.room:room-ktx:2.8.4")
    ksp("androidx.room:room-compiler:2.8.4")

    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-core:1.10.2")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.10.2")

    implementation("androidx.navigation:navigation-compose:2.9.6")
    implementation("com.google.code.gson:gson:2.13.2")
    implementation("androidx.work:work-runtime-ktx:2.11.0")

    implementation("com.google.dagger:dagger:2.57.2")
    ksp("com.google.dagger:dagger-compiler:2.57.2")

    implementation("com.squareup.retrofit2:retrofit:3.0.0")
    implementation("com.squareup.retrofit2:converter-gson:3.0.0")

    implementation("io.coil-kt:coil-compose:2.7.0")

    implementation("androidx.lifecycle:lifecycle-process:2.10.0")

    implementation("com.google.crypto.tink:tink-android:1.19.0")

    implementation(platform("com.squareup.okhttp3:okhttp-bom:5.3.2"))
    implementation("com.squareup.okhttp3:okhttp")
    implementation("com.squareup.okhttp3:logging-interceptor")

    implementation("com.vk.id:vkid:2.7.3")

    implementation("ru.ok.tracer:tracer-crash-report:1.6.0")
    implementation("pro.progr:diagnostics:0.1.0-alpha")

    // Uncomment if needed
    // implementation("com.google.dagger:dagger-android:2.48")
    // implementation("com.google.dagger:dagger-android-support:2.48")
    // ksp("com.google.dagger:dagger-android-processor:2.48")

    //мои библиотеки
    implementation("pro.progr:flow:2.0.1-alpha")
    implementation("pro.progr:owlgame:0.1.2-alpha")
    implementation("pro.progr:fallingdiamonds:1.0.6-alpha")
    implementation("pro.progr:diamond-api:4.0.0-alpha")
    implementation("pro.progr:auth-api:0.0.3-alpha")
    implementation("pro.progr:todos:0.1.3-alpha")
    implementation("pro.progr:diamondtimer:1.0.0-alpha")
    implementation("pro.progr:auth-vk:1.4.1-alpha")
    implementation("pro.progr:auth-google:0.1.0-alpha")
    implementation("pro.progr:auth-kit:0.1.1-alpha")
    implementation("pro.progr:personal-crypto:0.0.1-alpha")
}

