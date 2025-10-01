package com.reparafacil.reparafacil.utils

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.widget.ImageView
import androidx.lifecycle.LifecycleCoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.InputStream
import java.net.HttpURLConnection
import java.net.URL
import java.util.concurrent.ConcurrentHashMap

class LazyLoadingManager private constructor() {
    
    companion object {
        @Volatile
        private var INSTANCE: LazyLoadingManager? = null
        
        fun getInstance(): LazyLoadingManager {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: LazyLoadingManager().also { INSTANCE = it }
            }
        }
        
        private const val MAX_IMAGE_SIZE = 1024 * 1024 // 1MB
        private const val BITMAP_SAMPLE_SIZE = 2
    }
    
    private val imageCache = ConcurrentHashMap<String, Bitmap>()
    private val loadingJobs = ConcurrentHashMap<String, Job>()
    
    fun loadImage(
        url: String,
        imageView: ImageView,
        lifecycleScope: LifecycleCoroutineScope,
        placeholder: Int? = null,
        errorDrawable: Int? = null
    ) {
        // Set placeholder if provided
        placeholder?.let { imageView.setImageResource(it) }
        
        // Check cache first
        imageCache[url]?.let { cachedBitmap ->
            imageView.setImageBitmap(cachedBitmap)
            return
        }
        
        // Cancel previous loading job for this ImageView
        val tag = imageView.tag as? String
        tag?.let { loadingJobs[it]?.cancel() }
        
        // Create new loading job
        val jobKey = "${url}_${System.currentTimeMillis()}"
        imageView.tag = jobKey
        
        val job = lifecycleScope.launch {
            try {
                val bitmap = loadBitmapFromUrl(url)
                bitmap?.let {
                    // Cache the bitmap
                    imageCache[url] = it
                    
                    // Set image only if this ImageView is still showing this URL
                    if (imageView.tag == jobKey) {
                        imageView.setImageBitmap(it)
                    }
                } ?: run {
                    // Show error drawable if loading failed
                    if (imageView.tag == jobKey) {
                        errorDrawable?.let { imageView.setImageResource(it) }
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
                if (imageView.tag == jobKey) {
                    errorDrawable?.let { imageView.setImageResource(it) }
                }
            } finally {
                loadingJobs.remove(jobKey)
            }
        }
        
        loadingJobs[jobKey] = job
    }
    
    private suspend fun loadBitmapFromUrl(url: String): Bitmap? {
        return withContext(Dispatchers.IO) {
            try {
                val connection = URL(url).openConnection() as HttpURLConnection
                connection.connectTimeout = 10000
                connection.readTimeout = 15000
                connection.doInput = true
                connection.connect()
                
                if (connection.responseCode == HttpURLConnection.HTTP_OK) {
                    val inputStream: InputStream = connection.inputStream
                    val options = BitmapFactory.Options().apply {
                        inJustDecodeBounds = true
                    }
                    
                    // First decode to get dimensions
                    BitmapFactory.decodeStream(inputStream, null, options)
                    inputStream.close()
                    
                    // Calculate sample size
                    options.inSampleSize = calculateInSampleSize(options)
                    options.inJustDecodeBounds = false
                    
                    // Decode with sample size
                    val newConnection = URL(url).openConnection() as HttpURLConnection
                    newConnection.connectTimeout = 10000
                    newConnection.readTimeout = 15000
                    newConnection.doInput = true
                    newConnection.connect()
                    
                    val bitmap = BitmapFactory.decodeStream(
                        newConnection.inputStream,
                        null,
                        options
                    )
                    
                    newConnection.disconnect()
                    bitmap
                } else {
                    connection.disconnect()
                    null
                }
            } catch (e: Exception) {
                e.printStackTrace()
                null
            }
        }
    }
    
    private fun calculateInSampleSize(options: BitmapFactory.Options): Int {
        val height = options.outHeight
        val width = options.outWidth
        var inSampleSize = 1
        
        if (height > MAX_IMAGE_SIZE || width > MAX_IMAGE_SIZE) {
            val halfHeight = height / 2
            val halfWidth = width / 2
            
            while ((halfHeight / inSampleSize) >= MAX_IMAGE_SIZE &&
                (halfWidth / inSampleSize) >= MAX_IMAGE_SIZE
            ) {
                inSampleSize *= BITMAP_SAMPLE_SIZE
            }
        }
        
        return inSampleSize
    }
    
    fun clearCache() {
        imageCache.clear()
    }
    
    fun cancelAllJobs() {
        loadingJobs.values.forEach { it.cancel() }
        loadingJobs.clear()
    }
    
    fun getCacheSize(): Int {
        return imageCache.size
    }
    
    fun removeCachedImage(url: String) {
        imageCache.remove(url)
    }
}

// Extension function for easier usage
fun ImageView.loadImageLazy(
    url: String,
    lifecycleScope: LifecycleCoroutineScope,
    placeholder: Int? = null,
    errorDrawable: Int? = null
) {
    LazyLoadingManager.getInstance().loadImage(
        url = url,
        imageView = this,
        lifecycleScope = lifecycleScope,
        placeholder = placeholder,
        errorDrawable = errorDrawable
    )
}