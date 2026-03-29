package com.example.latestnews.domain.usecase.news

import com.example.latestnews.domain.model.ArticleData
import com.example.latestnews.domain.repository.NewsRepository

class GetArticleByIdUseCase(private val repository: NewsRepository) {
    suspend operator fun invoke(id: String): ArticleData? = repository.getArticleById(id)
}
