package com.example.mastersfinalwork.core.network

import retrofit2.http.Body
import retrofit2.http.POST

interface AuthApiService {
    @POST("auth/login")
    suspend fun login(@Body body: Map<String, String>): AuthResponseDto
}
