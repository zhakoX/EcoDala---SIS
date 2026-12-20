package com.ecodala.core.data.repository

import com.ecodala.core.domain.model.EcoUser
import com.ecodala.core.domain.model.SocialAuthProvider
import com.ecodala.core.domain.repository.AuthRepository
import com.ecodala.core.analytics.EcoAnalytics
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.UserProfileChangeRequest
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.tasks.await

class FirebaseAuthRepository(private val auth: FirebaseAuth?, private val analytics: EcoAnalytics, private val push: com.ecodala.core.notifications.PushRegistration?) : AuthRepository {
    override fun currentUser(): EcoUser? = auth?.currentUser?.toEcoUser()

    override suspend fun login(email: String, password: String) = request {
        val user = checkNotNull(it.signInWithEmailAndPassword(email.trim(), password).await().user)
        push?.sync()
        analytics.accountEvent("eco_sign_in")
        user.toEcoUser()
    }

    override suspend fun register(fullName: String, email: String, password: String) = request {
        val user = checkNotNull(it.createUserWithEmailAndPassword(email.trim(), password).await().user)
        // Firebase has already created the account. Account setup is recoverable from Profile.
        finishRegistrationStep { user.updateProfile(UserProfileChangeRequest.Builder().setDisplayName(fullName.trim()).build()).await() }
        finishRegistrationStep { user.sendEmailVerification().await() }
        push?.sync()
        analytics.accountEvent("eco_sign_up")
        user.toEcoUser()
    }

    override suspend fun resendVerification(): Result<Unit> = request {
        val user = checkNotNull(it.currentUser)
        user.reload().await()
        if (!user.isEmailVerified) user.sendEmailVerification().await()
        Unit
    }

    private suspend fun finishRegistrationStep(action: suspend () -> Unit) {
        try {
            kotlinx.coroutines.withTimeoutOrNull(5000) { action() }
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (_: Exception) {
            // The verification screen can retry delivery using the signed-in account.
        }
    }

    override suspend fun socialLogin(provider: SocialAuthProvider): Result<EcoUser> =
        Result.failure(IllegalStateException("This sign-in provider has not been configured."))

    override suspend fun resetPassword(email: String): Result<Unit> = request {
        it.sendPasswordResetEmail(email.trim()).await()
        Unit
    }

    override suspend fun updateProfile(name: String, email: String): Result<Unit> = request {
        val user = checkNotNull(it.currentUser)
        if (user.email != email) user.verifyBeforeUpdateEmail(email).await()
        user.updateProfile(UserProfileChangeRequest.Builder().setDisplayName(name).build()).await()
        Unit
    }

    override suspend fun logout() {
        try {
            push?.unregister()
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (_: Exception) {
            // A network failure must not keep the local user signed in.
        } finally {
            auth?.signOut()
        }
    }

    private suspend fun <T> request(action: suspend (FirebaseAuth) -> T): Result<T> {
        val client = auth ?: return Result.failure(IllegalStateException("Firebase has not been configured for this installation."))
        return try {
            Result.success(action(client))
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (error: Exception) {
            val message = when (error) {
                is FirebaseNetworkException -> "Check your internet connection and try again."
                is FirebaseAuthUserCollisionException -> "An account with this email already exists."
                else -> "The account request could not be completed. Check your details and try again."
            }
            Result.failure(IllegalStateException(message))
        }
    }

    private fun FirebaseUser.toEcoUser() = EcoUser(
        id = uid, fullName = displayName.orEmpty(), email = email.orEmpty(),
        ecoPoints = 0, globalRank = 0, level = 0, joinedAt = ""
    )
}
