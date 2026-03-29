package com.example.latestnews.data.remote.dto

import com.google.gson.annotations.SerializedName

data class NewsDataResponse(
    val status: String,
    val totalResults: Int,
    @SerializedName("results") val results: List<ArticleResultDto>,
    val nextPage: String?
)

data class ArticleResultDto(
    @SerializedName("article_id")  val articleId: String,
    val title: String?,
    val link: String?,
    val description: String?,
    @SerializedName("pubDate")     val pubDate: String?,
    @SerializedName("image_url")   val imageUrl: String?,
    @SerializedName("source_name") val sourceName: String?,
    @SerializedName("source_icon") val sourceIcon: String?,
    val category: List<String>?
)
