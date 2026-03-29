package com.example.latestnews.domain.usecase.auth

import com.example.latestnews.domain.repository.AuthRepository

class LoginUseCase(private val authRepository: AuthRepository) {
    suspend operator fun invoke(username: String, password: String): Boolean =
        authRepository.login(username, password)
}
