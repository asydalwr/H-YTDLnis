package com.deniscerri.ytdl

import android.app.NotificationManager
import android.content.ComponentName
import android.content.Context
import android.content.pm.PackageManager
import android.content.pm.ServiceInfo
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.test.core.app.ApplicationProvider
import com.deniscerri.ytdl.core.RuntimeManager
import com.deniscerri.ytdl.services.BgUtilsPoTokenGeneratorService
import com.deniscerri.ytdl.services.TerminalSessionService
import com.deniscerri.ytdl.util.AlarmScheduler
import com.deniscerri.ytdl.util.NotificationUtil
import com.deniscerri.ytdl.util.UpdateUtil
import com.deniscerri.ytdl.work.createDataSyncForegroundInfo
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(application = android.app.Application::class, sdk = [26, 29, 31, 34, 35, 36])
class HytdlnisCompatibilityTest {

    private val context: Context
        get() = ApplicationProvider.getApplicationContext()

    @Test
    fun brandingAndReleaseEndpointAreIndependent() {
        assertEquals("H-YTDLnis", context.getString(R.string.app_name))
        assertEquals("github", BuildConfig.FLAVOR)
        assertEquals(
            "https://api.github.com/repos/asydalwr/H-YTDLnis/releases",
            UpdateUtil.RELEASES_URL
        )
    }

    @Test
    fun alarmSchedulerWorksSafelyAcrossAndroid8To15() {
        val scheduler = AlarmScheduler(context)
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) {
            assertTrue("Exact alarms must be allowed on Android 8–11", scheduler.canSchedule())
        }
        scheduler.scheduleAt(System.currentTimeMillis() + 60_000L)
        scheduler.schedule()
        scheduler.cancel()
    }

    @Test
    fun foregroundInfoSetsDataSyncServiceTypeOnApi29Plus() {
        val notif = NotificationCompat.Builder(context, NotificationUtil.DOWNLOAD_WORKER_CHANNEL_ID)
            .setContentTitle("H-YTDLnis")
            .setSmallIcon(R.drawable.ic_launcher_foreground_large)
            .build()

        val info = createDataSyncForegroundInfo(101, notif)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            assertEquals(ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC, info.foregroundServiceType)
        } else {
            assertEquals(0, info.foregroundServiceType)
        }
    }

    @Test
    fun notificationChannelsCreatedOnAllSupportedApiLevels() {
        val notificationUtil = NotificationUtil(context)
        notificationUtil.createNotificationChannel()

        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val expectedChannels = listOf(
            NotificationUtil.DOWNLOAD_WORKER_CHANNEL_ID,
            NotificationUtil.DOWNLOAD_SERVICE_CHANNEL_ID,
            NotificationUtil.COMMAND_DOWNLOAD_SERVICE_CHANNEL_ID,
            NotificationUtil.DOWNLOAD_FINISHED_CHANNEL_ID,
            NotificationUtil.DOWNLOAD_ERRORED_CHANNEL_ID,
            NotificationUtil.DOWNLOAD_MISC_CHANNEL_ID
        )
        expectedChannels.forEach { channelId ->
            assertNotNull("Missing notification channel $channelId", nm.getNotificationChannel(channelId))
        }
    }

    @Test
    fun specialUseForegroundServicesAreNotExported() {
        val pm = context.packageManager
        val bgService = pm.getServiceInfo(
            ComponentName(context, BgUtilsPoTokenGeneratorService::class.java),
            PackageManager.GET_META_DATA
        )
        val termService = pm.getServiceInfo(
            ComponentName(context, TerminalSessionService::class.java),
            PackageManager.GET_META_DATA
        )
        assertFalse("BgUtilsPoTokenGeneratorService must not be exported", bgService.exported)
        assertFalse("TerminalSessionService must not be exported", termService.exported)
    }

    @Test
    fun coreRuntimePackagesAndPluginsArePresent() {
        val packageNames = RuntimeManager.packages.map { it.title }
        assertEquals(listOf("Python", "FFmpeg", "NodeJS", "Deno", "Aria2c"), packageNames)

        val expectedPluginFiles = listOf(
            "yt_dlp_plugins/burnsubs/yt_dlp_plugins/postprocessor/burnsubs.py",
            "yt_dlp_plugins/compatiblerecoder/yt_dlp_plugins/postprocessor/compatiblerecoder.py",
            "yt_dlp_plugins/containertags/yt_dlp_plugins/postprocessor/containertags.py",
            "yt_dlp_plugins/dearrow/yt_dlp_plugins/postprocessor/dearrow.py",
            "yt_dlp_plugins/lyrics/yt_dlp_plugins/postprocessor/lyrics.py",
            "yt_dlp_plugins/lyrics/yt_dlp_plugins/postprocessor/lyrics_core.py",
            "yt_dlp_plugins/sectionmerge/yt_dlp_plugins/postprocessor/sectionmerge.py",
            "yt_dlp_plugins/ytdlnispot/yt_dlp_plugins/extractor/getpot_ytdlnis.py",
            "po_token.html"
        )
        expectedPluginFiles.forEach { assetPath ->
            val bytes = context.assets.open(assetPath).use { it.readBytes() }
            assertTrue("Expected non-empty bundled asset $assetPath", bytes.isNotEmpty())
        }
    }
}
