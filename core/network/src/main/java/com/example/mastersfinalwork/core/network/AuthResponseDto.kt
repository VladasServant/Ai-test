package com.example.mastersfinalwork.core.network

import kotlinx.serialization.Serializable

@Serializable
data class AuthResponseDto(
    val email: String,
    val token: String
)
