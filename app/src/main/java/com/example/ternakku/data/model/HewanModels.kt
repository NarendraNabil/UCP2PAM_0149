package com.example.ternakku.data.model

import com.google.gson.annotations.SerializedName

// Model utama satu item hewan ternak, sesuai dengan kolom tabel Hewan di database MySQL
data class Hewan(
    val id: Int,
    val nama: String,
    val jenis: String,
    // @SerializedName mencocokkan nama key JSON "tanggal_lahir" (snake_case) ke variabel Kotlin "tanggalLahir" (camelCase)
    @SerializedName("tanggal_lahir")
    val tanggalLahir: String? = null,
    val harga: Int,
    val status: String = "tersedia" // Nilai dari backend: "tersedia" atau "terjual"
)

// Data yang dikirim ke backend saat Tambah (POST) atau Edit (PUT) hewan (tanpa id karena id diatur backend)
data class HewanRequest(
    val nama: String,
    val jenis: String,
    @SerializedName("tanggal_lahir")
    val tanggalLahir: String? = null,
    val harga: Int,
    val status: String = "tersedia"
)

// Respon backend saat mengambil daftar semua hewan (GET /hewan)
data class HewanListResponse(
    val success: Boolean,
    val message: String,
    val data: List<Hewan> = emptyList()
)

// Respon backend saat mengambil 1 hewan, menambah, atau mengedit hewan
data class HewanDetailResponse(
    val success: Boolean,
    val message: String,
    val data: Hewan? = null
)

// Respon sederhana (dipakai saat hapus hewan / DELETE /hewan/:id)
data class BasicResponse(
    val success: Boolean = false,
    val message: String = ""
)
