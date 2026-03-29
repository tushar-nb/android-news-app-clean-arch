package com.example.latestnews.presentation.navigation

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.latestnews.presentation.auth.login.LoginScreen
import com.example.latestnews.presentation.auth.signup.SignUpScreen
import com.example.latestnews.presentation.detail.DetailScreen
import com.example.latestnews.presentation.detail.DetailViewModel
import com.example.latestnews.presentation.home.HomeScreen
import com.example.latestnews.presentation.splash.SplashScreen
import org.koin.androidx.compose.koinViewModel
import org.koin.core.parameter.parametersOf

@Composable
fun NavGraph(innerPadding: PaddingValues, navController: NavHostController = rememberNavController()) {
    NavHost(
        navController = navController,
        startDestination = Screen.Splash.route,
        modifier = Modifier
            .padding(innerPadding)
    ) {
        composable(Screen.Splash.route) {
            SplashScreen(navController = navController)
        }
        composable(Screen.Login.route) {
            LoginScreen(navController = navController)
        }
        composable(Screen.SignUp.route) {
            SignUpScreen(navController = navController)
        }
        composable(Screen.Home.route) {
            HomeScreen(
                navigateToArticleDetails = { articleId ->
                    navController.navigate(Screen.Detail.createRoute(articleId))
                }
            )
        }
        composable(
            route = Screen.Detail.route,
            arguments = listOf(navArgument("articleId") { type = NavType.StringType })
        ) { backStackEntry ->
            val articleId = backStackEntry.arguments?.getString("articleId") ?: ""
            val viewModel: DetailViewModel = koinViewModel(parameters = { parametersOf(articleId) })
            DetailScreen(articleId = articleId, navController = navController, detailViewModel = viewModel)
        }
    }
}
