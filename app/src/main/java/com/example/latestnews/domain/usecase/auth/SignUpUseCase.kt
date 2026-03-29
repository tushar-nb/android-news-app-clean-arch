package com.example.latestnews.domain.usecase.auth

import com.example.latestnews.domain.repository.AuthRepository

class SignUpUseCase(private val authRepository: AuthRepository) {
    suspend operator fun invoke(username: String, password: String) =
        authRepository.signUp(username, password)
}
