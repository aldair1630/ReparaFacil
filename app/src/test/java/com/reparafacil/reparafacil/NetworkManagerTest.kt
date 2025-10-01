package com.reparafacil.reparafacil

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkInfo
import com.reparafacil.reparafacil.services.NetworkManager
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mock
import org.mockito.Mockito.*
import org.mockito.junit.MockitoJUnitRunner
import org.junit.Assert.*
import kotlinx.coroutines.runBlocking

@RunWith(MockitoJUnitRunner::class)
class NetworkManagerTest {

    @Mock
    private lateinit var mockContext: Context
    
    @Mock
    private lateinit var mockConnectivityManager: ConnectivityManager
    
    @Mock
    private lateinit var mockNetworkInfo: NetworkInfo

    @Test
    fun testIsNetworkAvailable_whenConnected_returnsTrue() {
        // Given
        `when`(mockContext.getSystemService(Context.CONNECTIVITY_SERVICE))
            .thenReturn(mockConnectivityManager)
        `when`(mockConnectivityManager.activeNetworkInfo).thenReturn(mockNetworkInfo)
        `when`(mockNetworkInfo.isConnected).thenReturn(true)
        
        val networkManager = NetworkManager(mockContext)
        
        // When
        val result = networkManager.isNetworkAvailable()
        
        // Then
        assertTrue(result)
    }

    @Test
    fun testIsNetworkAvailable_whenDisconnected_returnsFalse() {
        // Given
        `when`(mockContext.getSystemService(Context.CONNECTIVITY_SERVICE))
            .thenReturn(mockConnectivityManager)
        `when`(mockConnectivityManager.activeNetworkInfo).thenReturn(mockNetworkInfo)
        `when`(mockNetworkInfo.isConnected).thenReturn(false)
        
        val networkManager = NetworkManager(mockContext)
        
        // When
        val result = networkManager.isNetworkAvailable()
        
        // Then
        assertFalse(result)
    }

    @Test
    fun testIsNetworkAvailable_whenNoActiveNetwork_returnsFalse() {
        // Given
        `when`(mockContext.getSystemService(Context.CONNECTIVITY_SERVICE))
            .thenReturn(mockConnectivityManager)
        `when`(mockConnectivityManager.activeNetworkInfo).thenReturn(null)
        
        val networkManager = NetworkManager(mockContext)
        
        // When
        val result = networkManager.isNetworkAvailable()
        
        // Then
        assertFalse(result)
    }

    @Test
    fun testGetNetworkType_whenWifi_returnsWifi() {
        // Given
        `when`(mockContext.getSystemService(Context.CONNECTIVITY_SERVICE))
            .thenReturn(mockConnectivityManager)
        `when`(mockConnectivityManager.activeNetworkInfo).thenReturn(mockNetworkInfo)
        `when`(mockNetworkInfo.type).thenReturn(ConnectivityManager.TYPE_WIFI)
        
        val networkManager = NetworkManager(mockContext)
        
        // When
        val result = networkManager.getNetworkType()
        
        // Then
        assertEquals("WiFi", result)
    }

    @Test
    fun testGetNetworkType_whenMobile_returnsMobile() {
        // Given
        `when`(mockContext.getSystemService(Context.CONNECTIVITY_SERVICE))
            .thenReturn(mockConnectivityManager)
        `when`(mockConnectivityManager.activeNetworkInfo).thenReturn(mockNetworkInfo)
        `when`(mockNetworkInfo.type).thenReturn(ConnectivityManager.TYPE_MOBILE)
        
        val networkManager = NetworkManager(mockContext)
        
        // When
        val result = networkManager.getNetworkType()
        
        // Then
        assertEquals("Mobile", result)
    }
}