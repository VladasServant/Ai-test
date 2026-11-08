package com.example.mastersfinalwork.core.data

import com.example.mastersfinalwork.core.common.Result
import com.example.mastersfinalwork.core.domain.AuthRepository
import com.example.mastersfinalwork.core.domain.UserSession
import com.example.mastersfinalwork.core.network.AuthApiService
import kotlinx.coroutines.delay
import javax.inject.Inject

class AuthRepositoryImpl @Inject constructor(
    private val authApiService: AuthApiService
) : AuthRepository {

    override suspend fun login(email: String): Result<UserSession> {
        return try {
            // Simulated authentication call
            delay(500)
            Result.Success(UserSession(email = email, isAuthenticated = true))
        } catch (e: Exception) {
            Result.Error(e)
        }
    }

    override suspend fun logout() {
        delay(300)
    }
}
