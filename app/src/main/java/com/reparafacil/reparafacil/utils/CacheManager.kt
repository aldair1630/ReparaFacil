package com.reparafacil.reparafacil.utils

import android.content.Context
import android.util.LruCache
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.io.ObjectInputStream
import java.io.ObjectOutputStream
import java.io.Serializable

class CacheManager private constructor(private val context: Context) {
    
    companion object {
        @Volatile
        private var INSTANCE: CacheManager? = null
        
        fun getInstance(context: Context): CacheManager {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: CacheManager(context.applicationContext).also { INSTANCE = it }
            }
        }
        
        private const val CACHE_SIZE = 10 * 1024 * 1024 // 10MB
        private const val DISK_CACHE_DIR = "app_cache"
        private const val DEFAULT_EXPIRY_TIME = 24 * 60 * 60 * 1000L // 24 hours
    }
    
    // Memory cache for frequently accessed data
    private val memoryCache = LruCache<String, CacheEntry>(CACHE_SIZE)
    
    // Disk cache directory
    private val diskCacheDir = File(context.cacheDir, DISK_CACHE_DIR).apply {
        if (!exists()) mkdirs()
    }
    
    data class CacheEntry(
        val data: Any,
        val timestamp: Long,
        val expiryTime: Long = DEFAULT_EXPIRY_TIME
    ) : Serializable
    
    suspend fun put(key: String, data: Any, expiryTime: Long = DEFAULT_EXPIRY_TIME) {
        withContext(Dispatchers.IO) {
            val entry = CacheEntry(data, System.currentTimeMillis(), expiryTime)
            
            // Store in memory cache
            memoryCache.put(key, entry)
            
            // Store in disk cache for persistence
            try {
                val file = File(diskCacheDir, key.hashCode().toString())
                ObjectOutputStream(FileOutputStream(file)).use { oos ->
                    oos.writeObject(entry)
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
    
    suspend fun <T> get(key: String, clazz: Class<T>): T? {
        return withContext(Dispatchers.IO) {
            // Try memory cache first
            memoryCache.get(key)?.let { entry ->
                if (!isExpired(entry)) {
                    return@withContext entry.data as? T
                } else {
                    memoryCache.remove(key)
                }
            }
            
            // Try disk cache
            try {
                val file = File(diskCacheDir, key.hashCode().toString())
                if (file.exists()) {
                    ObjectInputStream(FileInputStream(file)).use { ois ->
                        val entry = ois.readObject() as CacheEntry
                        if (!isExpired(entry)) {
                            // Restore to memory cache
                            memoryCache.put(key, entry)
                            return@withContext entry.data as? T
                        } else {
                            file.delete()
                        }
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
            
            null
        }
    }
    
    suspend fun remove(key: String) {
        withContext(Dispatchers.IO) {
            memoryCache.remove(key)
            val file = File(diskCacheDir, key.hashCode().toString())
            if (file.exists()) {
                file.delete()
            }
        }
    }
    
    suspend fun clear() {
        withContext(Dispatchers.IO) {
            memoryCache.evictAll()
            diskCacheDir.listFiles()?.forEach { it.delete() }
        }
    }
    
    suspend fun clearExpired() {
        withContext(Dispatchers.IO) {
            // Clear expired entries from disk
            diskCacheDir.listFiles()?.forEach { file ->
                try {
                    ObjectInputStream(FileInputStream(file)).use { ois ->
                        val entry = ois.readObject() as CacheEntry
                        if (isExpired(entry)) {
                            file.delete()
                        }
                    }
                } catch (e: Exception) {
                    // If we can't read the file, delete it
                    file.delete()
                }
            }
            
            // Clear expired entries from memory
            val iterator = memoryCache.snapshot().iterator()
            while (iterator.hasNext()) {
                val (key, entry) = iterator.next()
                if (isExpired(entry)) {
                    memoryCache.remove(key)
                }
            }
        }
    }
    
    fun getCacheSize(): Long {
        return diskCacheDir.listFiles()?.sumOf { it.length() } ?: 0L
    }
    
    private fun isExpired(entry: CacheEntry): Boolean {
        return System.currentTimeMillis() - entry.timestamp > entry.expiryTime
    }
    
    // Specific cache methods for common data types
    suspend fun cacheGuides(guides: List<Any>) {
        put("guides_list", guides, 6 * 60 * 60 * 1000L) // 6 hours
    }
    
    suspend fun getCachedGuides(): List<Any>? {
        return get("guides_list", List::class.java) as? List<Any>
    }
    
    suspend fun cacheScripts(scripts: List<Any>) {
        put("scripts_list", scripts, 12 * 60 * 60 * 1000L) // 12 hours
    }
    
    suspend fun getCachedScripts(): List<Any>? {
        return get("scripts_list", List::class.java) as? List<Any>
    }
    
    suspend fun cacheForumPosts(posts: List<Any>) {
        put("forum_posts", posts, 30 * 60 * 1000L) // 30 minutes
    }
    
    suspend fun getCachedForumPosts(): List<Any>? {
        return get("forum_posts", List::class.java) as? List<Any>
    }
}