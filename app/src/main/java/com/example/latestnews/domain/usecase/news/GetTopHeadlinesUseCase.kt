package com.example.latestnews.domain.usecase.news

import com.example.latestnews.domain.model.ArticleData
import com.example.latestnews.domain.repository.NewsRepository

class GetTopHeadlinesUseCase(private val newsRepository: NewsRepository) {
    suspend operator fun invoke(forceRefresh: Boolean = false): List<ArticleData> =
        newsRepository.getTopHeadlines(forceRefresh)
}
