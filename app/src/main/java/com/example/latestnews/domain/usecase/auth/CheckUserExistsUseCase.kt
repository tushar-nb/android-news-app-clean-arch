package com.example.latestnews.domain.usecase.auth

import com.example.latestnews.domain.repository.AuthRepository

class CheckUserExistsUseCase(private val authRepository: AuthRepository) {
    suspend operator fun invoke(): Boolean = authRepository.checkUserExists()
}
