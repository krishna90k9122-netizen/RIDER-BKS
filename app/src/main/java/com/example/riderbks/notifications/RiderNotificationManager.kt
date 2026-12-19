package com.example.riderbks.notifications

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.media.Ringtone
import android.media.RingtoneManager
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.core.app.NotificationCompat
import com.example.riderbks.MainActivity
import com.example.riderbks.R

/**
 * Manages BKS Rider notification channels and alerts.
 * Ready to be invoked directly from FirebaseMessagingService once google-services.json is added
 * (FCM data payload type = "NEW_ORDER_OFFER").
 */
object RiderNotificationManager {

    const val CHANNEL_ONLINE_STATUS = "bks_rider_online_status"
    const val CHANNEL_INCOMING_ORDER = "bks_rider_incoming_order"
    const val CHANNEL_GENERAL = "bks_rider_general"

    const val NOTIFICATION_ID_ONLINE = 1001
    const val NOTIFICATION_ID_INCOMING_ORDER = 2002

    private var activeRingtone: Ringtone? = null
    private var activeVibrator: Vibrator? = null

    fun startIncomingOrderAlertSoundAndVibration(context: Context) {
        stopIncomingOrderAlertSoundAndVibration()
        val appCtx = context.applicationContext

        // 1. Start looping ringtone directly
        try {
            val uri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_RINGTONE)
                ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
            if (uri != null) {
                val ringtone = RingtoneManager.getRingtone(appCtx, uri)
                if (ringtone != null) {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                        ringtone.isLooping = true
                    }
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
                        ringtone.audioAttributes = AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_NOTIFICATION_RINGTONE)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                            .build()
                    }
                    ringtone.play()
                    activeRingtone = ringtone
                }
            }
        } catch (_: Exception) {
            // Silently ignore if ringtone audio focus is unavailable
        }

        // 2. Start continuous repeating vibration
        try {
            val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val mgr = appCtx.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
                mgr?.defaultVibrator
            } else {
                @Suppress("DEPRECATION")
                appCtx.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
            }

            if (vibrator != null && vibrator.hasVibrator()) {
                val pattern = longArrayOf(0, 600, 350, 600, 350)
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    vibrator.vibrate(VibrationEffect.createWaveform(pattern, 0))
                } else {
                    @Suppress("DEPRECATION")
                    vibrator.vibrate(pattern, 0)
                }
                activeVibrator = vibrator
            }
        } catch (_: Exception) {
            // Silently ignore if vibrator permission/hardware is unavailable
        }
    }

    fun stopIncomingOrderAlertSoundAndVibration() {
        try {
            activeRingtone?.stop()
        } catch (_: Exception) {
        } finally {
            activeRingtone = null
        }

        try {
            activeVibrator?.cancel()
        } catch (_: Exception) {
        } finally {
            activeVibrator = null
        }
    }

    fun ensureChannels(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        val onlineChannel = NotificationChannel(
            CHANNEL_ONLINE_STATUS,
            "Online Duty Tracking",
            NotificationManager.IMPORTANCE_LOW
        ).apply {
            description = "Persistent notification while you are online and sharing live GPS."
            setShowBadge(false)
        }

        val ringtoneUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_RINGTONE)
            ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
        val audioAttributes = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_NOTIFICATION_RINGTONE)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()

        val incomingChannel = NotificationChannel(
            CHANNEL_INCOMING_ORDER,
            "Incoming Delivery Orders",
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = "High-priority ringing alert for new bike & auto delivery offers."
            enableVibration(true)
            vibrationPattern = longArrayOf(0, 500, 250, 500, 250, 500)
            setSound(ringtoneUri, audioAttributes)
            lockscreenVisibility = Notification.VISIBILITY_PUBLIC
        }

        val generalChannel = NotificationChannel(
            CHANNEL_GENERAL,
            "General Updates",
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply {
            description = "Messages, earnings payouts, and support updates."
        }

        manager.createNotificationChannel(onlineChannel)
        manager.createNotificationChannel(incomingChannel)
        manager.createNotificationChannel(generalChannel)
    }

    fun buildOnlineNotification(
        context: Context,
        activeOrderCode: String? = null
    ): Notification {
        ensureChannels(context)
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val title = if (activeOrderCode != null) {
            "Active Delivery • $activeOrderCode"
        } else {
            "You are Online • Waiting for orders"
        }
        val text = if (activeOrderCode != null) {
            "Live GPS tracking active for your current trip."
        } else {
            "BKS Rider is ready to receive nearby Jamshedpur deliveries."
        }

        return NotificationCompat.Builder(context, CHANNEL_ONLINE_STATUS)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(title)
            .setContentText(text)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setCategory(NotificationCompat.CATEGORY_SERVICE)
            .setContentIntent(pendingIntent)
            .build()
    }

    fun showIncomingOrderAlert(
        context: Context,
        orderCode: String,
        pickupArea: String,
        dropArea: String,
        earningRupees: Int
    ) {
        ensureChannels(context)
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or
                Intent.FLAG_ACTIVITY_SINGLE_TOP or
                Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra("incoming_order_code", orderCode)
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            2,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_INCOMING_ORDER)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle("New Order • ₹$earningRupees")
            .setContentText("$pickupArea → $dropArea")
            .setPriority(NotificationCompat.PRIORITY_MAX)
            .setCategory(NotificationCompat.CATEGORY_CALL)
            .setAutoCancel(true)
            .setFullScreenIntent(pendingIntent, true)
            .setContentIntent(pendingIntent)
            .build()

        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        try {
            manager.notify(NOTIFICATION_ID_INCOMING_ORDER, notification)
        } catch (_: SecurityException) {
            // POST_NOTIFICATIONS not granted yet on Android 13+
        }
    }

    fun cancelIncomingOrderAlert(context: Context) {
        stopIncomingOrderAlertSoundAndVibration()
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        manager.cancel(NOTIFICATION_ID_INCOMING_ORDER)
    }
}
