package com.reparafacil.reparafacil.security

import android.util.Patterns
import java.util.regex.Pattern

object InputValidator {
    
    private val SQL_INJECTION_PATTERN = Pattern.compile(
        "('|(\\-\\-)|(;)|(\\|)|(\\*)|(%)|(\\+)|(\\<)|(\\>)|(\\=)|(\\{)|(\\})|(\\[)|(\\]))",
        Pattern.CASE_INSENSITIVE
    )
    
    private val XSS_PATTERN = Pattern.compile(
        "<script[^>]*>.*?</script>|javascript:|on\\w+\\s*=",
        Pattern.CASE_INSENSITIVE or Pattern.DOTALL
    )
    
    private val HTML_TAG_PATTERN = Pattern.compile("<[^>]+>")
    
    fun validateEmail(email: String): ValidationResult {
        return when {
            email.isBlank() -> ValidationResult.Invalid("Email cannot be empty")
            !Patterns.EMAIL_ADDRESS.matcher(email).matches() -> 
                ValidationResult.Invalid("Invalid email format")
            email.length > 254 -> ValidationResult.Invalid("Email too long")
            containsSqlInjection(email) -> ValidationResult.Invalid("Invalid characters in email")
            else -> ValidationResult.Valid
        }
    }
    
    fun validatePassword(password: String): ValidationResult {
        return when {
            password.isBlank() -> ValidationResult.Invalid("Password cannot be empty")
            password.length < 8 -> ValidationResult.Invalid("Password must be at least 8 characters")
            password.length > 128 -> ValidationResult.Invalid("Password too long")
            !password.matches("^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@\$!%*?&])[A-Za-z\\d@\$!%*?&]{8,}$".toRegex()) ->
                ValidationResult.Invalid("Password must contain uppercase, lowercase, number and special character")
            containsSqlInjection(password) -> ValidationResult.Invalid("Invalid characters in password")
            else -> ValidationResult.Valid
        }
    }
    
    fun validateForumPost(content: String): ValidationResult {
        return when {
            content.isBlank() -> ValidationResult.Invalid("Post content cannot be empty")
            content.length > 5000 -> ValidationResult.Invalid("Post too long (max 5000 characters)")
            containsXSS(content) -> ValidationResult.Invalid("Post contains invalid content")
            containsSqlInjection(content) -> ValidationResult.Invalid("Post contains invalid characters")
            else -> ValidationResult.Valid
        }
    }
    
    fun validateUrl(url: String): ValidationResult {
        return when {
            url.isBlank() -> ValidationResult.Invalid("URL cannot be empty")
            !Patterns.WEB_URL.matcher(url).matches() -> ValidationResult.Invalid("Invalid URL format")
            !url.startsWith("https://") -> ValidationResult.Invalid("Only HTTPS URLs are allowed")
            containsXSS(url) -> ValidationResult.Invalid("URL contains invalid content")
            else -> ValidationResult.Valid
        }
    }
    
    fun validateFileName(fileName: String): ValidationResult {
        val allowedPattern = "^[a-zA-Z0-9._-]+\\.(sh|bat|ps1|py|txt)$".toRegex()
        return when {
            fileName.isBlank() -> ValidationResult.Invalid("File name cannot be empty")
            fileName.length > 255 -> ValidationResult.Invalid("File name too long")
            !fileName.matches(allowedPattern) -> 
                ValidationResult.Invalid("Invalid file name or extension")
            fileName.contains("..") -> ValidationResult.Invalid("Path traversal not allowed")
            else -> ValidationResult.Valid
        }
    }
    
    fun sanitizeHtml(input: String): String {
        return HTML_TAG_PATTERN.matcher(input).replaceAll("")
    }
    
    fun sanitizeForDatabase(input: String): String {
        return input.replace("'", "''")
            .replace("\"", "\\\"")
            .replace("\\", "\\\\")
    }
    
    private fun containsSqlInjection(input: String): Boolean {
        return SQL_INJECTION_PATTERN.matcher(input).find()
    }
    
    private fun containsXSS(input: String): Boolean {
        return XSS_PATTERN.matcher(input).find()
    }
    
    sealed class ValidationResult {
        object Valid : ValidationResult()
        data class Invalid(val message: String) : ValidationResult()
        
        fun isValid(): Boolean = this is Valid
        fun getErrorMessage(): String? = if (this is Invalid) message else null
    }
}