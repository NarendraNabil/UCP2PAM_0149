package com.example.ternakku.ui.hewan

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ternakku.data.model.Hewan
import com.example.ternakku.data.model.HewanRequest
import com.example.ternakku.data.remote.ApiService
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

// Menyimpan seluruh state UI untuk fitur CRUDS Katalog Hewan
data class HewanUiState(
    val hewanList: List<Hewan> = emptyList(),
    val searchQuery: String = "",
    val selectedHewan: Hewan? = null,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val actionSuccess: Boolean = false,
    val isUnauthorized: Boolean = false // Bernilai true jika backend menolak token JWT (401/403)
) {
    // Fitur SEARCH (S pada CRUDS): menyaring daftar hewan berdasarkan nama atau jenis secara real-time
    val filteredList: List<Hewan>
        get() = if (searchQuery.isBlank()) {
            hewanList
        } else {
            hewanList.filter { hewan ->
                hewan.nama.contains(searchQuery, ignoreCase = true) ||
                    hewan.jenis.contains(searchQuery, ignoreCase = true)
            }
        }
}

// ViewModel MVVM untuk mengelola seluruh operasi Create, Read, Update, Delete, Search (CRUDS)
class HewanViewModel(
    private val apiService: ApiService
) : ViewModel() {

    private val _uiState = MutableStateFlow(HewanUiState())
    val uiState: StateFlow<HewanUiState> = _uiState.asStateFlow()

    // Mengubah kata kunci pencarian saat user mengetik di Search Bar
    fun onSearchQueryChange(query: String) {
        _uiState.value = _uiState.value.copy(searchQuery = query)
    }

    // READ: Mengambil seluruh data katalog hewan dari backend (GET /api/v1/hewan)
    fun loadAllHewan() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)
            try {
                val response = apiService.getAllHewan()
                when {
                    response.isSuccessful -> {
                        val list = response.body()?.data ?: emptyList()
                        _uiState.value = _uiState.value.copy(isLoading = false, hewanList = list)
                    }
                    // Jika kode 401/403 artinya middleware JWT menolak token (kadaluarsa/tidak valid)
                    response.code() == 401 || response.code() == 403 -> {
                        _uiState.value = _uiState.value.copy(isLoading = false, isUnauthorized = true)
                    }
                    else -> {
                        _uiState.value = _uiState.value.copy(
                            isLoading = false,
                            errorMessage = "Gagal memuat data hewan."
                        )
                    }
                }
            } catch (_: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = "Gagal terhubung ke server."
                )
            }
        }
    }

    // READ DETAIL: Mengambil 1 data hewan berdasarkan id (GET /api/v1/hewan/:id)
    fun loadHewanById(id: Int) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isLoading = true,
                errorMessage = null,
                selectedHewan = null
            )
            try {
                val response = apiService.getHewanById(id)
                when {
                    response.isSuccessful -> {
                        _uiState.value = _uiState.value.copy(
                            isLoading = false,
                            selectedHewan = response.body()?.data
                        )
                    }
                    response.code() == 401 || response.code() == 403 -> {
                        _uiState.value = _uiState.value.copy(isLoading = false, isUnauthorized = true)
                    }
                    else -> {
                        _uiState.value = _uiState.value.copy(
                            isLoading = false,
                            errorMessage = "Data hewan tidak ditemukan."
                        )
                    }
                }
            } catch (_: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = "Gagal terhubung ke server."
                )
            }
        }
    }

    // CREATE: Menambahkan hewan baru ke database lewat backend (POST /api/v1/hewan)
    fun createHewan(
        nama: String,
        jenis: String,
        tanggalLahir: String,
        hargaText: String,
        status: String
    ) {
        val harga = hargaText.toIntOrNull()
        if (nama.isBlank() || jenis.isBlank() || harga == null || harga <= 0) {
            _uiState.value = _uiState.value.copy(
                errorMessage = "Nama, jenis, dan harga (angka > 0) wajib diisi."
            )
            return
        }

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isLoading = true,
                errorMessage = null,
                actionSuccess = false
            )
            try {
                val request = HewanRequest(
                    nama = nama.trim(),
                    jenis = jenis.trim(),
                    tanggalLahir = tanggalLahir.trim().ifBlank { null },
                    harga = harga,
                    status = status
                )
                val response = apiService.createHewan(request)
                when {
                    response.isSuccessful -> {
                        _uiState.value = _uiState.value.copy(isLoading = false, actionSuccess = true)
                    }
                    response.code() == 401 || response.code() == 403 -> {
                        _uiState.value = _uiState.value.copy(isLoading = false, isUnauthorized = true)
                    }
                    else -> {
                        _uiState.value = _uiState.value.copy(
                            isLoading = false,
                            errorMessage = "Gagal menambah hewan. Periksa format tanggal (YYYY-MM-DD)."
                        )
                    }
                }
            } catch (_: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = "Gagal terhubung ke server."
                )
            }
        }
    }

    // UPDATE: Memperbarui data hewan yang sudah ada (PUT /api/v1/hewan/:id)
    fun updateHewan(
        id: Int,
        nama: String,
        jenis: String,
        tanggalLahir: String,
        hargaText: String,
        status: String
    ) {
        val harga = hargaText.toIntOrNull()
        if (nama.isBlank() || jenis.isBlank() || harga == null || harga <= 0) {
            _uiState.value = _uiState.value.copy(
                errorMessage = "Nama, jenis, dan harga (angka > 0) wajib diisi."
            )
            return
        }

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isLoading = true,
                errorMessage = null,
                actionSuccess = false
            )
            try {
                val request = HewanRequest(
                    nama = nama.trim(),
                    jenis = jenis.trim(),
                    tanggalLahir = tanggalLahir.trim().ifBlank { null },
                    harga = harga,
                    status = status
                )
                val response = apiService.updateHewan(id, request)
                when {
                    response.isSuccessful -> {
                        _uiState.value = _uiState.value.copy(isLoading = false, actionSuccess = true)
                    }
                    response.code() == 401 || response.code() == 403 -> {
                        _uiState.value = _uiState.value.copy(isLoading = false, isUnauthorized = true)
                    }
                    else -> {
                        _uiState.value = _uiState.value.copy(
                            isLoading = false,
                            errorMessage = "Gagal memperbarui data hewan."
                        )
                    }
                }
            } catch (_: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = "Gagal terhubung ke server."
                )
            }
        }
    }

    // DELETE: Menghapus data hewan berdasarkan id (DELETE /api/v1/hewan/:id)
    fun deleteHewan(id: Int) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isLoading = true,
                errorMessage = null,
                actionSuccess = false
            )
            try {
                val response = apiService.deleteHewan(id)
                when {
                    response.isSuccessful -> {
                        _uiState.value = _uiState.value.copy(isLoading = false, actionSuccess = true)
                    }
                    response.code() == 401 || response.code() == 403 -> {
                        _uiState.value = _uiState.value.copy(isLoading = false, isUnauthorized = true)
                    }
                    else -> {
                        _uiState.value = _uiState.value.copy(
                            isLoading = false,
                            errorMessage = "Gagal menghapus data hewan."
                        )
                    }
                }
            } catch (_: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = "Gagal terhubung ke server."
                )
            }
        }
    }

    // Membersihkan status pesan / actionSuccess setelah selesai navigasi
    fun clearStatus() {
        _uiState.value = _uiState.value.copy(
            errorMessage = null,
            actionSuccess = false,
            isUnauthorized = false
        )
    }
}
