import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import org.jetbrains.kotlin.gradle.dsl.KotlinVersion

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.androidx.baselineprofile)
    alias(libs.plugins.compose.compiler)
    alias(libs.plugins.ktfmt)
}

ktfmt { kotlinLangStyle() }

android {
    namespace = "com.theoplayer.android.ui.demo"
    compileSdk = libs.versions.android.compileSdk.get().toInt()

    defaultConfig {
        applicationId = "com.theoplayer.android.ui.demo"
        minSdk = libs.versions.android.app.minSdk.get().toInt()
        targetSdk = libs.versions.android.targetSdk.get().toInt()
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        vectorDrawables { useSupportLibrary = true }
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro",
            )
        }
        // Build type that uses the latest android-ui from Maven
        register("maven") {
            initWith(getByName("debug"))
            matchingFallbacks += listOf("debug")
        }
    }

    flavorDimensions += "player"
    productFlavors {
        create("latestPlayer") {
            // Use the latest supported THEOplayer version
            dimension = "player"
        }
        create("minPlayer") {
            // Use the minimum supported THEOplayer version
            dimension = "player"
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_1_8
        targetCompatibility = JavaVersion.VERSION_1_8

        // Required by Google IMA SDK v3.37.0+
        isCoreLibraryDesugaringEnabled = true
    }
    buildFeatures { compose = true }
    packaging { resources { excludes += "/META-INF/{AL2.0,LGPL2.1}" } }
}

baselineProfile {
    // Regeneration requires a connected device and is deliberately opt-in.
    automaticGenerationDuringBuild = false
    variants { create("latestPlayerRelease") { from(project(":benchmark")) } }
}

androidComponents {
    // TODO Re-enable once android-ui-tv is published to Maven
    beforeVariants(selector().withBuildType("maven")) { variantBuilder ->
        variantBuilder.enable = false
    }
}

kotlin {
    compilerOptions {
        apiVersion = KotlinVersion.KOTLIN_2_0
        jvmTarget = JvmTarget.JVM_1_8
    }
}

dependencies {
    val mavenImplementation = configurations.getByName("mavenImplementation")
    val latestPlayerImplementation = configurations.getByName("latestPlayerImplementation")
    val minPlayerImplementation = configurations.getByName("minPlayerImplementation")

    coreLibraryDesugaring(libs.androidTools.desugarJdkLibs)

    implementation(platform(libs.androidx.compose.bom))

    implementation(libs.androidx.ktx)
    implementation(libs.androidx.lifecycle.compose)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.appcompat)
    implementation(libs.androidx.core)
    implementation(libs.androidx.core.pip)
    implementation(libs.androidx.compose.ui.ui)
    implementation(libs.androidx.compose.ui.toolingPreview)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.material.iconsExtended)
    implementation(libs.androidx.mediarouter)
    implementation(libs.androidx.profileinstaller)
    implementation(libs.playServices.castFramework)
    testImplementation(libs.junit4)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso)
    androidTestImplementation(libs.androidx.compose.ui.testJunit4)
    debugImplementation(libs.androidx.compose.ui.tooling)
    debugImplementation(libs.androidx.compose.ui.testManifest)

    debugImplementation(project(":ui"))
    releaseImplementation(project(":ui"))
    debugImplementation(project(":ui-tv"))
    releaseImplementation(project(":ui-tv"))
    debugImplementation(libs.androidx.tv.material)
    releaseImplementation(libs.androidx.tv.material)
    mavenImplementation("com.theoplayer.android-ui:android-ui:1.+")

    latestPlayerImplementation(libs.theoplayer)
    latestPlayerImplementation(libs.theoplayer.ads.ima)
    latestPlayerImplementation(libs.theoplayer.cast)

    minPlayerImplementation(libs.theoplayer.min)
    minPlayerImplementation(libs.theoplayer.min.ads.ima)
    minPlayerImplementation(libs.theoplayer.min.cast)
}
