package com.garsontech.fluxlist.domain.usecase.auth

import com.garsontech.fluxlist.data.remote.FirebaseAuthDataSource
import javax.inject.Inject

class SignOutUseCase @Inject constructor(
    private val authDataSource: FirebaseAuthDataSource
) {
    operator fun invoke() {
        authDataSource.signOut()
    }
}
