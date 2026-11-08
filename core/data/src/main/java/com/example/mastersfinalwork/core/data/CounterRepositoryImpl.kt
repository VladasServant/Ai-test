package com.example.mastersfinalwork.core.data

import com.example.mastersfinalwork.core.domain.CounterRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import javax.inject.Inject

class CounterRepositoryImpl @Inject constructor() : CounterRepository {

    private val counterFlow = MutableStateFlow(0)

    override fun getCounter(): Flow<Int> = counterFlow.asStateFlow()

    override suspend fun increment() {
        counterFlow.update { it + 1 }
    }

    override suspend fun reset() {
        counterFlow.value = 0
    }
}
