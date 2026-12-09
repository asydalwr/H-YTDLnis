package com.deniscerri.ytdl.work

import android.app.Notification
import android.content.Context
import android.content.SharedPreferences
import android.content.pm.ServiceInfo
import android.os.Build
import android.util.Log
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ForegroundInfo
import androidx.work.NetworkType
import androidx.work.WorkInfo
import androidx.work.WorkManager
import kotlinx.coroutines.delay

val Context.workManager: WorkManager
    get() = WorkManager.getInstance(this)

fun WorkManager.isRunning(tag: String): Boolean {
    val list = this.getWorkInfosByTag(tag).get()
    return list.count { it.state == WorkInfo.State.RUNNING } > 1
}

fun networkConstraints(prefs: SharedPreferences): Constraints {
    val allowMetered = prefs.getBoolean("metered_networks", true)
    return Constraints.Builder()
        .setRequiredNetworkType(if (allowMetered) NetworkType.CONNECTED else NetworkType.UNMETERED)
        .build()
}

fun createDataSyncForegroundInfo(notificationId: Int, notification: Notification): ForegroundInfo {
    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
        ForegroundInfo(notificationId, notification, ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC)
    } else {
        ForegroundInfo(notificationId, notification)
    }
}

suspend fun CoroutineWorker.setForegroundSafely() {
    try {
        setForeground(getForegroundInfo())
        delay(500)
    } catch (e: IllegalStateException) {
        Log.e("WorkManagerExtensions", "Not allowed to set foreground job: ${e.message}")
    } catch (e: SecurityException) {
        Log.e("WorkManagerExtensions", "Missing foreground service permission: ${e.message}")
    }
}

suspend fun CoroutineWorker.setForegroundInfoSafely(notificationId: Int, notification: Notification) {
    try {
        setForeground(createDataSyncForegroundInfo(notificationId, notification))
    } catch (e: IllegalStateException) {
        Log.e("WorkManagerExtensions", "Not allowed to set foreground job: ${e.message}")
    } catch (e: SecurityException) {
        Log.e("WorkManagerExtensions", "Missing foreground service permission: ${e.message}")
    }
}