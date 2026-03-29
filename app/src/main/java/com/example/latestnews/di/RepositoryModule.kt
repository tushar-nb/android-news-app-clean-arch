package com.example.latestnews.di

import com.example.latestnews.data.repository.AuthRepositoryImpl
import com.example.latestnews.data.repository.NewsRepositoryImpl
import com.example.latestnews.domain.repository.AuthRepository
import com.example.latestnews.domain.repository.NewsRepository
import com.example.latestnews.domain.usecase.auth.CheckUserExistsUseCase
import com.example.latestnews.domain.usecase.auth.LoginUseCase
import com.example.latestnews.domain.usecase.auth.SignUpUseCase
import com.example.latestnews.domain.usecase.news.GetArticleByIdUseCase
import com.example.latestnews.domain.usecase.news.GetTopHeadlinesUseCase
import com.example.latestnews.presentation.auth.login.LoginViewModel
import com.example.latestnews.presentation.auth.signup.SignUpViewModel
import com.example.latestnews.presentation.detail.DetailViewModel
import com.example.latestnews.presentation.home.HomeViewModel
import com.example.latestnews.presentation.splash.SplashViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val repositoryModule = module {
    // Repositories
    single<AuthRepository> { AuthRepositoryImpl(get()) }
    single<NewsRepository> { NewsRepositoryImpl(get(), get()) }

    // Use Cases
    factory { CheckUserExistsUseCase(get()) }
    factory { SignUpUseCase(get()) }
    factory { LoginUseCase(get()) }
    factory { GetTopHeadlinesUseCase(get()) }
    factory { GetArticleByIdUseCase(get()) }

    // ViewModels
    viewModel { SplashViewModel(get()) }
    viewModel { LoginViewModel(get()) }
    viewModel { SignUpViewModel(get()) }
    viewModel { HomeViewModel(get()) }
    viewModel { params -> DetailViewModel(get(), params.get()) }
}
