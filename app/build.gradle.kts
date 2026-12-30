plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
}

android {
    namespace = "io.github.masaene.dividend"
    compileSdk = 36

    defaultConfig {
        applicationId = "io.github.masaene.dividend"
        minSdk = 26
        targetSdk = 36
        versionCode = 1
        versionName = "0.1.0"
    }

    // 固定の署名鍵。環境変数がなければ、その環境のデバッグ鍵で署名する。
    val keystorePath = System.getenv("SIGNING_KEYSTORE_FILE")
    if (!keystorePath.isNullOrEmpty()) {
        val password = System.getenv("SIGNING_STORE_PASSWORD")
        signingConfigs.getByName("debug") {
            storeFile = file(keystorePath)
            storeType = "PKCS12"
            storePassword = password
            keyAlias = "haitou-memo"
            keyPassword = password
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    buildFeatures {
        compose = true
    }

    testOptions {
        unitTests.isIncludeAndroidResources = true
    }
}

kotlin {
    compilerOptions {
        jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17)
    }
}

dependencies {
    implementation(platform(libs.compose.bom))
    implementation(libs.compose.ui)
    implementation(libs.compose.material3)
    implementation(libs.activity.compose)
    implementation(libs.lifecycle.viewmodel.compose)
    implementation(libs.lifecycle.runtime.compose)
    implementation(libs.work.runtime)

    testImplementation(libs.junit)
    testImplementation(libs.robolectric)
    testImplementation(libs.androidx.test.core)
    testImplementation(platform(libs.compose.bom))
    testImplementation(libs.compose.ui.test)
    debugImplementation(libs.compose.ui.test.manifest)
}
