# Feature Parity Report — YTDLnis vs H-YTDLnis

Upstream reference: `https://github.com/deniscerri/ytdlnis` (v1.9.1.1, 272 Kotlin/Java source files).
Target build: **H-YTDLnis** (`com.aistudio.hytdlnis.krmxvp`, `minSdk = 26`, `targetSdk = 36`).

| Category | Original YTDLnis Feature | Status in H-YTDLnis | Implementation Notes |
|---|---|---|---|
| **Core Engine** | `yt-dlp` execution & auto-updating (Stable / Nightly / Master / Custom Fork) | Preserved 100% | `RuntimeManager.kt`, `YTDLUpdater.kt`, `UpdateUtil.kt` |
| **Native Runtimes** | Bundled Bash 1.0.0, Python 3.14.10, FFmpeg 9.0.2, Aria2c 3.1.0, QuickJS | Preserved 100% | `io.github.deniscerri:ytdlnis_packages.*` across 4 ABIs (`arm64-v8a`, `armeabi-v7a`, `x86`, `x86_64`) |
| **External Packages** | Installable/updatable helper APKs (Python, FFmpeg, NodeJS, Deno, Aria2c) + Shizuku/System installer | Preserved 100% | `core/packages/*`, `ApkInstallUtil.kt`, `REQUEST_INSTALL_PACKAGES` + `<queries>` |
| **Bundled yt-dlp Plugins** | `burnsubs`, `compatiblerecoder`, `containertags`, `dearrow`, `lyrics`, `sectionmerge`, `ytdlnispot` | Preserved 100% | All 7 plugins verified packaged in `app/src/main/assets/yt_dlp_plugins/` |
| **Video & Audio Downloads** | Single link, format/quality selection, audio extraction, video/audio merging | Preserved 100% | `DownloadBottomSheetDialog`, `DownloadWorker`, `YTDLPUtil` |
| **Playlists & Batch** | Playlists, multi-link batch download, share sheet, quick download | Preserved 100% | `DownloadMultipleBottomSheetDialog`, `ShareActivity`, `PlaylistAdapter` |
| **Queue & Concurrency** | Active/Queued/Scheduled/Saved/Cancelled/Errored tabs, pause/resume, retry, concurrent workers | Preserved 100% | `DownloadQueueMainFragment`, `DownloadWorker`, `WorkManager` |
| **Background & Scheduling** | Scheduled download windows, Observe Sources auto-monitoring, boot reschedule | Preserved & Hardened | Fixed `AlarmScheduler` exact-alarm fallback (Android 12–17), broadcast cancellation, and `RECEIVE_BOOT_COMPLETED` |
| **Media Processing** | FFmpeg trim/cut video, crop video, split by chapters, embed metadata/chapters/thumbnails, SponsorBlock | Preserved 100% | `CutVideoBottomSheetDialog`, `CropVideoBottomSheetDialog`, `MetadataTag`, `FFmpeg` |
| **Subtitles & Lyrics** | Subtitle download, embedding, burn-in (`burnsubs`), synced lyrics (`lyrics`) | Preserved 100% | Verified with `MetadataTagTest`, `LyricsProviderOrderTest`, `test_lyrics_core.py` |
| **Cookies & Auth** | Cookies WebView (normal & incognito process), Netscape cookie export/import | Preserved 100% | `CookiesFragment`, `WebViewActivity`, `WebViewActivityIncognito` |
| **PO Tokens** | NewPipe WebView POT provider + BgUtils HTTP POT provider server | Preserved & Hardened | Added `PROPERTY_SPECIAL_USE_FGS_SUBTYPE`, `onTimeout`, background stop safety |
| **Embedded Terminal** | Full Termux terminal emulator & custom `yt-dlp` command templates | Preserved & Hardened | `TerminalActivity`, `TerminalSessionService` hardened for Android 14–17 |
| **History & Logs** | Download history, search/filter, media preview (Media3/ExoPlayer), detailed download logs | Preserved 100% | `HistoryFragment`, `DownloadLogListFragment`, `Room` DB + all schema migrations preserved |
| **UI, Themes & Languages** | Material 3 Expressive themes, dark/light/pure black, accent colors, icon switcher, multi-language locale config | Preserved & Hardened | Removed Android 16-incompatible `windowOptOutEdgeToEdgeEnforcement`; added `BaseActivity` edge-to-edge insets |
| **Backup & Restore** | Full JSON settings/history/templates/cookies/sources backup & restore | Preserved 100% | `SettingsViewModel.kt` (filename updated to `H-YTDLnis_Backup_*`) |

### New Features Added / Original Features Removed
- **New features added:** None (strictly scoped to independent branding + Android 8–17 compatibility fixes).
- **Original features removed:** None.
