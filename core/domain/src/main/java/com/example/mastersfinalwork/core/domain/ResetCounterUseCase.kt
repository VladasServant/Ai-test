package com.example.mastersfinalwork.core.domain

import javax.inject.Inject

class ResetCounterUseCase @Inject constructor(
    private val counterRepository: CounterRepository
) {
    suspend operator fun invoke() = counterRepository.reset()
}
