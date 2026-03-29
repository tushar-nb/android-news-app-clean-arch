package com.example.latestnews.presentation.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.latestnews.domain.model.ArticleData
import com.example.latestnews.domain.usecase.news.GetTopHeadlinesUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed class HomeUiState {
    object Loading : HomeUiState()
    data class Success(val articles: List<ArticleData>) : HomeUiState()
    data class Error(val message: String) : HomeUiState()
}

class HomeViewModel(
    private val getTopHeadlinesUseCase: GetTopHeadlinesUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow<HomeUiState>(HomeUiState.Loading)
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    private val _isRefreshing = MutableStateFlow(false)
    val isRefreshing: StateFlow<Boolean> = _isRefreshing.asStateFlow()

    init {
        loadArticles()
    }

    private fun loadArticles() {
        viewModelScope.launch {
            _uiState.value = HomeUiState.Loading
            try {
                _uiState.value = HomeUiState.Success(getTopHeadlinesUseCase())
            } catch (e: Exception) {
                _uiState.value = HomeUiState.Error(e.message ?: "Failed to load news")
            }
        }
    }

    fun refresh() {
        viewModelScope.launch {
            _isRefreshing.value = true
            try {
                _uiState.value = HomeUiState.Success(getTopHeadlinesUseCase(forceRefresh = true))
            } catch (e: Exception) {
                _uiState.value = HomeUiState.Error(e.message ?: "Failed to refresh news")
            } finally {
                _isRefreshing.value = false
            }
        }
    }
}
