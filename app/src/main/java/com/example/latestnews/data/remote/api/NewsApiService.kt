package com.example.latestnews.data.remote.api

import com.example.latestnews.data.remote.dto.NewsDataResponse
import retrofit2.http.GET
import retrofit2.http.Query

interface NewsApiService {
    @GET("latest")
    suspend fun getLatestNews(
        @Query("apikey") apikey: String,
        @Query("language") language: String = "en"
    ): NewsDataResponse

    @GET("latest")
    suspend fun getArticleById(
        @Query("apikey") apikey: String,
        @Query("id") id: String
    ): NewsDataResponse
}
