package com.example.latestnews.data.repository

import com.example.latestnews.BuildConfig
import com.example.latestnews.data.local.dao.ArticleDao
import com.example.latestnews.data.local.entity.ArticleEntity
import com.example.latestnews.data.remote.api.NewsApiService
import com.example.latestnews.data.remote.dto.ArticleResultDto
import com.example.latestnews.domain.model.ArticleData
import com.example.latestnews.domain.repository.NewsRepository

class NewsRepositoryImpl(
    private val apiService: NewsApiService,
    private val articleDao: ArticleDao
) : NewsRepository {

    private val cacheExpiryMs = 15 * 60 * 1000L // 15 minutes

    override suspend fun getTopHeadlines(forceRefresh: Boolean): List<ArticleData> {
        if (!forceRefresh) {
            val lastFetch = articleDao.getLatestFetchTime() ?: 0L
            val cacheValid = System.currentTimeMillis() - lastFetch < cacheExpiryMs
            if (cacheValid) {
                val cached = articleDao.getAll()
                if (cached.isNotEmpty()) return cached.map { it.toArticleData() }
            }
        }
        val response = apiService.getLatestNews(apikey = BuildConfig.NEWS_DATA_IO_API_KEY)
        val entities = response.results.map { it.toArticleEntity() }
        articleDao.clearAll()
        articleDao.insertAll(entities)
        return entities.map { it.toArticleData() }
    }

    override suspend fun getArticleById(id: String): ArticleData? {
        articleDao.getById(id)?.let { return it.toArticleData() }
        val response = apiService.getArticleById(apikey = BuildConfig.NEWS_DATA_IO_API_KEY, id = id)
        val entity = response.results.firstOrNull()?.toArticleEntity() ?: return null
        articleDao.insert(entity)
        return entity.toArticleData()
    }

    private fun ArticleResultDto.toArticleEntity() = ArticleEntity(
        articleId = articleId,
        title = title.orEmpty(),
        description = description,
        link = link.orEmpty(),
        imageUrl = imageUrl,
        sourceIconUrl = sourceIcon,
        pubDate = pubDate.orEmpty(),
        source = sourceName.orEmpty(),
        category = category?.joinToString(","),
        fetchedAt = System.currentTimeMillis()
    )

    private fun ArticleEntity.toArticleData() = ArticleData(
        articleId = articleId,
        title = title,
        description = description,
        link = link,
        imageUrl = imageUrl,
        sourceIconUrl = sourceIconUrl,
        pubDate = pubDate,
        source = source,
        category = category?.split(",")?.filter { it.isNotEmpty() }
    )
}
