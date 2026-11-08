package com.example.mastersfinalwork.core.domain

import com.example.mastersfinalwork.core.common.Result

interface AuthRepository {
    suspend fun login(email: String): Result<UserSession>
    suspend fun logout()
}
