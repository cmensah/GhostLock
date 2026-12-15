package com.example.logic

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.R
import com.example.data.model.ReleaseUpdateInfo

/**
 * Posts an optional Android notification when a newer GhostLock release is available on GitHub.
 * Tapping the notification opens the verified https://github.com/ release page in the browser.
 */
object UpdateNotifier {
  const val CHANNEL_ID = "ghostlock_updates"
  private const val NOTIFICATION_ID = 4101

  fun ensureChannel(context: Context) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
      val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
      if (manager.getNotificationChannel(CHANNEL_ID) == null) {
        val channel = NotificationChannel(
          CHANNEL_ID,
          context.getString(R.string.notif_channel_updates_name),
          NotificationManager.IMPORTANCE_DEFAULT
        ).apply {
          description = context.getString(R.string.notif_channel_updates_desc)
        }
        manager.createNotificationChannel(channel)
      }
    }
  }

  fun hasNotificationPermission(context: Context): Boolean {
    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
      ContextCompat.checkSelfPermission(
        context,
        Manifest.permission.POST_NOTIFICATIONS
      ) == PackageManager.PERMISSION_GRANTED
    } else {
      true
    }
  }

  fun showUpdateAvailableNotification(context: Context, release: ReleaseUpdateInfo): Boolean {
    if (!GitHubUpdateChecker.isSafeGitHubReleaseUrl(release.releaseUrl)) return false
    if (!hasNotificationPermission(context)) return false

    ensureChannel(context)

    val viewIntent = Intent(Intent.ACTION_VIEW, Uri.parse(release.releaseUrl)).apply {
      flags = Intent.FLAG_ACTIVITY_NEW_TASK
    }

    val pendingIntentFlags = PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
    val pendingIntent = PendingIntent.getActivity(context, NOTIFICATION_ID, viewIntent, pendingIntentFlags)

    val notification = NotificationCompat.Builder(context, CHANNEL_ID)
      .setSmallIcon(R.drawable.ic_qs_ghostlock)
      .setContentTitle(context.getString(R.string.notif_update_title, release.latestTag))
      .setContentText(context.getString(R.string.notif_update_body))
      .setPriority(NotificationCompat.PRIORITY_DEFAULT)
      .setAutoCancel(true)
      .setContentIntent(pendingIntent)
      .build()

    return runCatching {
      NotificationManagerCompat.from(context).notify(NOTIFICATION_ID, notification)
      true
    }.getOrDefault(false)
  }

  fun openReleaseInBrowser(context: Context, releaseUrl: String): Boolean {
    if (!GitHubUpdateChecker.isSafeGitHubReleaseUrl(releaseUrl)) return false
    return runCatching {
      val intent = Intent(Intent.ACTION_VIEW, Uri.parse(releaseUrl)).apply {
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
      }
      context.startActivity(intent)
      true
    }.getOrDefault(false)
  }
}
