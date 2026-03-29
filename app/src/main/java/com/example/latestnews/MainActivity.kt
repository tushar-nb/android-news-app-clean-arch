package com.example.latestnews

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.material3.Scaffold
import com.example.latestnews.presentation.navigation.NavGraph
import com.example.latestnews.ui.theme.LatestNewsTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            LatestNewsTheme {
                Scaffold{
                    NavGraph(it )
                }
            }
        }
    }
}
