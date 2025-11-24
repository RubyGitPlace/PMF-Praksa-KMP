import org.jetbrains.compose.desktop.application.dsl.TargetFormat
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.kotlinMultiplatform)
    alias(libs.plugins.androidApplication)
    alias(libs.plugins.composeMultiplatform)
    alias(libs.plugins.composeCompiler)
    alias(libs.plugins.composeHotReload)
    alias(libs.plugins.kotlinSerializationPlugin)
}

// Force consistent AndroidX versions to avoid NoSuchMethodError
configurations.all {
    resolutionStrategy {
        // Force core versions for both Android and JVM
        force("androidx.core:core:1.15.0")
        force("androidx.core:core-ktx:1.15.0")
        
        // Force lifecycle versions for Android only (JVM uses JetBrains versions)
        if (name.contains("Android", ignoreCase = true)) {
            force("androidx.lifecycle:lifecycle-runtime:2.8.3")
            force("androidx.lifecycle:lifecycle-common:2.8.3")
            force("androidx.lifecycle:lifecycle-viewmodel:2.8.3")
            force("androidx.savedstate:savedstate:1.3.1")
        }
    }
}

kotlin {
    androidTarget {
        compilerOptions {
            jvmTarget.set(JvmTarget.JVM_11)
        }
    }
    
    jvm()
    
    sourceSets {
        androidMain.dependencies {
            implementation(compose.preview)
            implementation(libs.androidx.activity.compose)
            implementation(libs.coil.compose)
            implementation(libs.coil.network.ktor2)
            implementation(libs.coil.network.ktor3)
            implementation(libs.coil.mp)
            implementation("io.ktor:ktor-client-android:${libs.versions.ktor.get()}")
            implementation(libs.slf4j.simple)
//            implementation(libs.coil.compose.mpp)
        }
        commonMain.dependencies {
            implementation(compose.runtime)
            implementation(compose.foundation)
            implementation(compose.material3)
            implementation(compose.materialIconsExtended)
            implementation(compose.ui)
            implementation(compose.components.resources)
            implementation(compose.components.uiToolingPreview)
            implementation(libs.androidx.lifecycle.viewmodelCompose)
            implementation(libs.androidx.lifecycle.runtimeCompose)
            // Removed navigation-compose due to desktop compatibility issues
            // Using simple state-based navigation instead
            // implementation(libs.jetbrains.compose.navigation)
            implementation(libs.coil.mp)
            implementation(libs.coil.compose)
            implementation(libs.coil.network.ktor3)
            implementation(libs.kotlinx.coroutines.core)
            implementation(libs.kotlinx.serialization.json)
            implementation(libs.bundles.ktor)
        }
        commonTest.dependencies {
            implementation(libs.kotlin.test)
        }
        jvmMain.dependencies {
            implementation(compose.desktop.currentOs)
            implementation(libs.kotlinx.coroutinesSwing)
            implementation("io.ktor:ktor-client-cio:${libs.versions.ktor.get()}")
            implementation(libs.slf4j.simple)
            implementation(libs.coil.network.ktor3)
            // Ensure core-bundle is available for navigation on desktop
            implementation("org.jetbrains.androidx.core:core-bundle:1.0.1")
        }
    }
}

android {
    namespace = "rs.digitaz.project.mbs.application"
    compileSdk = libs.versions.android.compileSdk.get().toInt()

    defaultConfig {
        applicationId = "rs.digitaz.project.mbs.application"
        minSdk = libs.versions.android.minSdk.get().toInt()
        targetSdk = libs.versions.android.targetSdk.get().toInt()
        versionCode = 1
        versionName = "1.0"
    }
    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }
    buildTypes {
        getByName("release") {
            isMinifyEnabled = false
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
}

dependencies {
    debugImplementation(compose.uiTooling)
}

compose.desktop {
    application {
        mainClass = "rs.digitaz.project.mbs.application.MainKt"
        
        // Suppress canberra-gtk-module warning on Linux
        jvmArgs += listOf(
            "-Djdk.gtk.version=3",
            "-Djava.awt.headless=false"
        )

        nativeDistributions {
            targetFormats(TargetFormat.Dmg, TargetFormat.Msi, TargetFormat.Deb)
            packageName = "rs.digitaz.project.mbs.application"
            packageVersion = "1.0.0"
        }
    }
}
