package com.garsontech.fluxlist.domain.usecase.auth

import com.garsontech.fluxlist.data.remote.FirebaseAuthDataSource
import com.google.firebase.auth.FirebaseUser
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetAuthStateUseCase @Inject constructor(
    private val authDataSource: FirebaseAuthDataSource
) {
    operator fun invoke(): Flow<FirebaseUser?> {
        return authDataSource.authStateFlow()
    }
}
