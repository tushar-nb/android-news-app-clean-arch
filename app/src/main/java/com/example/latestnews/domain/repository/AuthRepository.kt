package com.example.latestnews.domain.repository

interface AuthRepository {
    suspend fun checkUserExists(): Boolean
    suspend fun signUp(username: String, password: String)
    suspend fun login(username: String, password: String): Boolean
}
