package com.meshmessenger.domain.usecase

import com.meshmessenger.domain.model.User
import com.meshmessenger.domain.repository.AuthRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

/**
 * Use case to get current authenticated user
 */
class GetCurrentUserId @Inject constructor(
    private val authRepository: AuthRepository
) {
    operator fun invoke(): Flow<String?> {
        return authRepository.currentUser
            .collectAsFlow { it?.id }
    }
}

/**
 * Use case to check if user is authenticated
 */
class IsUserAuthenticated @Inject constructor(
    private val authRepository: AuthRepository
) {
    operator fun invoke(): Boolean {
        return authRepository.isAuthenticated()
    }
}

/**
 * Use case to register a new user
 */
class RegisterUser @Inject constructor(
    private val authRepository: AuthRepository
) {
    suspend operator fun invoke(email: String, password: String, displayName: String?): Result<User> {
        // Validate email
        if (!isValidEmail(email)) {
            return Result.failure(IllegalArgumentException("Invalid email address"))
        }
        
        // Validate password
        if (password.length < 8) {
            return Result.failure(IllegalArgumentException("Password must be at least 8 characters"))
        }
        
        return authRepository.register(email, password, displayName)
    }
    
    private fun isValidEmail(email: String): Boolean {
        return android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()
    }
}

/**
 * Use case to login user
 */
class LoginUser @Inject constructor(
    private val authRepository: AuthRepository
) {
    suspend operator fun invoke(email: String, password: String): Result<User> {
        return authRepository.login(email, password)
    }
}

/**
 * Use case to logout user
 */
class LogoutUser @Inject constructor(
    private val authRepository: AuthRepository
) {
    suspend operator fun invoke(): Result<Unit> {
        return authRepository.logout()
    }
}

/**
 * Use case to send password reset email
 */
class SendPasswordResetEmail @Inject constructor(
    private val authRepository: AuthRepository
) {
    suspend operator fun invoke(email: String): Result<Unit> {
        return authRepository.sendPasswordResetEmail(email)
    }
}

/**
 * Use case to update user profile
 */
class UpdateUserProfile @Inject constructor(
    private val authRepository: AuthRepository
) {
    suspend operator fun invoke(displayName: String?, avatarUrl: String?): Result<User> {
        return authRepository.updateProfile(displayName, avatarUrl)
    }
}

/**
 * Use case to delete user account
 */
class DeleteUserAccount @Inject constructor(
    private val authRepository: AuthRepository
) {
    suspend operator fun invoke(): Result<Unit> {
        return authRepository.deleteAccount()
    }
}

// Helper extension to transform Flow
private fun <T, R> Flow<T>.collectAsFlow(transform: suspend (T) -> R): Flow<R> = 
    kotlinx.coroutines.flow.map { transform(it) }
