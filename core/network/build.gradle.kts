import java.util.Properties
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.android.library)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.ksp)
    alias(libs.plugins.hilt)
}

val localProperties = Properties().apply {
    val file = rootProject.file("local.properties")
    if (file.exists()) {
        file.inputStream().use { load(it) }
    }
}

android {
    namespace = "com.bruthi.aleworld.meusgastos.core.network"
    compileSdk = 36

    defaultConfig {
        minSdk = 26

        val appsScriptExecUrl = localProperties.getProperty("APPS_SCRIPT_EXEC_URL") ?: ""
        buildConfigField("String", "APPS_SCRIPT_EXEC_URL", "\"$appsScriptExecUrl\"")

        val appsScriptSharedSecret = localProperties.getProperty("APPS_SCRIPT_SHARED_SECRET") ?: ""
        buildConfigField("String", "APPS_SCRIPT_SHARED_SECRET", "\"$appsScriptSharedSecret\"")
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    buildFeatures {
        buildConfig = true
    }
}

kotlin {
    compilerOptions {
        jvmTarget.set(JvmTarget.JVM_17)
    }
}

dependencies {
    api(libs.retrofit.core)
    implementation(libs.retrofit.converter.gson)
    implementation(libs.okhttp.core)
    implementation(libs.okhttp.logging.interceptor)
    implementation(libs.gson)

    implementation(libs.hilt.android)
    ksp(libs.hilt.compiler)
}
