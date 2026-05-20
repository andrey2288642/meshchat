package com.meshmessenger.core.common

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.retry

/**
 * Generic error types for the application
 */
sealed class ErrorType {
    object Network : ErrorType()
    object Auth : ErrorType()
    object Database : ErrorType()
    object Encryption : ErrorType()
    object Mesh : ErrorType()
    object Validation : ErrorType()
    object Unknown : ErrorType()
    
    data class WithMessage(val message: String, val cause: Throwable? = null) : ErrorType()
}

/**
 * Result wrapper for operations
 */
sealed class Result<out T> {
    data class Success<out T>(val data: T) : Result<T>()
    data class Failure(val error: ErrorType) : Result<Nothing>()
    
    fun isSuccess(): Boolean = this is Success
    fun isFailure(): Boolean = this is Failure
    
    fun getOrNull(): T? = when (this) {
        is Success -> data
        is Failure -> null
    }
    
    fun getOrThrow(): T = when (this) {
        is Success -> data
        is Failure -> throw when (error) {
            is ErrorType.Network -> java.net.ConnectException("Network error")
            is ErrorType.Auth -> SecurityException("Authentication failed")
            is ErrorType.Database -> IllegalStateException("Database error")
            is ErrorType.Encryption -> SecurityException("Encryption error")
            is ErrorType.Mesh -> IllegalStateException("Mesh network error")
            is ErrorType.Validation -> IllegalArgumentException("Validation error")
            is ErrorType.Unknown -> RuntimeException("Unknown error")
            is ErrorType.WithMessage -> RuntimeException(error.message, error.cause)
        }
    }
    
    fun <R> map(transform: (T) -> R): Result<R> = when (this) {
        is Success -> Success(transform(data))
        is Failure -> Failure(error)
    }
    
    fun fold(
        onSuccess: (T) -> Unit,
        onFailure: (ErrorType) -> Unit
    ) {
        when (this) {
            is Success -> onSuccess(data)
            is Failure -> onFailure(error)
        }
    }
    
    companion object {
        fun <T> success(data: T): Result<T> = Success(data)
        fun failure(error: ErrorType): Result<Nothing> = Failure(error)
        
        fun <T> fromThrowable(
            block: () -> T,
            errorMapper: (Throwable) -> ErrorType = { it.toErrorType() }
        ): Result<T> {
            return try {
                Success(block())
            } catch (e: Exception) {
                Failure(errorMapper(e))
            }
        }
    }
}

/**
 * Extension to convert Throwable to ErrorType
 */
fun Throwable.toErrorType(): ErrorType {
    return when (this) {
        is java.net.ConnectException,
        is java.net.UnknownHostException,
        is java.net.SocketTimeoutException -> ErrorType.Network
        is SecurityException -> ErrorType.Auth
        is IllegalArgumentException,
        is IllegalStateException -> ErrorType.Validation
        else -> ErrorType.WithMessage(message ?: "Unknown error", this)
    }
}

/**
 * Safe API call helper for suspending functions
 */
suspend fun <T> safeApiCall(
    apiCall: suspend () -> T,
    errorMapper: (Throwable) -> ErrorType = { it.toErrorType() }
): Result<T> {
    return try {
        Result.success(apiCall())
    } catch (e: Exception) {
        Result.failure(errorMapper(e))
    }
}

/**
 * Flow extension for safe collection with error handling
 */
fun <T> Flow<T>.safeFlow(
    onError: suspend (ErrorType) -> Unit = {}
): Flow<T> {
    return this
        .catch { e ->
            onError(e.toErrorType())
        }
        .retry { e ->
            // Retry on network errors up to 3 times
            e is java.net.ConnectException || 
            e is java.net.SocketTimeoutException
        }
}

/**
 * Resource wrapper for UI state
 */
data class Resource<out T>(
    val status: Status,
    val data: T? = null,
    val error: ErrorType? = null
) {
    enum class Status {
        LOADING,
        SUCCESS,
        ERROR,
        IDLE
    }
    
    companion object {
        fun <T> loading(): Resource<T> = Resource(Status.LOADING)
        fun <T> success(data: T): Resource<T> = Resource(Status.SUCCESS, data)
        fun <T> error(error: ErrorType, data: T? = null): Resource<T> = 
            Resource(Status.ERROR, data, error)
        fun <T> idle(): Resource<T> = Resource(Status.IDLE)
    }
}

/**
 * Constants used across the app
 */
object Constants {
    // Pagination
    const val PAGE_SIZE = 50
    const val INITIAL_PAGE = 1
    
    // Timeouts
    const val NETWORK_TIMEOUT_MS = 30_000L
    const val MESH_CONNECTION_TIMEOUT_MS = 10_000L
    const val FILE_TRANSFER_TIMEOUT_MS = 300_000L // 5 minutes
    
    // File limits
    const val MAX_FILE_SIZE_MESH = 10 * 1024 * 1024L // 10 MB for mesh
    const val MAX_FILE_SIZE_SERVER = 100 * 1024 * 1024L // 100 MB for server
    const val MAX_IMAGE_DIMENSION = 2048 // Max width/height for images
    
    // Mesh settings
    const val MESH_SCAN_INTERVAL_MS = 5_000L
    const val MESH_ADVERTISING_INTERVAL_MS = 10_000L
    const val MESH_TTL = 3 // Max hops for message routing
    
    // Sync settings
    const val SYNC_INTERVAL_MS = 60_000L // 1 minute
    const val MAX_PENDING_MESSAGES = 1000
    
    // Crypto settings
    const val KEY_REFRESH_INTERVAL_HOURS = 24
    const val ONE_TIME_PREKEY_COUNT = 100
    
    // Notification channels
    const val NOTIFICATION_CHANNEL_MESSAGES = "messages"
    const val NOTIFICATION_CHANNEL_MESH = "mesh"
    const val NOTIFICATION_CHANNEL_GENERAL = "general"
}

/**
 * Utility functions for string manipulation
 */
object StringUtils {
    
    /**
     * Format file size in human-readable format
     */
    fun formatFileSize(bytes: Long): String {
        return when {
            bytes < 1024 -> "$bytes B"
            bytes < 1024 * 1024 -> "${bytes / 1024} KB"
            bytes < 1024 * 1024 * 1024 -> "${bytes / (1024 * 1024)} MB"
            else -> "${bytes / (1024 * 1024 * 1024)} GB"
        }
    }
    
    /**
     * Format timestamp relative to now
     */
    fun formatRelativeTime(timestamp: kotlinx.datetime.Instant): String {
        val now = kotlinx.datetime.Clock.System.now()
        val diff = now - timestamp
        
        return when {
            diff.inWholeSeconds < 60 -> "Just now"
            diff.inWholeMinutes < 60 -> "${diff.inWholeMinutes}m ago"
            diff.inWholeHours < 24 -> "${diff.inWholeHours}h ago"
            diff.inWholeDays < 7 -> "${diff.inWholeDays}d ago"
            else -> timestamp.toString().take(10)
        }
    }
    
    /**
     * Generate a short fingerprint from a public key
     */
    fun generateFingerprint(publicKey: String): String {
        // Take first 16 chars and format as groups of 4
        return publicKey
            .replace(Regex("[^a-zA-Z0-9]"), "")
            .take(16)
            .chunked(4)
            .joinToString(" ")
            .uppercase()
    }
}
