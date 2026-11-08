package com.example.mastersfinalwork.core.domain

import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetCounterUseCase @Inject constructor(
    private val counterRepository: CounterRepository
) {
    operator fun invoke(): Flow<Int> = counterRepository.getCounter()
}
