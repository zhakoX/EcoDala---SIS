package com.ecodala.core.domain.repository

import com.ecodala.core.domain.model.EcoUser
import com.ecodala.core.domain.model.SocialAuthProvider

interface AuthRepository {
    suspend fun updateProfile(name: String, email: String): Result<Unit> =
        Result.failure(UnsupportedOperationException("Profile editing is unavailable."))

    fun currentUser(): EcoUser? = null
    suspend fun resetPassword(email: String): Result<Unit> =
        Result.failure(UnsupportedOperationException("Password reset is unavailable."))

    suspend fun resendVerification(): Result<Unit> =
        Result.failure(UnsupportedOperationException("Email verification is unavailable."))

    suspend fun login(email: String, password: String): Result<EcoUser>
    suspend fun register(fullName: String, email: String, password: String): Result<EcoUser>
    suspend fun socialLogin(provider: SocialAuthProvider): Result<EcoUser>
    suspend fun logout()
}
