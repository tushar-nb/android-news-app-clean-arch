package com.example.latestnews.domain.repository

import com.example.latestnews.domain.model.ArticleData

interface NewsRepository {
    suspend fun getTopHeadlines(forceRefresh: Boolean = false): List<ArticleData>
    suspend fun getArticleById(id: String): ArticleData?
}
