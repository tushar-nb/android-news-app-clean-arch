package com.example.latestnews.data.repository

import com.example.latestnews.data.local.dao.UserDao
import com.example.latestnews.data.local.entity.UserEntity
import com.example.latestnews.domain.repository.AuthRepository
import java.security.MessageDigest

class AuthRepositoryImpl(private val userDao: UserDao) : AuthRepository {

    override suspend fun checkUserExists(): Boolean {
        return userDao.getUserCount() > 0
    }

    override suspend fun signUp(username: String, password: String) {
        userDao.insert(UserEntity(username = username, password = password.sha256()))
    }

    override suspend fun login(username: String, password: String): Boolean {
        val user = userDao.findByUsername(username)
        return user != null && user.password == password.sha256()
    }

    private fun String.sha256(): String {
        val digest = MessageDigest.getInstance("SHA-256")
        val hashBytes = digest.digest(this.toByteArray(Charsets.UTF_8))
        return hashBytes.joinToString("") { "%02x".format(it) }
    }
}
