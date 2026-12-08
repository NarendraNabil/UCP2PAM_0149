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

// Respon dari backend jika Login berhasil: berisi pesan, token JWT, dan data user
data class LoginResponse(
    val message: String,
    val token: String,
    val user: UserData
)

// Data yang dikirim ke backend saat user mendaftar akun baru (POST /auth/register)
data class RegisterRequest(
    val username: String,
    val email: String,
    val password: String
)

// Respon dari backend setelah proses Register selesai
data class RegisterResponse(
    val message: String,
    val data: UserData? = null
)
