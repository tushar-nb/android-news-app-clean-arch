package com.example.latestnews.presentation.detail

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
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
import androidx.navigation.NavController
import coil3.compose.AsyncImage
import coil3.compose.rememberAsyncImagePainter
import com.example.latestnews.R
import com.example.latestnews.domain.model.ArticleData
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone

@Composable
fun DetailScreen(
    articleId: String,
    navController: NavController?,
    detailViewModel: DetailViewModel
) {
    val uiState by detailViewModel.uiState.collectAsState()

    Scaffold(
        topBar = {
            Row(
                modifier = Modifier
                    .background(Color.White)
                    .fillMaxWidth()
                    .padding(12.dp)
            ) {
                Icon(
                    Icons.Default.ArrowBack,
                    contentDescription = "back press",
                    modifier = Modifier
                        .clickable(
                            indication = null,
                            interactionSource = null,
                        ) {
                            navController?.popBackStack()
                        }
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.White)
                .padding(innerPadding),
            contentAlignment = Alignment.Center
        ) {
            when (val state = uiState) {
                is DetailUiState.Loading -> CircularProgressIndicator()
                is DetailUiState.Error -> Text(
                    text = state.message,
                    color = Color.Red,
                    modifier = Modifier.padding(16.dp)
                )
                is DetailUiState.Success -> ArticleDetail(article = state.article)
            }
        }
    }
}

@Composable
private fun ArticleDetail(article: ArticleData) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 12.dp)
    ) {
        AsyncImage(
            model = article.imageUrl ?: article.sourceIconUrl,
            contentDescription = "article image",
            error = rememberAsyncImagePainter(article.sourceIconUrl),
            modifier = Modifier
                .fillMaxWidth()
                .height(200.dp)
                .padding(4.dp)
                .clip(RoundedCornerShape(12.dp)),
        )

        article.category?.let { categories ->
            Text(
                text = if (categories.size > 1) "Categories: " else "Category: ",
                fontSize = 14.sp,
            )
            Row(
                modifier = Modifier
                    .padding(horizontal = 2.dp, vertical = 4.dp)
            ) {
                categories.forEach {
                    Text(
                        text = it.uppercase(),
                        fontSize = 16.sp,
                        modifier = Modifier
                            .padding(horizontal = 4.dp)
                            .background(colorResource(R.color.category_bg_color).copy(alpha = 0.3f), RoundedCornerShape(4.dp))
                            .padding(horizontal = 4.dp, vertical = 2.dp)
                    )
                }
            }

            Text(
                text = article.title,
                fontSize = 20.sp,
                fontWeight = FontWeight.Medium,
                modifier = Modifier
                    .padding(vertical = 8.dp)
            )
            Text(
                text = article.description.orEmpty(),
                fontSize = 16.sp,
                modifier = Modifier
                    .padding(vertical = 8.dp)
            )

            Spacer(modifier = Modifier.weight(1f))
            Text(
                text = "Published On:",
                fontSize = 14.sp,
            )
            Text(
                text = article.source.plus(", ${formatUtcToIst(article.pubDate)}"),
                fontWeight = FontWeight.Medium,
                modifier = Modifier
                    .padding(vertical = 2.dp)
            )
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
