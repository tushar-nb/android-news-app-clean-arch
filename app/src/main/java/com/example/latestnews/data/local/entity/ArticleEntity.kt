package com.example.latestnews.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "articles")
data class ArticleEntity(
    @PrimaryKey val articleId: String,
    val title: String,
    val description: String?,
    val link: String,
    val imageUrl: String?,
    val sourceIconUrl: String?,
    val pubDate: String,
    val source: String,
    val category: String?,       // stored as comma-separated string
    val fetchedAt: Long = System.currentTimeMillis()
)
