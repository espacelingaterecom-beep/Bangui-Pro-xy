package com.example.util

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.media.AudioAttributes
import android.media.RingtoneManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R

data class PushPrefs(
    val missionsEnabled: Boolean = true,
    val messagesEnabled: Boolean = true,
    val paymentsEnabled: Boolean = true,
)

data class PushPayload(
    val targetRole: String,
    val missionId: String?,
    val typeKey: String,
)

enum class PushChannel(
    val id: String,
    val label: String,
    val description: String,
    val category: String,
) {
    MISSIONS(
        id = "bangui_proxy_missions",
        label = "Missions et demandes",
        description = "Nouvelles demandes, acceptations, changements de statut et validations.",
        category = NotificationCompat.CATEGORY_STATUS,
    ),
    MESSAGES(
        id = "bangui_proxy_messages",
        label = "Messages et offres",
        description = "Nouveaux messages de discussion, photos et propositions de prix.",
        category = NotificationCompat.CATEGORY_MESSAGE,
    ),
    PAYMENTS(
        id = "bangui_proxy_payments",
        label = "Paiements et reçus",
        description = "Déclarations Mobile Money, confirmations de réception et reçus.",
        category = NotificationCompat.CATEGORY_EVENT,
    );

    companion object {
        fun forType(typeKey: String): PushChannel = when (typeKey) {
            "chat_message", "price_offer" -> MESSAGES
            "payment_declared", "payment_confirmed", "payment_rejected" -> PAYMENTS
            else -> MISSIONS
        }
    }
}

object LocalNotificationHelper {
    const val EXTRA_TARGET_ROLE = "extra_push_target_role"
    const val EXTRA_MISSION_ID = "extra_push_mission_id"
    const val EXTRA_TYPE_KEY = "extra_push_type_key"

    private const val PREFS_NAME = "bangui_proxy_push_prefs"
    private const val KEY_MISSIONS = "push_missions"
    private const val KEY_MESSAGES = "push_messages"
    private const val KEY_PAYMENTS = "push_payments"
    private const val BRAND_COLOR = 0xFF003082.toInt()
    private val VIBRATION_PATTERN = longArrayOf(0L, 180L, 90L, 180L)

    fun ensureChannel(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val nm = context.getSystemService(NotificationManager::class.java) ?: return
        val soundUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
        val audioAttrs = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_NOTIFICATION)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()

        PushChannel.entries.forEach { ch ->
            val channel = NotificationChannel(
                ch.id,
                ch.label,
                NotificationManager.IMPORTANCE_HIGH,
            ).apply {
                description = ch.description
                enableLights(true)
                lightColor = BRAND_COLOR
                enableVibration(true)
                vibrationPattern = VIBRATION_PATTERN
                setSound(soundUri, audioAttrs)
                setShowBadge(true)
            }
            nm.createNotificationChannel(channel)
        }
    }

    fun getPrefs(context: Context): PushPrefs {
        val sp = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return PushPrefs(
            missionsEnabled = sp.getBoolean(KEY_MISSIONS, true),
            messagesEnabled = sp.getBoolean(KEY_MESSAGES, true),
            paymentsEnabled = sp.getBoolean(KEY_PAYMENTS, true),
        )
    }

    fun setMissionsEnabled(context: Context, enabled: Boolean) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit().putBoolean(KEY_MISSIONS, enabled).apply()
    }

    fun setMessagesEnabled(context: Context, enabled: Boolean) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit().putBoolean(KEY_MESSAGES, enabled).apply()
    }

    fun setPaymentsEnabled(context: Context, enabled: Boolean) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit().putBoolean(KEY_PAYMENTS, enabled).apply()
    }

    fun hasNotificationPermission(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS,
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    fun extractPayload(intent: Intent?): PushPayload? {
        if (intent == null) return null
        val typeKey = intent.getStringExtra(EXTRA_TYPE_KEY) ?: return null
        val targetRole = intent.getStringExtra(EXTRA_TARGET_ROLE) ?: return null
        val missionId = intent.getStringExtra(EXTRA_MISSION_ID)
        return PushPayload(
            targetRole = targetRole,
            missionId = missionId,
            typeKey = typeKey,
        )
    }

    fun clearPayload(intent: Intent?) {
        intent?.removeExtra(EXTRA_TARGET_ROLE)
        intent?.removeExtra(EXTRA_MISSION_ID)
        intent?.removeExtra(EXTRA_TYPE_KEY)
    }

    fun showAlert(
        context: Context,
        title: String,
        body: String,
        typeKey: String = "mission_status",
        targetRole: String = "client",
        missionId: String? = null,
        notificationId: Int = (System.currentTimeMillis() and 0x7FFFFFFF).toInt(),
    ) {
        ensureChannel(context)
        if (!hasNotificationPermission(context)) return

        val channel = PushChannel.forType(typeKey)
        val prefs = getPrefs(context)
        val enabled = when (channel) {
            PushChannel.MISSIONS -> prefs.missionsEnabled
            PushChannel.MESSAGES -> prefs.messagesEnabled
            PushChannel.PAYMENTS -> prefs.paymentsEnabled
        }
        if (!enabled) return

        val openIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(EXTRA_TARGET_ROLE, targetRole)
            putExtra(EXTRA_TYPE_KEY, typeKey)
            if (missionId != null) {
                putExtra(EXTRA_MISSION_ID, missionId)
            }
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            notificationId,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        val notification = NotificationCompat.Builder(context, channel.id)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setColor(BRAND_COLOR)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setCategory(channel.category)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setDefaults(NotificationCompat.DEFAULT_SOUND or NotificationCompat.DEFAULT_LIGHTS)
            .setVibrate(VIBRATION_PATTERN)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .build()

        runCatching {
            NotificationManagerCompat.from(context).notify(notificationId, notification)
        }
    }

    fun showTestPush(context: Context, roleKey: String): Boolean {
        if (!hasNotificationPermission(context)) return false
        showAlert(
            context = context,
            title = "Bangui Pro’xy • Test push",
            body = "Les alertes push sont actives sur cet appareil (bannière, son et vibration).",
            typeKey = "mission_status",
            targetRole = roleKey,
            missionId = null,
        )
        return true
    }
}
