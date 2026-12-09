import com.google.gms.googleservices.GoogleServicesPlugin.MissingGoogleServicesStrategy

plugins {
  alias(libs.plugins.android.application)
  alias(libs.plugins.kotlin.compose)
  alias(libs.plugins.kotlin.serialization)
  alias(libs.plugins.kotlin.parcelize)
  alias(libs.plugins.google.devtools.ksp)
  alias(libs.plugins.secrets)
  alias(libs.plugins.google.services)
}

android {
  namespace = "com.deniscerri.ytdl"
  compileSdk { version = release(36) { minorApiLevel = 1 } }

  defaultConfig {
    applicationId = "com.aistudio.hytdlnis.krmxvp"
    minSdk = 26
    targetSdk = 36
    versionCode = 1090101
    versionName = "1.9.1.1"

    buildConfigField("String", "FLAVOR", "\"github\"")
    testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    vectorDrawables {
      useSupportLibrary = true
    }
  }

  // Do not remove or modify these signingConfigs. They are necessary for building, installing,
  // and updating Android apps in AI Studio.
  signingConfigs {
    create("release") {
      val keystorePath = System.getenv("KEYSTORE_PATH") ?: "${rootDir}/my-upload-key.jks"
      storeFile = file(keystorePath)
      storePassword = System.getenv("STORE_PASSWORD")
      keyAlias = "upload"
      keyPassword = System.getenv("KEY_PASSWORD")
    }
    create("debugConfig") {
      storeFile = file("${rootDir}/debug.keystore")
      storePassword = "android"
      keyAlias = "androiddebugkey"
      keyPassword = "android"
    }
  }

  buildTypes {
    release {
      isCrunchPngs = false
      isMinifyEnabled = false
      proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
      // Do not remove or modify this signingConfig assignment. It is necessary for Android apps in
      // AI Studio.
      signingConfig = signingConfigs.getByName("release")
    }
    debug {
      // Do not remove or modify this signingConfig assignment. It is necessary for Android apps in
      // AI Studio.
      signingConfig = signingConfigs.getByName("debugConfig")
    }
  }

  compileOptions {
    isCoreLibraryDesugaringEnabled = true
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
  }

  buildFeatures {
    viewBinding = true
    compose = true
    buildConfig = true
  }

  testOptions {
    unitTests {
      isIncludeAndroidResources = true
    }
  }

  dependenciesInfo {
    includeInApk = false
    includeInBundle = true
  }

  packaging {
    jniLibs {
      // Extract native executables (Python, FFmpeg, Aria2c, Bash, QuickJS) to nativeLibraryDir
      // for Android 10–17 W^X execution compatibility.
      useLegacyPackaging = true
      // Keep already-stripped Termux/patchelf native binaries intact to prevent PT_LOAD misalignment.
      keepDebugSymbols += "**/*.so"
    }
  }

  lint {
    disable += setOf("MissingTranslation", "RestrictedApi", "ExtraTranslation")
  }

  androidResources {
    generateLocaleConfig = true
  }
}

ksp {
  arg("room.schemaLocation", "$projectDir/schemas")
}

// Configure the Secrets Gradle Plugin to use .env and .env.example files
// to match the convention used in Web projects.
secrets {
  propertiesFileName = ".env"
  defaultPropertiesFileName = ".env.example"
  ignoreList.add("FIREBASE_APPCHECK_DEBUG_TOKEN")
}

googleServices { missingGoogleServicesStrategy = MissingGoogleServicesStrategy.WARN }

dependencies {
  implementation(fileTree(mapOf("dir" to "libs", "include" to listOf("*.jar"))))
  coreLibraryDesugaring("com.android.tools:desugar_jdk_libs_nio:2.1.5")

  // Native yt-dlp runtime packages (Bash, Python, FFmpeg, Aria2c)
  implementation("io.github.deniscerri:ytdlnis_packages.bash:1.0.0")
  implementation("io.github.deniscerri:ytdlnis_packages.python:3.14.10")
  implementation("io.github.deniscerri:ytdlnis_packages.ffmpeg:9.0.2")
  implementation("io.github.deniscerri:ytdlnis_packages.aria2c:3.1.0")

  // AndroidX & Material 3 UI
  implementation("androidx.appcompat:appcompat:1.7.1")
  implementation("androidx.constraintlayout:constraintlayout:2.2.1")
  implementation("com.google.android.material:material:1.14.0") {
    version {
      strictly("1.14.0")
    }
  }
  implementation("androidx.legacy:legacy-support-v4:1.0.0")
  implementation("androidx.recyclerview:recyclerview:1.4.0")
  implementation("androidx.preference:preference-ktx:1.2.1")
  implementation("androidx.navigation:navigation-fragment-ktx:2.9.6")
  implementation("androidx.navigation:navigation-ui-ktx:2.9.6")
  implementation("androidx.core:core-ktx:1.17.0")
  implementation("androidx.core:core-splashscreen:1.2.0")
  implementation("androidx.cardview:cardview:1.0.0")
  implementation("androidx.swiperefreshlayout:swiperefreshlayout:1.2.0")
  implementation("androidx.coordinatorlayout:coordinatorlayout:1.3.0")
  implementation("androidx.webkit:webkit:1.17.0")
  implementation("androidx.activity:activity-ktx:1.10.1")

  // Compose runtime & Material 3 (used by YTDLnis PoToken/Terminal/UI components)
  implementation("androidx.compose.ui:ui-android:1.10.1")
  implementation("androidx.compose.runtime:runtime:1.10.1")
  implementation("androidx.compose.material3:material3-android:1.4.0")

  // WorkManager, Room, Paging, Lifecycle
  implementation("androidx.work:work-runtime-ktx:2.11.0")
  implementation("androidx.room:room-runtime:2.8.4")
  implementation("androidx.room:room-ktx:2.8.4")
  implementation("androidx.room:room-paging:2.8.4")
  "ksp"("androidx.room:room-compiler:2.8.4")
  implementation("androidx.paging:paging-runtime-ktx:3.3.6")
  implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.10.0")
  implementation("androidx.lifecycle:lifecycle-livedata-ktx:2.10.0")

  // Coroutines, Serialization & Networking
  implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.10.2")
  implementation("org.jetbrains.kotlinx:kotlinx-coroutines-core:1.10.2")
  implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:1.9.0")
  implementation("com.google.code.gson:gson:2.13.2")
  implementation("com.squareup.okhttp3:okhttp:5.3.2")

  // Media playback (ExoPlayer / Media3 & ExoMedia)
  implementation("androidx.media3:media3-exoplayer:1.9.0")
  implementation("androidx.media3:media3-exoplayer-dash:1.9.0")
  implementation("androidx.media3:media3-exoplayer-hls:1.9.0")
  implementation("androidx.media3:media3-exoplayer-rtsp:1.9.0")
  implementation("androidx.media3:media3-ui:1.9.0")
  implementation("com.devbrackets.android:exomedia:5.2.0")

  // Images, Storage, Markdown, Extractors, Terminal & Shizuku
  implementation("com.squareup.picasso:picasso:2.71828")
  implementation("jp.wasabeef:picasso-transformations:2.4.0")
  implementation("com.facebook.shimmer:shimmer:0.5.0")
  implementation("io.reactivex.rxjava2:rxandroid:2.1.1")
  implementation("it.xabaras.android:recyclerview-swipedecorator:1.4")
  implementation("com.neoutils.highlight:highlight-view:2.3.0")
  implementation("com.anggrayudi:storage:1.5.5")
  implementation("me.zhanghai.android.fastscroll:library:1.3.0")
  implementation("com.google.accompanist:accompanist-webview:0.36.0")
  implementation("io.noties.markwon:core:4.6.2")
  implementation("com.github.teamnewpipe:newpipeextractor:v0.27.1")
  implementation("commons-io:commons-io:2.5")
  implementation("org.apache.commons:commons-compress:1.12")
  implementation("com.github.termux.termux-app:terminal-view:v0.118.3")
  implementation("com.github.termux.termux-app:termux-shared:v0.118.3")
  implementation("com.github.termux.termux-app:terminal-emulator:v0.118.3")
  implementation("dev.rikka.shizuku:api:13.1.5")
  implementation("dev.rikka.shizuku:provider:13.1.5")

  // Unit & Robolectric Tests
  testImplementation(libs.junit)
  testImplementation(libs.androidx.core)
  testImplementation(libs.androidx.junit)
  testImplementation(libs.kotlinx.coroutines.test)
  testImplementation(libs.robolectric)
  testImplementation("androidx.work:work-testing:2.11.0")
}
