package com.example.latestnews.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.latestnews.data.local.entity.ArticleEntity

@Dao
interface ArticleDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(articles: List<ArticleEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(article: ArticleEntity)

    @Query("SELECT * FROM articles ORDER BY fetchedAt DESC")
    suspend fun getAll(): List<ArticleEntity>

    @Query("SELECT * FROM articles WHERE articleId = :id LIMIT 1")
    suspend fun getById(id: String): ArticleEntity?

    @Query("DELETE FROM articles")
    suspend fun clearAll()

    @Query("SELECT MAX(fetchedAt) FROM articles")
    suspend fun getLatestFetchTime(): Long?
}
