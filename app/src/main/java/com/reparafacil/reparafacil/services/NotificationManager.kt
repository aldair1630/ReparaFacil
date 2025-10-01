package com.reparafacil.reparafacil.services

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.google.firebase.messaging.FirebaseMessaging
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import com.reparafacil.reparafacil.MainActivity
import com.reparafacil.reparafacil.R
import kotlinx.coroutines.tasks.await

/**
 * Manages push notifications and local notifications
 */
class NotificationManager private constructor(private val context: Context) {
    
    companion object {
        @Volatile
        private var INSTANCE: NotificationManager? = null
        
        fun getInstance(context: Context): NotificationManager {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: NotificationManager(context.applicationContext).also { INSTANCE = it }
            }
        }
        
        // Notification channels
        const val CHANNEL_GENERAL = "general"
        const val CHANNEL_UPDATES = "updates"
        const val CHANNEL_PREMIUM = "premium"
        const val CHANNEL_FORUM = "forum"
        
        // Notification IDs
        const val NOTIFICATION_GENERAL = 1001
        const val NOTIFICATION_UPDATE = 1002
        const val NOTIFICATION_PREMIUM = 1003
        const val NOTIFICATION_FORUM = 1004
    }
    
    private val notificationManager = NotificationManagerCompat.from(context)
    
    init {
        createNotificationChannels()
        subscribeToTopics()
    }
    
    private fun createNotificationChannels() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channels = listOf(
                NotificationChannel(
                    CHANNEL_GENERAL,
                    "General",
                    NotificationManager.IMPORTANCE_DEFAULT
                ).apply {
                    description = "Notificaciones generales de la aplicación"
                },
                NotificationChannel(
                    CHANNEL_UPDATES,
                    "Actualizaciones",
                    NotificationManager.IMPORTANCE_HIGH
                ).apply {
                    description = "Notificaciones sobre nuevas guías y scripts"
                },
                NotificationChannel(
                    CHANNEL_PREMIUM,
                    "Premium",
                    NotificationManager.IMPORTANCE_DEFAULT
                ).apply {
                    description = "Notificaciones sobre contenido premium"
                },
                NotificationChannel(
                    CHANNEL_FORUM,
                    "Foro",
                    NotificationManager.IMPORTANCE_DEFAULT
                ).apply {
                    description = "Notificaciones del foro de la comunidad"
                }
            )
            
            val systemNotificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            channels.forEach { channel ->
                systemNotificationManager.createNotificationChannel(channel)
            }
        }
    }
    
    private fun subscribeToTopics() {
        val messaging = FirebaseMessaging.getInstance()
        
        // Subscribe to general topics
        messaging.subscribeToTopic("general")
        messaging.subscribeToTopic("updates")
        
        // Subscribe to premium topic if user has premium
        // This would be called when user purchases premium
    }
    
    suspend fun getFirebaseToken(): String? {
        return try {
            FirebaseMessaging.getInstance().token.await()
        } catch (e: Exception) {
            FirebaseConfig.logError("Failed to get FCM token", e)
            null
        }
    }
    
    fun subscribeToTopic(topic: String) {
        FirebaseMessaging.getInstance().subscribeToTopic(topic)
            .addOnCompleteListener { task ->
                val message = if (task.isSuccessful) {
                    "Subscribed to $topic"
                } else {
                    "Failed to subscribe to $topic"
                }
                FirebaseConfig.logEvent("topic_subscription", mapOf(
                    "topic" to topic,
                    "success" to task.isSuccessful
                ))
            }
    }
    
    fun unsubscribeFromTopic(topic: String) {
        FirebaseMessaging.getInstance().unsubscribeFromTopic(topic)
            .addOnCompleteListener { task ->
                FirebaseConfig.logEvent("topic_unsubscription", mapOf(
                    "topic" to topic,
                    "success" to task.isSuccessful
                ))
            }
    }
    
    fun showNotification(
        id: Int,
        title: String,
        message: String,
        channelId: String = CHANNEL_GENERAL,
        intent: Intent? = null
    ) {
        val pendingIntent = intent?.let { 
            PendingIntent.getActivity(
                context,
                id,
                it,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
        } ?: createDefaultPendingIntent()
        
        val notification = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(title)
            .setContentText(message)
            .setStyle(NotificationCompat.BigTextStyle().bigText(message))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()
        
        if (notificationManager.areNotificationsEnabled()) {
            notificationManager.notify(id, notification)
        }
    }
    
    fun showUpdateNotification(title: String, description: String) {
        showNotification(
            NOTIFICATION_UPDATE,
            title,
            description,
            CHANNEL_UPDATES
        )
    }
    
    fun showPremiumNotification(title: String, description: String) {
        showNotification(
            NOTIFICATION_PREMIUM,
            title,
            description,
            CHANNEL_PREMIUM
        )
    }
    
    fun showForumNotification(title: String, description: String, postId: String? = null) {
        val intent = Intent(context, MainActivity::class.java).apply {
            putExtra("navigate_to", "forum")
            postId?.let { putExtra("post_id", it) }
        }
        
        showNotification(
            NOTIFICATION_FORUM,
            title,
            description,
            CHANNEL_FORUM,
            intent
        )
    }
    
    private fun createDefaultPendingIntent(): PendingIntent {
        val intent = Intent(context, MainActivity::class.java)
        return PendingIntent.getActivity(
            context,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }
    
    fun cancelNotification(id: Int) {
        notificationManager.cancel(id)
    }
    
    fun cancelAllNotifications() {
        notificationManager.cancelAll()
    }
    
    fun areNotificationsEnabled(): Boolean {
        return notificationManager.areNotificationsEnabled()
    }
}

/**
 * Firebase Messaging Service for handling push notifications
 */
class ReparaFacilMessagingService : FirebaseMessagingService() {
    
    override fun onMessageReceived(remoteMessage: RemoteMessage) {
        super.onMessageReceived(remoteMessage)
        
        val notificationManager = NotificationManager.getInstance(this)
        
        // Log message received
        FirebaseConfig.logEvent("notification_received", mapOf(
            "from" to (remoteMessage.from ?: "unknown"),
            "message_id" to (remoteMessage.messageId ?: "unknown")
        ))
        
        // Handle data payload
        remoteMessage.data.isNotEmpty().let {
            handleDataMessage(remoteMessage.data)
        }
        
        // Handle notification payload
        remoteMessage.notification?.let { notification ->
            val title = notification.title ?: "ReparaFácil"
            val body = notification.body ?: ""
            
            // Determine notification type from data
            val notificationType = remoteMessage.data["type"] ?: "general"
            val channelId = when (notificationType) {
                "update" -> NotificationManager.CHANNEL_UPDATES
                "premium" -> NotificationManager.CHANNEL_PREMIUM
                "forum" -> NotificationManager.CHANNEL_FORUM
                else -> NotificationManager.CHANNEL_GENERAL
            }
            
            notificationManager.showNotification(
                System.currentTimeMillis().toInt(),
                title,
                body,
                channelId
            )
        }
    }
    
    override fun onNewToken(token: String) {
        super.onNewToken(token)
        
        // Send token to server
        FirebaseConfig.logEvent("fcm_token_refreshed")
        
        // Store token locally if needed
        val sharedPrefs = getSharedPreferences("app_prefs", Context.MODE_PRIVATE)
        sharedPrefs.edit().putString("fcm_token", token).apply()
    }
    
    private fun handleDataMessage(data: Map<String, String>) {
        // Handle custom data payloads
        when (data["action"]) {
            "open_guide" -> {
                val guideId = data["guide_id"]
                // Handle opening specific guide
            }
            "open_forum_post" -> {
                val postId = data["post_id"]
                // Handle opening specific forum post
            }
            "premium_offer" -> {
                // Handle premium offer notification
            }
        }
    }
}