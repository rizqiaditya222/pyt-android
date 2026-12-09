import java.util.Properties
import javax.inject.Inject

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.ksp)
    alias(libs.plugins.hilt)
}

val API_URL_BAWAAN = "https://43-157-223-94.sslip.io/"

fun propertiLokal(nama: String): String? {
    val berkas = rootProject.file("local.properties")
    if (!berkas.exists()) return null
    return Properties().apply { berkas.inputStream().use { load(it) } }.getProperty(nama)?.trim()?.ifEmpty { null }
}

android {
    namespace = "com.pyt.app"
    // Compose 1.13 (BOM 2026.11.01) mensyaratkan compileSdk >= 37.1. targetSdk tetap 36 (CLAUDE.md).
    compileSdk {
        version = release(37) { minorApiLevel = 2 }
    }

    defaultConfig {
        applicationId = "com.pyt.app"
        minSdk = 24
        targetSdk = 36
        versionCode = 1
        versionName = "0.1.0"

        // Alamat API (docs/06). Bawaan: pyt-server lewat HTTPS. Untuk backend di laptop, isi
        // `pyt.apiUrl=http://127.0.0.1:3000/` di local.properties lalu `adb reverse tcp:3000 tcp:3000`.
        buildConfigField("String", "API_URL", "\"${propertiLokal("pyt.apiUrl") ?: API_URL_BAWAAN}\"")
        // Web Client ID Google (bukan rahasia). Kosong = tombol Google menampilkan "belum tersedia".
        buildConfigField("String", "GOOGLE_WEB_CLIENT_ID", "\"${propertiLokal("pyt.googleWebClientId").orEmpty()}\"")
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            // Belum ada keystore rilis: ditandatangani kunci debug agar APK bisa dipasang untuk pengujian.
            signingConfig = signingConfigs.getByName("debug")
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
        }
    }

    compileOptions {
        // java.time (tanggal hari untuk streak dan target harian, M11) di API 24-25.
        isCoreLibraryDesugaringEnabled = true
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }

    lint {
        // Bahasa Indonesia tidak punya bentuk jamak, jadi saran plurals tidak berlaku.
        disable += "PluralsCandidate"
    }

    testOptions {
        unitTests.isIncludeAndroidResources = true
        // android.util.Log di ViewModel tidak meledak di test JVM.
        unitTests.isReturnDefaultValues = true
    }
}

// Data level yang dibundel ke APK (mode luring dan pengembangan awal, docs/02).
// Disalin dari data/ saat build, jangan disalin manual (docs/07 M0).
// 20 level, 5 per bab (perluasan 2026-12-06).
val levelTerbundel = (1..20).map { "L" + it.toString().padStart(2, '0') }
val folderData = rootProject.layout.projectDirectory.dir("../data")

abstract class SalinLevelTask : DefaultTask() {
    @get:InputFiles
    @get:PathSensitive(PathSensitivity.NAME_ONLY)
    abstract val sumber: ConfigurableFileCollection

    /** Kartu Kamus (berkas JSON di data/kamus, M12), ke assets/kamus. */
    @get:InputFiles
    @get:PathSensitive(PathSensitivity.NAME_ONLY)
    abstract val kamus: ConfigurableFileCollection

    @get:OutputDirectory
    abstract val keluaran: DirectoryProperty

    @get:Inject
    abstract val fs: FileSystemOperations

    @TaskAction
    fun salin() {
        fs.sync {
            from(sumber)
            into(keluaran.dir("levels"))
        }
        fs.sync {
            from(kamus)
            into(keluaran.dir("kamus"))
        }
    }
}

val salinLevel = tasks.register<SalinLevelTask>("salinLevel") {
    group = "pyt"
    description = "Menyalin data/spec dan data/generated level terbundel ke assets/levels, dan data/kamus ke assets/kamus."
    levelTerbundel.forEach { id ->
        sumber.from(folderData.file("spec/$id.json"))
        sumber.from(folderData.file("generated/$id.jejak.json"))
        // Varian soal (tools/varian_soal) hanya ada untuk level bertemplat.
        sumber.from(folderData.dir("generated").asFileTree.matching { include("$id.varian.json") })
    }
    kamus.from(folderData.dir("kamus").asFileTree.matching { include("*.json") })
}

androidComponents {
    onVariants { variant ->
        variant.sources.assets?.addGeneratedSourceDirectory(salinLevel, SalinLevelTask::keluaran)
    }
}

tasks.withType<Test>().configureEach {
    dependsOn(salinLevel)
    systemProperty("pyt.levelAssetDir", salinLevel.flatMap { it.keluaran.dir("levels") }.get().asFile.absolutePath)
    systemProperty("pyt.kamusAssetDir", salinLevel.flatMap { it.keluaran.dir("kamus") }.get().asFile.absolutePath)
    systemProperty("pyt.dataDir", folderData.asFile.absolutePath)
    systemProperty("pyt.levelTerbundel", levelTerbundel.joinToString(","))
    // Tangkapan layar Compose (Roborazzi) untuk dibandingkan dengan design/screens.
    systemProperty("roborazzi.test.record", "true")
    systemProperty("roborazzi.record.filePathStrategy", "relativePathFromRoborazziContextOutputDirectory")
    // Robolectric mengunduh android-all ke ~/.m2. Bila PYT_TEST_HOME diset, unduhan diarahkan ke sana
    // (dipakai di laptop pengembang karena drive C: penuh).
    System.getenv("PYT_TEST_HOME")?.let {
        systemProperty("user.home", it)
        systemProperty("java.io.tmpdir", "$it/tmp")
    }
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.navigation.compose)

    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material3)
    debugImplementation(libs.androidx.compose.ui.tooling)

    implementation(libs.hilt.android)
    ksp(libs.hilt.compiler)
    implementation(libs.androidx.hilt.navigation.compose)

    implementation(libs.kotlinx.serialization.json)
    implementation(libs.kotlinx.coroutines.core)
    implementation(libs.kotlinx.coroutines.android)

    implementation(libs.rive.android)

    implementation(libs.retrofit)
    implementation(libs.retrofit.kotlinx.serialization)
    implementation(libs.okhttp)
    coreLibraryDesugaring(libs.desugar.jdk.libs)
    implementation(libs.androidx.room.runtime)
    implementation(libs.androidx.room.ktx)
    ksp(libs.androidx.room.compiler)
    implementation(libs.androidx.datastore.preferences)
    implementation(libs.androidx.work.runtime)
    implementation(libs.androidx.hilt.work)
    ksp(libs.androidx.hilt.compiler)
    implementation(libs.androidx.credentials)
    implementation(libs.androidx.credentials.play.services)
    implementation(libs.googleid)

    testImplementation(libs.junit)
    testImplementation(libs.kotlinx.serialization.json)
    testImplementation(libs.kotlinx.coroutines.test)
    testImplementation(libs.robolectric)
    testImplementation(libs.roborazzi)
    testImplementation(libs.okhttp.mockwebserver)
    testImplementation(libs.androidx.work.testing)
    testImplementation(libs.roborazzi.compose)
    testImplementation(platform(libs.androidx.compose.bom))
    testImplementation(libs.androidx.compose.ui.test.junit4)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
}

ksp {
    // Skema Room disimpan di repo agar migrasi versi berikutnya bisa diuji.
    arg("room.schemaLocation", "$projectDir/schemas")
}
