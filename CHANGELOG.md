# Changelog — H-YTDLnis

All modifications made on top of upstream `deniscerri/ytdlnis` (v1.9.1.1, commit `8298259`):

## Branding, Identity & Licensing (GPL-3.0)
- Set independent app name `H-YTDLnis` in `app/src/main/res/values/strings.xml`, `app/src/main/AndroidManifest.xml`, `settings.gradle.kts`, and `metadata.json`.
- Assigned independent `applicationId = "com.aistudio.hytdlnis.krmxvp"` so H-YTDLnis installs independently and can coexist alongside YTDLnis.
- Replaced all launcher icons (`ic_launcher`, `ic_launcher_round`, adaptive foreground/background/monochrome, alternate icon variants, and notification foreground vectors) with original H-YTDLnis artwork.
- Pointed app release update checks (`UpdateUtil.RELEASES_URL`) to `https://api.github.com/repos/asydalwr/H-YTDLnis/releases`.
- Rebranded backup filenames (`H-YTDLnis_Backup_*`), foreground service notifications (`H-YTDLnis Terminal`, `H-YTDLnis BgUtils POT Provider`), and welcome/settings strings to `H-YTDLnis`.
- Preserved full GPL-3.0 `LICENSE` and all third-party license assets.

## Android 8 (API 26) – Android 17 Compatibility Fixes
- **SDK Configuration (`app/build.gradle.kts`)**:
  - Updated `minSdk = 26` (Android 8.0), `targetSdk = 36`, `compileSdk = 36.1` (latest stable SDK in build environment).
  - Upgraded Gradle/Kotlin build configuration to AGP `9.1.1`, Kotlin `2.4.21`, KSP `2.3.14`, Java 17 + `desugar_jdk_libs_nio:2.1.5`.
  - Preserved `packaging.jniLibs.useLegacyPackaging = true` and `keepDebugSymbols += "**/*.so"` for Android 10–17 W^X execution of bundled Python/FFmpeg/Aria2c/Bash binaries.
- **Edge-to-Edge Enforcement for Android 15 / 16 / 17 (`BaseActivity.kt`, `MainActivity.kt`, `themes.xml`, `values-night/themes.xml`)**:
  - Removed `android:windowOptOutEdgeToEdgeEnforcement` (deprecated/ignored starting in Android 16/17).
  - Fixed invalid dark theme attribute `android:windowLightStatusBar` (`@android:color/transparent` -> `false`).
  - Added `enableEdgeToEdge()` and `ViewCompat.setOnApplyWindowInsetsListener` system-bar + display-cutout inset handling in `BaseActivity`, while opting transparent bottom-sheet activities (`ShareActivity`, `ResumeActivity`, `TransparentActivity`) out so overlay sheets retain original appearance.
  - Guarded deprecated `window.navigationBarColor` for `SDK_INT < Build.VERSION_CODES.VANILLA_ICE_CREAM`.
- **Foreground Services & WorkManager (`AndroidManifest.xml`, `WorkManagerExtensions.kt`, `BgUtilsPoTokenGeneratorService.kt`, `TerminalSessionService.kt`, `BgUtilsPoTokenGeneratorUtil.kt`, `TerminalViewModel.kt`, 4 background workers)**:
  - Added Android 14–17 required `android.app.PROPERTY_SPECIAL_USE_FGS_SUBTYPE` manifest properties to `BgUtilsPoTokenGeneratorService` and `TerminalSessionService`.
  - Restricted `BgUtilsPoTokenGeneratorService` to `android:exported="false"`.
  - Added Android 15–17 `onTimeout(startId, fgsType)` handlers to `BgUtilsPoTokenGeneratorService` and `TerminalSessionService` and guarded `startForeground` / `startForegroundService` against `ForegroundServiceStartNotAllowedException` / `SecurityException`.
  - Fixed `BgUtilsPoTokenGeneratorUtil.stopServer` to use `stopService()` (safe from background on Android 8–17) instead of `startService()`, and added canonical path validation (Zip-Slip protection) during archive extraction.
  - Unified `MoveCacheFilesWorker`, `CleanUpLeftoverDownloads`, `ObserveSourceWorker`, and `UpdateMultipleDownloadsFormatsWorker` onto `createDataSyncForegroundInfo` / `setForegroundInfoSafely` (passes `FOREGROUND_SERVICE_TYPE_DATA_SYNC` on API 29+ and catches background FGS exceptions on Android 12–17).
- **Alarms & Boot Scheduling (`AlarmScheduler.kt`, `AndroidManifest.xml`)**:
  - Added missing `RECEIVE_BOOT_COMPLETED` and `REQUEST_INSTALL_PACKAGES` manifest permissions.
  - Explicitly set `android:exported="false"` on all 5 internal broadcast receivers.
  - Fixed `AlarmScheduler.canSchedule()` returning `false` on Android 8–11 (`SDK_INT < 31`).
  - Guarded `setExactAndAllowWhileIdle` on Android 12–17 with automatic fallback to `setAndAllowWhileIdle` when exact alarm permission is denied (preventing `SecurityException` crashes on Android 14–17).
  - Fixed `AlarmScheduler.cancel()` using `PendingIntent.getService` instead of `PendingIntent.getBroadcast` and fixed end-time seconds typo (`sTime` -> `eTime`).
- **Storage, Permissions & Notifications (`FileUtil.kt`, `BaseActivity.kt`, `NotificationUtil.kt`)**:
  - Guarded `FileUtil.deleteFileFromMediaStore` against Android 10–17 `SecurityException` / `RecoverableSecurityException`.
  - Fixed per-permission denial check in `BaseActivity.onRequestPermissionsResult` so `POST_NOTIFICATIONS` no longer skips storage denial checks.
  - Wrapped Android 16/17 `NotificationManagerCompat.canPostPromotedNotifications()` in `runCatching`.
- **Code & Test Hygiene (`PlaylistAdapter.kt`, `MetadataTag.kt`, `MetadataTagTest.kt`, `HytdlnisCompatibilityTest.kt`)**:
  - Removed stray unused `org.junit.internal.Checks` import from `PlaylistAdapter.kt`.
  - Updated `MetadataTag.setFieldRegexForm` to support both anchored and unanchored `(?s)` regex patterns and aligned `MetadataTagTest`.
  - Added multi-API Robolectric compatibility test suite (`HytdlnisCompatibilityTest`) and GitHub Actions CI (`.github/workflows/build.yml`).
