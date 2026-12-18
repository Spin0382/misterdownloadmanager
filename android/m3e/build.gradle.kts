import java.net.URI
import java.security.MessageDigest

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.plugin.compose")
}

// Google Sans Flex (OFL 1.1), the one variable font every voice uses (Material 3 Expressive's
// default). Not kept in the tree as a binary: fetched from google/fonts and checked against the
// SHA-256 of the file it publishes, into a generated res folder.
val googleSansFlexUrl =
    "https://raw.githubusercontent.com/google/fonts/main/ofl/googlesansflex/" +
        "GoogleSansFlex%5BROND%2Copsz%2Cslnt%2Cwdth%2Cwght%5D.ttf"
val googleSansFlexSha256 = "a9ac770798857d5e8ac593ced42b22e40a7c08cec98319f92b0eccc2783a77ba"
val fetchGoogleSansFlex by tasks.registering {
    description = "Fetches Google Sans Flex into the generated font resources"
    val outputDir = layout.buildDirectory.dir("generated/fontRes/font")
    outputs.dir(outputDir)
    doLast {
        val file = outputDir.get().file("google_sans_flex.ttf").asFile
        fun sha256(bytes: ByteArray): String =
            MessageDigest.getInstance("SHA-256")
                .digest(bytes)
                .joinToString("") { "%02x".format(it) }
        if (file.isFile && sha256(file.readBytes()) == googleSansFlexSha256) return@doLast
        file.parentFile.mkdirs()
        URI(googleSansFlexUrl).toURL().openStream().use { input ->
            file.outputStream().use { output -> input.copyTo(output) }
        }
        val got = sha256(file.readBytes())
        check(got == googleSansFlexSha256) {
            "google_sans_flex.ttf: SHA-256 $got, not the pinned $googleSansFlexSha256"
        }
    }
}
tasks.named("preBuild") { dependsOn(fetchGoogleSansFlex) }

android {
    namespace = "com.misterdownloadmanager.android.m3e"
    // Material 3 1.5.0 (Compose BOM 2026.11.01) requires compileSdk 37.1.
    compileSdk = 37
    compileSdkMinor = 1

    defaultConfig {
        applicationId = "com.misterdownloadmanager.android.m3e"
        minSdk = 26
        targetSdk = 36
        versionCode = 1
        versionName = "0.6.0-m3e"
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    buildFeatures {
        compose = true
    }

    sourceSets {
        getByName("main") {
            // Google Sans Flex, fetched by fetchGoogleSansFlex above.
            res.srcDir(layout.buildDirectory.dir("generated/fontRes").get().asFile)
            // The licence texts the module's APK carries (Google Sans Flex, Apache-2.0).
            assets.srcDir(rootProject.file("licenses"))
        }
    }

    testOptions {
        // Renders every @PreviewTest in src/screenshotTest with Layoutlib on the JVM; no
        // emulator, no native library (`.github/workflows/m3e.yml`).
        screenshotTests.create("screenshotTest") {
            engineVersion = "0.0.1-alpha16"
            targetVariants.add("debug")

            dependencies {
                implementation("androidx.compose.ui:ui-tooling")
                implementation("androidx.compose.ui:ui-tooling-preview")
                implementation("com.android.tools.screenshot:screenshot-validation-api:0.0.1-alpha16")
            }
        }
    }
}

dependencies {
    implementation(platform("androidx.compose:compose-bom:2026.11.01"))
    implementation("androidx.activity:activity-compose:1.13.0")
    implementation("androidx.core:core-ktx:1.17.0")
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.foundation:foundation")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.ui:ui-tooling-preview")
    debugImplementation("androidx.compose.ui:ui-tooling")
}
