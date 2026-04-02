package com.garsontech.fluxlist.domain.usecase.auth

import com.garsontech.fluxlist.data.remote.FirebaseAuthDataSource
import com.google.firebase.auth.FirebaseUser
import javax.inject.Inject

class SignUpUseCase @Inject constructor(
    private val authDataSource: FirebaseAuthDataSource
) {
    suspend operator fun invoke(email: String, password: String): Result<FirebaseUser> {
        return try {
            val user = authDataSource.signUp(email, password)
            if (user != null) Result.success(user)
            else Result.failure(Exception("Sign up failed"))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
