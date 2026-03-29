package com.example.latestnews.domain.model

data class ArticleData(
    val articleId: String,
    val title: String,
    val description: String?,
    val link: String,
    val imageUrl: String?,
    val sourceIconUrl: String?,
    val pubDate: String,
    val source: String,
    val category: List<String>?,
)