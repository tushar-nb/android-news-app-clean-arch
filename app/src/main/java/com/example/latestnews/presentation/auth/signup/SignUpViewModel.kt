package com.example.latestnews.presentation.auth.signup

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.latestnews.domain.usecase.auth.SignUpUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

sealed class SignUpUiState {
    object Idle : SignUpUiState()
    object Loading : SignUpUiState()
    object Success : SignUpUiState()
    data class Error(val message: String) : SignUpUiState()
}

class SignUpViewModel(
    private val signUpUseCase: SignUpUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow<SignUpUiState>(SignUpUiState.Idle)
    val uiState: StateFlow<SignUpUiState> = _uiState

    fun signUp(username: String, password: String, confirmPassword: String) {
        if (username.isBlank() || password.isBlank()) {
            _uiState.value = SignUpUiState.Error("Username and password cannot be empty")
            return
        }
        if (password != confirmPassword) {
            _uiState.value = SignUpUiState.Error("Passwords do not match")
            return
        }
        viewModelScope.launch {
            _uiState.value = SignUpUiState.Loading
            signUpUseCase(username, password)
            _uiState.value = SignUpUiState.Success
        }
    }

    fun resetState() {
        _uiState.value = SignUpUiState.Idle
    }
}
