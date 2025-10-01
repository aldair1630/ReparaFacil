package com.reparafacil.reparafacil.config

import android.content.Context
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreSettings
import com.google.firebase.storage.FirebaseStorage
import com.google.firebase.analytics.FirebaseAnalytics
import com.google.firebase.crashlytics.FirebaseCrashlytics
import com.google.firebase.remoteconfig.FirebaseRemoteConfig
import com.google.firebase.remoteconfig.FirebaseRemoteConfigSettings

object FirebaseConfig {
    
    private var isInitialized = false
    
    // Firebase instances
    lateinit var auth: FirebaseAuth private set
    lateinit var firestore: FirebaseFirestore private set
    lateinit var storage: FirebaseStorage private set
    lateinit var analytics: FirebaseAnalytics private set
    lateinit var crashlytics: FirebaseCrashlytics private set
    lateinit var remoteConfig: FirebaseRemoteConfig private set
    
    fun initialize(context: Context) {
        if (isInitialized) return
        
        try {
            // Initialize Firebase App
            FirebaseApp.initializeApp(context)
            
            // Initialize Firebase services
            initializeAuth()
            initializeFirestore()
            initializeStorage()
            initializeAnalytics(context)
            initializeCrashlytics()
            initializeRemoteConfig()
            
            isInitialized = true
        } catch (e: Exception) {
            e.printStackTrace()
            throw RuntimeException("Failed to initialize Firebase", e)
        }
    }
    
    private fun initializeAuth() {
        auth = FirebaseAuth.getInstance()
        
        // Configure Auth settings
        auth.useAppLanguage()
    }
    
    private fun initializeFirestore() {
        firestore = FirebaseFirestore.getInstance()
        
        // Configure Firestore settings
        val settings = FirebaseFirestoreSettings.Builder()
            .setPersistenceEnabled(true)
            .setCacheSizeBytes(FirebaseFirestoreSettings.CACHE_SIZE_UNLIMITED)
            .build()
        
        firestore.firestoreSettings = settings
    }
    
    private fun initializeStorage() {
        storage = FirebaseStorage.getInstance()
        
        // Configure Storage settings
        storage.maxDownloadRetryTimeMillis = 60000 // 1 minute
        storage.maxUploadRetryTimeMillis = 120000 // 2 minutes
    }
    
    private fun initializeAnalytics(context: Context) {
        analytics = FirebaseAnalytics.getInstance(context)
        
        // Enable analytics collection
        analytics.setAnalyticsCollectionEnabled(true)
    }
    
    private fun initializeCrashlytics() {
        crashlytics = FirebaseCrashlytics.getInstance()
        
        // Enable crashlytics collection
        crashlytics.setCrashlyticsCollectionEnabled(true)
    }
    
    private fun initializeRemoteConfig() {
        remoteConfig = FirebaseRemoteConfig.getInstance()
        
        // Configure Remote Config settings
        val configSettings = FirebaseRemoteConfigSettings.Builder()
            .setMinimumFetchIntervalInSeconds(3600) // 1 hour
            .build()
        
        remoteConfig.setConfigSettingsAsync(configSettings)
        
        // Set default values
        remoteConfig.setDefaultsAsync(getDefaultRemoteConfigValues())
    }
    
    private fun getDefaultRemoteConfigValues(): Map<String, Any> {
        return mapOf(
            "enable_premium_features" to false,
            "max_guides_per_page" to 20,
            "enable_offline_mode" to true,
            "support_email" to "support@reparafacil.com",
            "app_version_required" to "1.0.0",
            "maintenance_mode" to false,
            "enable_analytics" to true,
            "cache_expiry_hours" to 24,
            "max_file_upload_size_mb" to 10,
            "enable_push_notifications" to true
        )
    }
    
    // Utility methods for common Firebase operations
    fun isUserSignedIn(): Boolean {
        return ::auth.isInitialized && auth.currentUser != null
    }
    
    fun getCurrentUserId(): String? {
        return if (::auth.isInitialized) auth.currentUser?.uid else null
    }
    
    fun logEvent(eventName: String, parameters: Map<String, Any>? = null) {
        if (::analytics.isInitialized) {
            val bundle = android.os.Bundle()
            parameters?.forEach { (key, value) ->
                when (value) {
                    is String -> bundle.putString(key, value)
                    is Int -> bundle.putInt(key, value)
                    is Long -> bundle.putLong(key, value)
                    is Double -> bundle.putDouble(key, value)
                    is Boolean -> bundle.putBoolean(key, value)
                }
            }
            analytics.logEvent(eventName, bundle)
        }
    }
    
    fun logError(error: Throwable, message: String? = null) {
        if (::crashlytics.isInitialized) {
            message?.let { crashlytics.log(it) }
            crashlytics.recordException(error)
        }
    }
    
    fun setUserId(userId: String) {
        if (::analytics.isInitialized) {
            analytics.setUserId(userId)
        }
        if (::crashlytics.isInitialized) {
            crashlytics.setUserId(userId)
        }
    }
    
    fun setUserProperty(name: String, value: String) {
        if (::analytics.isInitialized) {
            analytics.setUserProperty(name, value)
        }
    }
    
    // Remote Config helpers
    suspend fun fetchRemoteConfig(): Boolean {
        return try {
            if (::remoteConfig.isInitialized) {
                remoteConfig.fetchAndActivate().isSuccessful
            } else false
        } catch (e: Exception) {
            logError(e, "Failed to fetch remote config")
            false
        }
    }
    
    fun getRemoteConfigString(key: String): String {
        return if (::remoteConfig.isInitialized) {
            remoteConfig.getString(key)
        } else ""
    }
    
    fun getRemoteConfigBoolean(key: String): Boolean {
        return if (::remoteConfig.isInitialized) {
            remoteConfig.getBoolean(key)
        } else false
    }
    
    fun getRemoteConfigLong(key: String): Long {
        return if (::remoteConfig.isInitialized) {
            remoteConfig.getLong(key)
        } else 0L
    }
    
    fun getRemoteConfigDouble(key: String): Double {
        return if (::remoteConfig.isInitialized) {
            remoteConfig.getDouble(key)
        } else 0.0
    }
}