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
        versionCode = 3
        versionName = "0.1.2"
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
    lint {
        checkReleaseBuilds = false
        abortOnError = false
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
configurations.all {
    // glasmio-glass/ui declare the optional symbol pack; the app renders its own SF Symbol
    // vectors, so the module (and its 72 MB of .sfc assets) is excluded on purpose.
    exclude(group = "io.github.neoruaa.glasmio", module = "glasmio-icons")
}

dependencies {
    implementation("io.github.neoruaa.glasmio:glasmio-ui:0.1.6")
    implementation("androidx.activity:activity-compose:1.13.0")
    testImplementation("junit:junit:4.13.2")
    testImplementation("org.robolectric:robolectric:4.16")
    testImplementation("androidx.compose.ui:ui-test-junit4")
    testImplementation("io.github.takahirom.roborazzi:roborazzi:1.81.0")
    testImplementation("io.github.takahirom.roborazzi:roborazzi-compose:1.81.0")
    debugImplementation("androidx.compose.ui:ui-test-manifest")
}

tasks.withType<Test>().configureEach { systemProperty("roborazzi.test.record", "true") }
