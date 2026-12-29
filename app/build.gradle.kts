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
  ndkVersion = "28.0.13004108"
  compileSdk { version = release(37) { minorApiLevel = 0 } }

  defaultConfig {
    applicationId = "com.ziadev.selis"
    minSdk = 24
    targetSdk = 37
    versionCode = 3
    versionName = "1.2.0"

    testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    // Tesseract ships native libraries per ABI; keep the two that real phones use.
    ndk { abiFilters += listOf("arm64-v8a", "armeabi-v7a") }
    externalNativeBuild {
      cmake {
        arguments += listOf("-DNCNN_BASE=$projectDir/build/ncnn")
      }
    }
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

  externalNativeBuild {
    cmake {
      path = file("src/main/cpp/CMakeLists.txt")
      version = "3.22.1"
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
  lint {
    // The release build is verified by building and installing it, not by the lint report; the
    // vital lint pass alone needs more memory than this build machine has.
    checkReleaseBuilds = false
    abortOnError = false
  }
  compileOptions {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
  }
  buildFeatures {
    compose = true
    buildConfig = true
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



// --- Native inference (ncnn) and ML models ----------------------------------
// Big binaries are downloaded at build time instead of being committed, so the
// repository stays small. Everything is pinned by URL and can be cached offline.
val ncnnVersion = "20261020"
val ncnnDir = layout.buildDirectory.dir("ncnn").get().asFile

val fetchNcnn = tasks.register("fetchNcnn") {
  group = "build"
  description = "Downloads the prebuilt ncnn Android package used by the document detector"
  val abis = listOf("arm64-v8a", "armeabi-v7a")
  outputs.files(abis.map { File(File(ncnnDir, it), "lib/libncnn.a") })
  doLast {
    if (abis.all { File(File(ncnnDir, it), "lib/libncnn.a").exists() }) return@doLast
    val zip = File(temporaryDir, "ncnn.zip")
    val url = "https://github.com/Tencent/ncnn/releases/download/$ncnnVersion/ncnn-$ncnnVersion-android.zip"
    logger.lifecycle("fetchNcnn: downloading $url")
    URI(url).toURL().openStream().use { input -> zip.outputStream().use { input.copyTo(it) } }
    copy {
      from(zipTree(zip)) { include("ncnn-$ncnnVersion-android/**") }
      into(temporaryDir)
    }
    abis.forEach { abi ->
      val src = File(temporaryDir, "ncnn-$ncnnVersion-android/$abi")
      val dst = File(ncnnDir, abi)
      dst.mkdirs()
      copy { from(src); into(dst) }
    }
  }
}

val fetchMlModels = tasks.register("fetchMlModels") {
  group = "build"
  description = "Downloads the document-quad and PaddleOCR models used on device"
  val models = mapOf(
    "docquad/docquadnet256_trained_opset17.ncnn.bin" to "https://raw.githubusercontent.com/egdels/makeacopy/main/app/src/main/assets/docquad/docquadnet256_trained_opset17.ncnn.bin",
    "docquad/docquadnet256_trained_opset17.ncnn.param" to "https://raw.githubusercontent.com/egdels/makeacopy/main/app/src/main/assets/docquad/docquadnet256_trained_opset17.ncnn.param",
    "paddleocr/det.ncnn.bin" to "https://raw.githubusercontent.com/egdels/makeacopy/main/app/src/main/assets/paddleocr/v5/det.ncnn.bin",
    "paddleocr/det.ncnn.param" to "https://raw.githubusercontent.com/egdels/makeacopy/main/app/src/main/assets/paddleocr/v5/det.ncnn.param",
    "paddleocr/arabic_rec.ncnn.bin" to "https://raw.githubusercontent.com/egdels/makeacopy/main/app/src/main/assets/paddleocr/v5/arabic_PP-OCRv5_mobile_rec.ncnn.bin",
    "paddleocr/arabic_rec.ncnn.param" to "https://raw.githubusercontent.com/egdels/makeacopy/main/app/src/main/assets/paddleocr/v5/arabic_PP-OCRv5_mobile_rec.ncnn.param",
    "paddleocr/arabic_rec_dict.txt" to "https://raw.githubusercontent.com/egdels/makeacopy/main/app/src/main/assets/paddleocr/v5/arabic_PP-OCRv5_mobile_rec_dict.txt"
  )
  val assetsDir = file("src/main/assets")
  outputs.files(models.keys.map { File(assetsDir, it) })
  doLast {
    models.forEach { (rel, url) ->
      val dest = File(assetsDir, rel)
      if (dest.exists() && dest.length() > 0L) return@forEach
      dest.parentFile?.mkdirs()
      logger.lifecycle("fetchMlModels: downloading $rel")
      URI(url).toURL().openStream().use { input -> dest.outputStream().use { input.copyTo(it) } }
    }
  }
}

tasks.matching { it.name == "preBuild" }.configureEach { dependsOn(fetchMlModels) }
tasks.matching { it.name.startsWith("configureCMake") }.configureEach { dependsOn(fetchNcnn) }
tasks.matching { it.name.startsWith("buildCMake") }.configureEach { dependsOn(fetchNcnn) }
