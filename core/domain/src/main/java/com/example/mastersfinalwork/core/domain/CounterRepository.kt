package com.example.mastersfinalwork.core.domain

import kotlinx.coroutines.flow.Flow

interface CounterRepository {
    fun getCounter(): Flow<Int>
    suspend fun increment()
    suspend fun reset()
}
