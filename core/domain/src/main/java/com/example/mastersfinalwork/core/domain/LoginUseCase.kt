package com.example.mastersfinalwork.core.domain

import com.example.mastersfinalwork.core.common.Result
import javax.inject.Inject

class LoginUseCase @Inject constructor(
    private val authRepository: AuthRepository
) {
    suspend operator fun invoke(email: String): Result<UserSession> {
        if (email.isBlank() || !email.contains("@")) {
            return Result.Error(IllegalArgumentException("Invalid email address"))
        }
        return authRepository.login(email)
    }
}
