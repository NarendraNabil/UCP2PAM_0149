package com.example.ternakku.data.local

import android.content.Context

// Kelas untuk menyimpan sesi login (Token JWT & username) secara lokal di HP menggunakan SharedPreferences
class TokenManager(context: Context) {
    // Membuka penyimpanan lokal privat milik aplikasi bernama "ternakku_prefs"
    private val prefs = context.getSharedPreferences("ternakku_prefs", Context.MODE_PRIVATE)

    // Dipanggil saat Login berhasil untuk menyimpan token JWT dan nama user
    fun saveSession(token: String, username: String) {
        prefs.edit()
            .putString(KEY_TOKEN, token)
            .putString(KEY_USERNAME, username)
            .apply() // apply() menyimpan data di background agar tidak membuat UI macet
    }

    // Mengambil token JWT yang tersimpan (akan disisipkan ke Header Authorization oleh Retrofit)
    fun getToken(): String? = prefs.getString(KEY_TOKEN, null)

    // Mengambil username untuk ditampilkan di sapaan halaman Home
    fun getUsername(): String = prefs.getString(KEY_USERNAME, "Peternak") ?: "Peternak"

    // Mengecek apakah user sudah login (jika token tidak kosong, berarti sudah login)
    fun isLoggedIn(): Boolean = !getToken().isNullOrBlank()

    // Menghapus semua data sesi saat user menekan tombol Logout
    fun clearSession() {
        prefs.edit().clear().apply()
    }

    companion object {
        private const val KEY_TOKEN = "jwt_token"
        private const val KEY_USERNAME = "username"
    }
}
