package com.example.ternakku.data.remote

import com.example.ternakku.data.local.TokenManager
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

// Object singleton untuk membangun koneksi HTTP (Retrofit) ke server backend Node.js
object RetrofitClient {

    // 10.0.2.2 adalah alamat khusus Android Emulator untuk mengakses localhost komputer.
    // Jika pakai HP fisik, ganti dengan IP Wi-Fi laptopmu (contoh: http://192.168.1.10:3000/api/v1/)
    private const val BASE_URL = "http://10.0.2.2:3000/api/v1/"

    fun create(tokenManager: TokenManager): ApiService {
        // Interceptor berjalan otomatis di SETIAP request sebelum dikirim ke server.
        // Tugasnya menyisipkan Header "Authorization: Bearer <token>" agar lolos middleware JWT backend.
        val authInterceptor = Interceptor { chain ->
            val token = tokenManager.getToken()
            val requestBuilder = chain.request().newBuilder()
            if (!token.isNullOrBlank()) {
                requestBuilder.addHeader("Authorization", "Bearer $token")
            }
            chain.proceed(requestBuilder.build())
        }

        // Logging interceptor menampilkan detail request & response di Logcat (membantu saat debugging)
        val loggingInterceptor = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        }

        // Menggabungkan kedua interceptor ke dalam HTTP client (OkHttp)
        val client = OkHttpClient.Builder()
            .addInterceptor(authInterceptor)
            .addInterceptor(loggingInterceptor)
            .build()

        // Membangun instance Retrofit dengan Gson untuk otomatis mengubah JSON <-> objek Kotlin
        return Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ApiService::class.java)
    }
}
