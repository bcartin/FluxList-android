package com.garsontech.fluxlist.domain.usecase.auth

import com.garsontech.fluxlist.data.remote.FirebaseAuthDataSource
import javax.inject.Inject

class ResetPasswordUseCase @Inject constructor(
    private val authDataSource: FirebaseAuthDataSource
) {
    suspend operator fun invoke(email: String): Result<Unit> {
        return try {
            authDataSource.resetPassword(email)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
