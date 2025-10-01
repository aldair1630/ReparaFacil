package com.reparafacil.reparafacil.security

import android.content.Context
import android.content.SharedPreferences
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import kotlinx.coroutines.tasks.await

class AuthManager(private val context: Context) {
    
    private val firebaseAuth = FirebaseAuth.getInstance()
    private val masterKey = MasterKey.Builder(context)
        .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
        .build()
    
    private val encryptedPrefs: SharedPreferences = EncryptedSharedPreferences.create(
        context,
        "secure_prefs",
        masterKey,
        EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
        EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
    )
    
    fun getCurrentUser(): FirebaseUser? = firebaseAuth.currentUser
    
    fun isUserLoggedIn(): Boolean = getCurrentUser() != null
    
    suspend fun signInAnonymously(): Result<FirebaseUser> {
        return try {
            val result = firebaseAuth.signInAnonymously().await()
            result.user?.let { user ->
                saveUserSession(user.uid)
                Result.success(user)
            } ?: Result.failure(Exception("Failed to create anonymous user"))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    suspend fun signInWithEmailAndPassword(email: String, password: String): Result<FirebaseUser> {
        return try {
            if (!isValidEmail(email)) {
                return Result.failure(Exception("Invalid email format"))
            }
            
            val result = firebaseAuth.signInWithEmailAndPassword(email, password).await()
            result.user?.let { user ->
                saveUserSession(user.uid)
                Result.success(user)
            } ?: Result.failure(Exception("Sign in failed"))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    suspend fun createUserWithEmailAndPassword(email: String, password: String): Result<FirebaseUser> {
        return try {
            if (!isValidEmail(email) || !isValidPassword(password)) {
                return Result.failure(Exception("Invalid email or password format"))
            }
            
            val result = firebaseAuth.createUserWithEmailAndPassword(email, password).await()
            result.user?.let { user ->
                saveUserSession(user.uid)
                Result.success(user)
            } ?: Result.failure(Exception("Account creation failed"))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    fun signOut() {
        firebaseAuth.signOut()
        clearUserSession()
    }
    
    private fun saveUserSession(userId: String) {
        encryptedPrefs.edit()
            .putString("user_id", userId)
            .putLong("login_time", System.currentTimeMillis())
            .apply()
    }
    
    private fun clearUserSession() {
        encryptedPrefs.edit().clear().apply()
    }
    
    private fun isValidEmail(email: String): Boolean {
        return android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()
    }
    
    private fun isValidPassword(password: String): Boolean {
        // Password must be at least 8 characters with uppercase, lowercase, number, and special char
        val passwordPattern = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@\$!%*?&])[A-Za-z\\d@\$!%*?&]{8,}$"
        return password.matches(passwordPattern.toRegex())
    }
    
    fun isPremiumUser(): Boolean {
        return encryptedPrefs.getBoolean("is_premium", false)
    }
    
    fun setPremiumStatus(isPremium: Boolean) {
        encryptedPrefs.edit().putBoolean("is_premium", isPremium).apply()
    }
}