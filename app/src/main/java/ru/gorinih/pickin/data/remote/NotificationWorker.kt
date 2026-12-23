package ru.gorinih.pickin.data.remote

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.pm.PackageManager
import android.content.pm.ServiceInfo
import android.os.Build
import androidx.core.app.ActivityCompat
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.work.ForegroundInfo
import androidx.work.WorkManager
import ru.gorinih.pickin.R
import ru.gorinih.pickin.data.remote.StarterDownloadWorkerImpl.Companion.STATUS_NOTIFICATION_ID
import java.util.UUID

/**
 * Created by Igor Abdulganeev on 15.12.2026
 */
private const val CHANNEL_NAME = "PickIn downloading"
private const val CHANNEL_ID = "pickin.channels.id"
private const val FOREGROUND_NOTIFICATION_ID = 112002

fun showForegroundNotification(
    context: Context,
    statusMessage: String,
    workId: UUID
): ForegroundInfo {
    createChannelNotification(context)

    val cancelIntent = WorkManager.getInstance(context)
        .createCancelPendingIntent(workId)

    val notification = NotificationCompat.Builder(context, CHANNEL_ID)
        .setContentTitle(context.getString(R.string.notification_header))
        .setContentText(statusMessage)
        .setContentIntent(createOpenAppIntent(context))
        .setSmallIcon(R.drawable.ic_launcher_playstore)
        .setOngoing(true)
        .setOnlyAlertOnce(true)
        .addAction(
            android.R.drawable.ic_menu_close_clear_cancel,
            context.getString(R.string.text_cancel),
            cancelIntent
        )
        .build()

    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
        ForegroundInfo(
            FOREGROUND_NOTIFICATION_ID,
            notification,
            ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC
        )
    } else {
        ForegroundInfo(FOREGROUND_NOTIFICATION_ID, notification)
    }
}

fun showStatusNotification(context: Context, statusMessage: String) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
        ActivityCompat.checkSelfPermission(
            context,
            Manifest.permission.POST_NOTIFICATIONS
        ) != PackageManager.PERMISSION_GRANTED
    ) {
        return
    }
    createChannelNotification(context)

    val builder = NotificationCompat.Builder(context, CHANNEL_ID)
        .setSmallIcon(R.drawable.ic_launcher_playstore)
        .setContentTitle(context.getString(R.string.notification_header))
        .setContentText(statusMessage)
        .setContentIntent(createOpenAppIntent(context))
        .setPriority(NotificationCompat.PRIORITY_MAX)
        .setVibrate(LongArray(0))
        .setAutoCancel(true)

    NotificationManagerCompat.from(context).notify(STATUS_NOTIFICATION_ID, builder.build())
}

private fun createChannelNotification(context: Context) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        val importance = NotificationManager.IMPORTANCE_LOW
        val channel = NotificationChannel(CHANNEL_ID, CHANNEL_NAME, importance)

        val notificationManager =
            context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager?
        notificationManager?.createNotificationChannel(channel)
    }
}

private fun createOpenAppIntent(context: Context): PendingIntent? {
    val launchIntent = context.packageManager
        .getLaunchIntentForPackage(context.packageName) ?: return null
    return PendingIntent.getActivity(
        context,
        0,
        launchIntent,
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
    )
}
