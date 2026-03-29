package com.example.latestnews.presentation.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.latestnews.domain.model.ArticleData
import com.example.latestnews.domain.usecase.news.GetArticleByIdUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed class DetailUiState {
    object Loading : DetailUiState()
    data class Success(val article: ArticleData) : DetailUiState()
    data class Error(val message: String) : DetailUiState()
}

class DetailViewModel(
    private val getArticleByIdUseCase: GetArticleByIdUseCase,
    private val articleId: String
) : ViewModel() {

    private val _uiState = MutableStateFlow<DetailUiState>(DetailUiState.Loading)
    val uiState: StateFlow<DetailUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            try {
                val article = getArticleByIdUseCase(articleId)
                _uiState.value = if (article != null) DetailUiState.Success(article)
                                 else DetailUiState.Error("Article not found")
            } catch (e: Exception) {
                _uiState.value = DetailUiState.Error(e.message ?: "Failed to load article")
            }
        }
    }
}
