package com.example.latestnews.presentation.splash

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.latestnews.domain.usecase.auth.CheckUserExistsUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

sealed class SplashUiState {
    object Loading : SplashUiState()
    object UserExists : SplashUiState()
    object NoUser : SplashUiState()
}

class SplashViewModel(
    private val checkUserExistsUseCase: CheckUserExistsUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow<SplashUiState>(SplashUiState.Loading)
    val uiState: StateFlow<SplashUiState> = _uiState

    init {
        checkUser()
    }

    private fun checkUser() {
        viewModelScope.launch {
            val exists = checkUserExistsUseCase()
            _uiState.value = if (exists) SplashUiState.UserExists else SplashUiState.NoUser
        }
    }
}
