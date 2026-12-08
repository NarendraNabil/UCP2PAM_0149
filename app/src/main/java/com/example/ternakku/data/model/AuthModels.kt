package com.example.ternakku.data.model

// Data yang dikirim ke backend saat user menekan tombol Login (POST /auth/login)
data class LoginRequest(
    val email: String,
    val password: String
)

// Representasi data user yang dikembalikan oleh backend
data class UserData(
    val id: String,
    val username: String,
    val email: String? = null
)


