package com.example.notifications

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import com.example.model.AppLanguage
import com.example.model.OrderStatus
import com.example.ui.i18n.DabaaStrings

data class OrderStatusAlert(
    val id: String,
    val orderId: String,
    val merchantName: String,
    val zoneName: String,
    val status: OrderStatus,
    val title: String,
    val message: String,
    val timestampMillis: Long
)

object OrderStatusNotifier {
    const val CHANNEL_ID = "dabaago_order_status"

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

    fun areNotificationsEnabled(context: Context): Boolean {
        return runCatching {
            hasNotificationPermission(context) &&
                NotificationManagerCompat.from(context).areNotificationsEnabled()
        }.getOrDefault(false)
    }

    fun ensureChannel(context: Context, strings: DabaaStrings) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            runCatching {
                val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
                    ?: return
                val existing = manager.getNotificationChannel(CHANNEL_ID)
                if (existing == null) {
                    val channel = NotificationChannel(
                        CHANNEL_ID,
                        strings.trackingNotifChannelName,
                        NotificationManager.IMPORTANCE_HIGH
                    ).apply {
                        description = strings.trackingNotifChannelDesc
                        enableVibration(true)
                    }
                    manager.createNotificationChannel(channel)
                }
            }
        }
    }

    fun buildStatusMessage(
        status: OrderStatus,
        merchantName: String,
        zoneName: String,
        lang: AppLanguage,
        strings: DabaaStrings
    ): Pair<String, String> {
        val statusText = strings.orderStatusLabel(status, lang)
        val title = "$merchantName · $statusText"
        val body = when (status) {
            OrderStatus.PENDING -> strings.stageReviewDesc
            OrderStatus.ACCEPTED -> strings.notifBodyAccepted
            OrderStatus.PREPARING -> strings.stagePreparingDesc
            OrderStatus.READY_FOR_PICKUP -> strings.stageReadyForPickupDesc
            OrderStatus.PICKED_UP -> "$zoneName — ${strings.courierOnWay}"
            OrderStatus.DELIVERED -> strings.stageDeliveredDesc
            OrderStatus.CANCELLED -> strings.orderCancelledDesc
        }
        return title to body
    }

    fun showStatusNotification(
        context: Context,
        alert: OrderStatusAlert,
        strings: DabaaStrings
    ): Boolean {
        if (!hasNotificationPermission(context)) return false
        return runCatching {
            ensureChannel(context, strings)
            val intent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
                putExtra(EXTRA_TRACKED_ORDER_ID, alert.orderId)
            }
            val pendingIntent = PendingIntent.getActivity(
                context,
                alert.orderId.hashCode(),
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            val notification = NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_notification_delivery)
                .setContentTitle(alert.title)
                .setContentText(alert.message)
                .setStyle(NotificationCompat.BigTextStyle().bigText(alert.message))
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setCategory(NotificationCompat.CATEGORY_STATUS)
                .setAutoCancel(true)
                .setContentIntent(pendingIntent)
                .build()

            NotificationManagerCompat.from(context).notify(
                alert.orderId.hashCode(),
                notification
            )
            true
        }.getOrDefault(false)
    }

    const val EXTRA_TRACKED_ORDER_ID = "extra_tracked_order_id"
}
