import java.util.Properties
import org.gradle.api.tasks.testing.Test

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.roborazzi)
}

// URL project Supabase dan kunci anon dibaca dari local.properties (tidak masuk git).
val lokal = Properties().apply {
    val berkas = rootProject.file("local.properties")
    if (berkas.exists()) berkas.inputStream().use { load(it) }
}

// Tanda tangan rilis (plan.md 8.1): keystore milik pemilik, TIDAK pernah masuk repo.
// Nilai dibaca dari variabel lingkungan, atau dari keystore.properties di akar repo
// (diabaikan git). Lihat docs/RILIS.md.
val tandaTangan = Properties().apply {
    val berkas = rootProject.file("keystore.properties")
    if (berkas.exists()) berkas.inputStream().use { load(it) }
}

fun nilaiTandaTangan(env: String, kunci: String): String? =
    System.getenv(env)?.takeIf { it.isNotBlank() } ?: tandaTangan.getProperty(kunci)?.takeIf { it.isNotBlank() }

val berkasKeystore = nilaiTandaTangan("PAKAR_KEYSTORE_FILE", "storeFile")
val keystoreSiap = berkasKeystore != null && rootProject.file(berkasKeystore).exists()

// Versi: diisi CI dari tag rilis (misalnya v1.2.3 → 1.2.3 dan kode 10203); di komputer
// pengembang memakai nilai bawaan di bawah.
val versiNama = System.getenv("PAKAR_VERSION_NAME")?.takeIf { it.isNotBlank() } ?: "1.0.0"
val versiKode = System.getenv("PAKAR_VERSION_CODE")?.toIntOrNull() ?: 1

fun String.sebagaiLiteral(): String = "\"" + replace("\\", "\\\\").replace("\"", "\\\"") + "\""

android {
    namespace = "id.snr.pakar"
    compileSdk = 36

    defaultConfig {
        applicationId = "id.snr.pakar"
        minSdk = 24
        targetSdk = 36
        versionCode = versiKode
        versionName = versiNama

        buildConfigField("String", "SUPABASE_URL", (System.getenv("PAKAR_SUPABASE_URL")?.takeIf { it.isNotBlank() } ?: lokal.getProperty("supabase.url", "")).sebagaiLiteral())
        buildConfigField("String", "SUPABASE_ANON_KEY", (System.getenv("PAKAR_SUPABASE_ANON_KEY")?.takeIf { it.isNotBlank() } ?: lokal.getProperty("supabase.anonKey", "")).sebagaiLiteral())
        // Web Client ID Google (revisi R4): nilai konfigurasi, tidak ditulis di repo.
        // Diisi lewat env PAKAR_GOOGLE_WEB_CLIENT_ID (CI) atau google.webClientId (local.properties).
        buildConfigField("String", "GOOGLE_WEB_CLIENT_ID", (System.getenv("PAKAR_GOOGLE_WEB_CLIENT_ID")?.takeIf { it.isNotBlank() } ?: lokal.getProperty("google.webClientId", "")).sebagaiLiteral())
    }

    signingConfigs {
        if (keystoreSiap) {
            create("release") {
                storeFile = rootProject.file(berkasKeystore!!)
                storePassword = nilaiTandaTangan("PAKAR_KEYSTORE_PASSWORD", "storePassword")
                keyAlias = nilaiTandaTangan("PAKAR_KEY_ALIAS", "keyAlias")
                keyPassword = nilaiTandaTangan("PAKAR_KEY_PASSWORD", "keyPassword")
            }
        }
    }

    buildTypes {
        release {
            // Tanpa keystore, build rilis tetap jalan tetapi menghasilkan APK tanpa tanda tangan
            // (app-release-unsigned.apk) yang tidak bisa dipasang; lihat docs/RILIS.md.
            if (keystoreSiap) signingConfig = signingConfigs.getByName("release")
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro",
            )
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }

    testOptions {
        unitTests {
            // Robolectric butuh resource Android untuk merender Compose (Roborazzi).
            isIncludeAndroidResources = true
        }
    }
}

kotlin {
    jvmToolchain(17)
}

dependencies {
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.material.icons.extended)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.navigation.compose)
    implementation(libs.androidx.datastore.preferences)
    implementation(libs.androidx.credentials)
    implementation(libs.androidx.credentials.play.services.auth)
    implementation(libs.googleid)
    implementation(libs.ktor.client.core)
    implementation(libs.ktor.client.okhttp)
    // Mesin HTTP OkHttp: mendukung PATCH di semua platform (HttpURLConnection di JVM tidak).
    implementation(libs.okhttp) {
        version { strictly(libs.versions.okhttp.get()) }
    }
    implementation(libs.ktor.client.content.negotiation)
    implementation(libs.ktor.serialization.kotlinx.json)
    implementation(libs.kotlinx.serialization.json)
    debugImplementation(libs.androidx.compose.ui.tooling)
    debugImplementation(libs.androidx.compose.ui.test.manifest)

    testImplementation(platform(libs.androidx.compose.bom))
    testImplementation(libs.junit)
    testImplementation(libs.ktor.client.mock)
    testImplementation(libs.robolectric)
    testImplementation(libs.roborazzi)
    testImplementation(libs.roborazzi.compose)
    testImplementation(libs.androidx.compose.ui.test.junit4)
}

// Robolectric mengunduh citra android-all dari Maven Central saat uji berjalan;
// unduhan itu berulang kali gagal di CI (MavenArtifactFetcher, HTTP 429/IO).
// Mirror resmi Maven Central milik Google dipakai agar unduhan stabil.
tasks.withType<Test>().configureEach {
    systemProperty("robolectric.dependency.repo.id", "maven-central-gcs-mirror")
    systemProperty(
        "robolectric.dependency.repo.url",
        "https://maven-central.storage-download.googleapis.com/maven2",
    )
}
