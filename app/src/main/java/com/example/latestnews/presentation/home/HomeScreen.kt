package com.example.latestnews.presentation.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import coil3.compose.rememberAsyncImagePainter
import com.example.latestnews.R
import com.example.latestnews.domain.model.ArticleData
import org.koin.androidx.compose.koinViewModel
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    navigateToArticleDetails: (String) -> Unit,
    homeViewModel: HomeViewModel = koinViewModel()
) {
    val uiState by homeViewModel.uiState.collectAsState()
    val isRefreshing by homeViewModel.isRefreshing.collectAsState()

    Scaffold(
        topBar = {
            Row(
                modifier = Modifier
                    .background(colorResource(R.color.header_bg))
                    .fillMaxWidth()
                    .padding(12.dp)
            ) {
                Text(
                    text = "Latest News",
                    fontSize = 20.sp,
                    color = colorResource(R.color.header_text_color),
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .padding(horizontal = 12.dp)
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .background(Color.White),
            contentAlignment = Alignment.Center
        ) {
            when (val state = uiState) {
                is HomeUiState.Loading -> CircularProgressIndicator()
                is HomeUiState.Error -> Text(
                    text = state.message,
                    color = Color.Red,
                    modifier = Modifier.padding(16.dp)
                )
                is HomeUiState.Success -> PullToRefreshBox(
                    isRefreshing = isRefreshing,
                    onRefresh = { homeViewModel.refresh() },
                    modifier = Modifier.fillMaxSize()
                ) {
                    ArticleList(
                        articles = state.articles,
                        navigateToArticleDetails = navigateToArticleDetails
                    )
                }
            }
        }
    }
}

@Composable
private fun ArticleList(
    articles: List<ArticleData>,
    navigateToArticleDetails: (String) -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        items(articles) { article ->
            Card(
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors().copy(
                    containerColor = colorResource(R.color.sky_blue_bg)
                ),
                elevation = CardDefaults.elevatedCardElevation(),
                modifier = Modifier
                    .padding(8.dp)
                    .fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .padding(8.dp)
                ) {
                    AsyncImage(
                        model = article.imageUrl,
                        contentDescription = "article image",
                        error = rememberAsyncImagePainter(article.sourceIconUrl),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(100.dp)
                            .padding(4.dp)
                            .clip(RoundedCornerShape(12.dp)),
                    )
                    if (article.category != null) {
                        Row(
                            modifier = Modifier
                                .background(
                                    colorResource(R.color.category_bg_color),
                                    RoundedCornerShape(8.dp)
                                )
                                .padding(horizontal = 12.dp),
                            horizontalArrangement = Arrangement.Center
                        ) {
                            article.category.forEach {
                                Text(
                                    text = it.uppercase(),
                                    color = Color.White,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium
                                )
                                if (article.category.last() != it) {
                                    Text(
                                        text = " | ",
                                        color = Color.White,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Medium
                                    )
                                }
                            }
                        }
                    }

                    Text(
                        text = article.title,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier
                            .padding(vertical = 8.dp)
                    )

                    article.description?.let {
                        Text(
                            text = it,
                            maxLines = 2,
                            fontWeight = FontWeight.Normal,
                            fontSize = 14.sp,
                            modifier = Modifier
                                .padding(vertical = 8.dp)
                        )
                    }

                    Row {
                        Text(
                            text = "Source: " + article.source,
                            fontSize = 12.sp,
                            color = Color.Gray
                        )
                        Text(
                            text = " | " + formatUtcToIst(article.pubDate),
                            fontSize = 12.sp,
                            color = Color.Gray
                        )
                        Spacer(modifier = Modifier.weight(1f))
                        Text(
                            text = "Read more...",
                            color = colorResource(R.color.hyper_link_text_color),
                            fontSize = 13.sp,
                            modifier = Modifier
                                .clickable(
                                    indication = null,
                                    interactionSource = null,
                                ) {
                                    navigateToArticleDetails(article.articleId)
                                }
                        )
                    }
                }
            }
        }
    }
}

private fun formatUtcToIst(utcDateString: String): String {
    val inputFormat = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).apply {
        timeZone = TimeZone.getTimeZone("UTC")
    }
    val date = inputFormat.parse(utcDateString) ?: return ""
    val ist = TimeZone.getTimeZone("Asia/Kolkata")
    val time = SimpleDateFormat("hh:mm a", Locale.getDefault()).apply { timeZone = ist }.format(date).uppercase()
    val day  = SimpleDateFormat("dd-MMM-yyyy", Locale.getDefault()).apply { timeZone = ist }.format(date).uppercase()
    return "$time | $day"
}
