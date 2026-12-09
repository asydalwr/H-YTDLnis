# Compatibility & Test Execution Report — H-YTDLnis

## 1. Build Artifacts Verified

| Artifact | Task | Result | Size | Path |
|---|---|---|---|---|
| Universal Debug APK | `:app:assembleDebug` | **PASS** | 233 MB | `app/build/outputs/apk/debug/app-debug.apk` |
| Signed Debug AAB | `:app:bundleDebug` | **PASS** | 225 MB | `app/build/outputs/bundle/debug/app-debug.aab` |

- **Verified native ABIs packaged in APK:** `arm64-v8a`, `armeabi-v7a`, `x86`, `x86_64`
- **Verified SDK levels:** `minSdk = 26` (Android 8.0), `targetSdk = 36` (Android 16), `compileSdk = 36.1`

## 2. Automated Test Results (Executed)

### A. Android JVM & Multi-API Robolectric Suite (`./gradlew :app:testDebugUnitTest`)

| Test Suite | Android APIs Tested | Tests Run | Passed | Failed |
|---|---|---|---|---|
| `HytdlnisCompatibilityTest` | API 26 (8.0), 29 (10), 31 (12), 34 (14), 35 (15), 36 (16) | 36 | **36** | 0 |
| `MetadataTagTest` | JVM | 16 | **16** | 0 |
| `LyricsProviderOrderTest` | JVM | 4 | **4** | 0 |
| `PackageVersionTest` | JVM | 1 | **1** | 0 |
| `ExampleUnitTest` | JVM | 1 | **1** | 0 |
| **Total Android JVM/Robolectric** | — | **58** | **58** | **0** |

**What `HytdlnisCompatibilityTest` verified across API 26, 29, 31, 34, 35, and 36:**
1. Independent `H-YTDLnis` branding, `BuildConfig.FLAVOR`, and `asydalwr/H-YTDLnis` release URL.
2. `AlarmScheduler.canSchedule()`, `scheduleAt()`, `schedule()`, and `cancel()` executing without `SecurityException` across Android 8–16.
3. `createDataSyncForegroundInfo()` setting `FOREGROUND_SERVICE_TYPE_DATA_SYNC` on API 29+ and `0` on API 26–28.
4. Creation of all 6 `NotificationChannel` definitions via `NotificationUtil` on Android 8–16.
5. `BgUtilsPoTokenGeneratorService` and `TerminalSessionService` declared non-exported in merged manifest.
6. Presence of all 5 runtime packages (`Python`, `FFmpeg`, `NodeJS`, `Deno`, `Aria2c`) and all bundled `yt_dlp_plugins` + `po_token.html` assets.

### B. Python Plugin Tests (`python3 -m unittest discover -s app/src/test/python -v`)

| Test Suite | Tests Run | Passed | Failed |
|---|---|---|---|
| `test_lyrics_core.LyricsCoreTest` | 9 | **9** | 0 |

## 3. Environment Limitations & Untested Items (Honest Disclosure)

1. **No Android Emulator / Physical Devices / ADB in Build Container:**
   - Live device/emulator UI tests (downloading real live URLs, executing native ARM/x86 `yt-dlp`/`FFmpeg` binaries at runtime, runtime permission dialogs, system notifications on physical Android 8, 8.1, 9, 10, 11, 12, 12L, 13, 14, 15, 16, 17 devices) **were not executed on live emulators/devices** in this cloud environment.
   - Multi-API verification was performed via Robolectric JVM instrumentation across APIs 26, 29, 31, 34, 35, and 36.
2. **Android 17 (API 37) SDK:**
   - The installed SDK platforms in `$ANDROID_SDK_ROOT/platforms` are `android-36` and `android-36.1` (Android 16). Android 17 (API 37) SDK is not yet installed/published in this environment; accordingly, `targetSdk` is set to `36` with forward-compatible fixes (removed `windowOptOutEdgeToEdgeEnforcement`, proper `enableEdgeToEdge()` insets, explicit `PROPERTY_SPECIAL_USE_FGS_SUBTYPE`, `onTimeout` FGS handlers, safe exact-alarm fallbacks, guarded MediaStore and promoted-notification calls).
3. **Private GitHub Repository Creation & Push (`https://github.com/asydalwr/H-YTDLnis`):**
   - No GitHub authentication credentials or personal access tokens are available inside the build environment, so the private repository was **not** created or pushed automatically.
   - The entire repository (source, Gradle files, GPL-3.0 `LICENSE`, `README.md`, `CHANGELOG.md`, reports, and `.github/workflows/build.yml`) is ready for direct export/push via AI Studio's GitHub export or `gh repo create asydalwr/H-YTDLnis --private --source=. --remote=origin --push`.
