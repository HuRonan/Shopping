package com.example.kmpminishopping.model

import kotlinx.serialization.Serializable

@Serializable
data class User(
    val userId: String,
    val username: String,
    val phoneNumber: String = "",
    val avatar: String = "",
    val createdAt: Long = 0L
)

sealed class AuthState {
    data object NotLoggedIn : AuthState()
    data object Loading : AuthState()
    data class LoggedIn(val user: User) : AuthState()
    data class Error(val message: String) : AuthState()
}
