import java.util.Base64
import java.io.File

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.plugin.compose")
}
val keystoreFile: File? = run {
    val b64 = System.getenv("REDGET_KEYSTORE_B64")
    val path = System.getenv("REDGET_KEYSTORE_FILE")
    when {
        !b64.isNullOrBlank() -> File(layout.buildDirectory.asFile.get(), "release-keystore.jks").also { f ->
            f.parentFile.mkdirs()
            f.writeBytes(Base64.getDecoder().decode(b64))
        }
        !path.isNullOrBlank() -> File(path)
        else -> null
    }
}
val hasReleaseKey = keystoreFile != null && System.getenv("REDGET_KEYSTORE_PASSWORD") != null

android {
    namespace = "com.redget.app"
    compileSdk { version = release(37) { minorApiLevel = 1 } }
    defaultConfig {
        applicationId = "com.redget.app"
        minSdk = 31
        targetSdk = 37
        versionCode = 2
        versionName = "0.1.1"
        ndk { abiFilters += listOf("arm64-v8a") }
    }
    buildFeatures { compose = true }
    signingConfigs {
        if (hasReleaseKey) {
            create("release") {
                storeFile = keystoreFile
                storePassword = System.getenv("REDGET_KEYSTORE_PASSWORD")
                keyAlias = System.getenv("REDGET_KEY_ALIAS") ?: "redget"
                keyPassword = System.getenv("REDGET_KEY_PASSWORD") ?: System.getenv("REDGET_KEYSTORE_PASSWORD")
            }
        }
    }
    buildTypes {
        release {
            isMinifyEnabled = (findProperty("redget.minify") ?: "true").toString().toBoolean()
            isShrinkResources = (findProperty("redget.minify") ?: "true").toString().toBoolean()
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
            signingConfig = if (hasReleaseKey) signingConfigs.getByName("release") else signingConfigs.getByName("debug")
        }
    }
    testOptions { unitTests { isIncludeAndroidResources = true } }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_21
        targetCompatibility = JavaVersion.VERSION_21
    }
}
dependencies {
    implementation("io.github.neoruaa.glasmio:glasmio-ui:0.1.6")
    implementation("io.github.neoruaa.glasmio:glasmio-icons:0.1.6")
    implementation("androidx.activity:activity-compose:1.13.0")
    testImplementation("junit:junit:4.13.2")
    testImplementation("org.robolectric:robolectric:4.16")
    testImplementation("androidx.compose.ui:ui-test-junit4")
    testImplementation("io.github.takahirom.roborazzi:roborazzi:1.81.0")
    testImplementation("io.github.takahirom.roborazzi:roborazzi-compose:1.81.0")
    debugImplementation("androidx.compose.ui:ui-test-manifest")
}

tasks.withType<Test>().configureEach { systemProperty("roborazzi.test.record", "true") }
