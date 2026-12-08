package com.example.ternakku.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ternakku.data.local.TokenManager
import com.example.ternakku.data.model.LoginRequest
import com.example.ternakku.data.model.RegisterRequest
import com.example.ternakku.data.remote.ApiService
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

// Menyimpan kondisi (state) tampilan untuk halaman Login & Register
data class AuthUiState(
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val registerSuccess: Boolean = false,
    val isLoggedIn: Boolean = false
)

// ViewModel dalam pola MVVM: bertugas menjalankan logika Auth & memanggil API, lalu mengirim hasilnya ke UI
class AuthViewModel(
    private val apiService: ApiService,
    private val tokenManager: TokenManager
) : ViewModel() {

    // StateFlow bersifat reaktif: setiap nilainya berubah, UI Compose otomatis ikut ter-update
    private val _uiState = MutableStateFlow(
        AuthUiState(isLoggedIn = tokenManager.isLoggedIn())
    )
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    fun login(email: String, password: String) {
        if (email.isBlank() || password.isBlank()) {
            _uiState.value = _uiState.value.copy(errorMessage = "Email dan password wajib diisi")
            return
        }

        // viewModelScope.launch menjalankan proses jaringan di background agar UI tidak freeze
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)
            try {
                val response = apiService.login(LoginRequest(email.trim(), password))
                val body = response.body()
                if (response.isSuccessful && body != null) {
                    // Simpan Token JWT ke SharedPreferences agar bisa dipakai di semua request hewan
                    tokenManager.saveSession(body.token, body.user.username)
                    _uiState.value = _uiState.value.copy(isLoading = false, isLoggedIn = true)
                } else {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        errorMessage = "Login gagal. Periksa kembali email dan password."
                    )
                }
            } catch (_: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = "Gagal terhubung ke server. Pastikan backend sudah berjalan."
                )
            }
        }
    }

    fun register(username: String, email: String, password: String) {
        // Validasi sederhana sesuai aturan di backend (auth.validation.js)
        when {
            username.isBlank() || email.isBlank() || password.isBlank() -> {
                _uiState.value = _uiState.value.copy(errorMessage = "Semua kolom wajib diisi")
                return
            }
            username.length < 3 || username.contains(" ") -> {
                _uiState.value = _uiState.value.copy(
                    errorMessage = "Username minimal 3 karakter dan tanpa spasi"
                )
                return
            }
            password.length < 8 -> {
                _uiState.value = _uiState.value.copy(errorMessage = "Password minimal 8 karakter")
                return
            }
        }

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isLoading = true,
                errorMessage = null,
                registerSuccess = false
            )
            try {
                val response = apiService.register(
                    RegisterRequest(username.trim(), email.trim(), password)
                )
                if (response.isSuccessful) {
                    _uiState.value = _uiState.value.copy(isLoading = false, registerSuccess = true)
                } else {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        errorMessage = "Registrasi gagal. Email atau username mungkin sudah dipakai."
                    )
                }
            } catch (_: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = "Gagal terhubung ke server. Pastikan backend sudah berjalan."
                )
            }
        }
    }

    // Menghapus token JWT lokal dan mengembalikan status ke belum login
    fun logout() {
        tokenManager.clearSession()
        _uiState.value = AuthUiState(isLoggedIn = false)
    }

    // Membersihkan pesan error / status register saat berpindah halaman
    fun clearStatus() {
        _uiState.value = _uiState.value.copy(errorMessage = null, registerSuccess = false)
    }
}
