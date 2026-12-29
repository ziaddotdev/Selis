import java.io.File
import java.net.URI
import java.util.Properties

plugins {
  alias(libs.plugins.android.application)
  alias(libs.plugins.kotlin.compose)
  alias(libs.plugins.kotlin.serialization)
  alias(libs.plugins.google.devtools.ksp)
}

android {
  namespace = "com.ziadev.selis"
  compileSdk { version = release(37) { minorApiLevel = 0 } }

  defaultConfig {
    applicationId = "com.ziadev.selis"
    minSdk = 24
    targetSdk = 37
    versionCode = 2
    versionName = "1.1.0"

    testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    // Tesseract ships native libraries per ABI; keep the two that real phones use.
    ndk { abiFilters += listOf("arm64-v8a", "armeabi-v7a") }
    vectorDrawables { useSupportLibrary = true }
  }

  // Release signing is read from env vars (KEYSTORE_PATH/STORE_PASSWORD/KEY_ALIAS/KEY_PASSWORD)
  // or a local keystore.properties file. The keystore itself is never committed.
  signingConfigs {
    create("release") {
      val props = Properties().apply {
        val f = rootProject.file("keystore.properties")
        if (f.exists()) f.inputStream().use { load(it) }
      }
      val ksFile = file(
        System.getenv("KEYSTORE_PATH")
          ?: props.getProperty("storeFile")
          ?: "${rootDir}/keystore/selis-release.jks"
      )
      if (ksFile.exists()) {
        storeFile = ksFile
        storePassword = System.getenv("STORE_PASSWORD") ?: props.getProperty("storePassword")
        keyAlias = System.getenv("KEY_ALIAS") ?: props.getProperty("keyAlias") ?: "selis"
        keyPassword = System.getenv("KEY_PASSWORD") ?: props.getProperty("keyPassword")
      }
    }
  }

  buildTypes {
    release {
      isCrunchPngs = false
      // R8 is left off: minification could not be verified on a device from this build
      // environment, and a crash-on-launch release is worse than a larger APK.
      isMinifyEnabled = false
      proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
      signingConfigs.getByName("release").takeIf { it.storeFile != null }?.let { signingConfig = it }
    }
    debug {
      applicationIdSuffix = ".debug"
    }
  }
  compileOptions {
    sourceCompatibility = JavaVersion.VERSION_11
    targetCompatibility = JavaVersion.VERSION_11
  }
  buildFeatures {
    compose = true
    buildConfig = true
  }
  androidResources {
    // Keep the Tesseract models stored uncompressed: reading them by AssetFileDescriptor lets the
    // app verify sizes without unpacking, and it avoids re-copying 12 MB on every recognition.
    noCompress += "traineddata"
  }
  packaging {
    resources {
      excludes += setOf("/META-INF/{AL2.0,LGPL2.1}", "META-INF/DEPENDENCIES")
    }
  }
  testOptions { unitTests { isIncludeAndroidResources = true } }
  dependenciesInfo {
    includeInApk = false
    includeInBundle = true
  }
}

ksp {
  arg("room.schemaLocation", "$projectDir/schemas")
}

// Offline-only dependencies for Selis. Unused network/Firebase/Retrofit deps are commented out
// to guarantee zero INTERNET permission and minimal APK footprint.
dependencies {
  implementation(platform(libs.androidx.compose.bom))
  // implementation(platform(libs.firebase.bom))
  // implementation(libs.accompanist.permissions)
  implementation(libs.androidx.activity.compose)
  implementation(libs.androidx.camera.camera2)
  implementation(libs.androidx.camera.core)
  implementation(libs.androidx.camera.lifecycle)
  implementation(libs.androidx.camera.view)
  implementation(libs.androidx.compose.material.icons.core)
  implementation(libs.androidx.compose.material.icons.extended)
  implementation(libs.androidx.compose.material3)
  implementation(libs.androidx.compose.ui)
  implementation(libs.androidx.compose.ui.graphics)
  implementation(libs.androidx.compose.ui.tooling.preview)
  implementation(libs.androidx.core.ktx)
  implementation(libs.androidx.datastore.preferences)
  implementation(libs.androidx.exifinterface)
  implementation(libs.androidx.lifecycle.runtime.compose)
  implementation(libs.androidx.lifecycle.runtime.ktx)
  implementation(libs.androidx.lifecycle.viewmodel.compose)
  implementation(libs.androidx.navigation.compose)
  implementation(libs.androidx.room.ktx)
  implementation(libs.androidx.room.runtime)
  implementation(libs.androidx.work.runtime.ktx)
  implementation(libs.coil.compose)
  // implementation(libs.converter.moshi)
  // implementation(libs.firebase.ai)
  // implementation(libs.firebase.firestore)
  // implementation(libs.firebase.auth)
  // implementation(libs.androidx.credentials)
  // implementation(libs.androidx.credentials.play.services)
  // implementation(libs.googleid)
  // implementation(libs.firebase.appcheck.recaptcha)
  // implementation(libs.firebase.appcheck.debug)
  implementation(libs.kotlinx.coroutines.android)
  implementation(libs.kotlinx.coroutines.core)
  implementation(libs.kotlinx.serialization.json)
  // implementation(libs.logging.interceptor)
  // implementation(libs.moshi.kotlin)
  // implementation(libs.okhttp)
  implementation(libs.pdfbox.android)
  implementation(libs.tesseract4android)
  // implementation(libs.play.services.location)
  // implementation(libs.retrofit)
  testImplementation(libs.androidx.compose.ui.test.junit4)
  testImplementation(libs.androidx.core)
  testImplementation(libs.androidx.junit)
  testImplementation(libs.junit)
  testImplementation(libs.kotlinx.coroutines.test)
  testImplementation(libs.robolectric)
  androidTestImplementation(platform(libs.androidx.compose.bom))
  androidTestImplementation(libs.androidx.compose.ui.test.junit4)
  androidTestImplementation(libs.androidx.espresso.core)
  androidTestImplementation(libs.androidx.junit)
  androidTestImplementation(libs.androidx.runner)
  debugImplementation(libs.androidx.compose.ui.test.manifest)
  debugImplementation(libs.androidx.compose.ui.tooling)
  "ksp"(libs.androidx.room.compiler)
  // "ksp"(libs.moshi.kotlin.codegen)
}

// --- Bundled OCR language data ---------------------------------------------
// One place to change the OCR models. "best" = higher accuracy, "fast" = smaller and quicker.
// "standard" is also valid; see https://github.com/tesseract-ocr/tessdata_best and _fast.
val tessdataModels = mapOf(
  "ara" to "best",
  "eng" to "fast"
)
val tessdataDir = file("src/main/assets/tessdata")

val fetchTessdata = tasks.register("fetchTessdata") {
  group = "build"
  description = "Downloads the Tesseract language models declared in tessdataModels"
  outputs.files(tessdataModels.keys.map { File(tessdataDir, "$it.traineddata") })
  doLast {
    tessdataDir.mkdirs()
    tessdataModels.forEach { (lang, variant) ->
      val dest = File(tessdataDir, "$lang.traineddata")
      if (dest.exists() && dest.length() > 0L) return@forEach
      val url = "https://raw.githubusercontent.com/tesseract-ocr/tessdata_$variant/main/$lang.traineddata"
      logger.lifecycle("fetchTessdata: downloading $url")
      URI(url).toURL().openStream().use { input -> dest.outputStream().use { input.copyTo(it) } }
    }
  }
}

tasks.matching { it.name == "preBuild" }.configureEach { dependsOn(fetchTessdata) }
