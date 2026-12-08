package com.example.ternakku.data.model

// Data yang dikirim ke backend saat user menekan tombol Login (POST /auth/login)
data class LoginRequest(
    val email: String,
    val password: String
)


