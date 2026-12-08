package com.example.ternakku

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.remember
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ternakku.data.local.TokenManager
import com.example.ternakku.data.remote.RetrofitClient
import com.example.ternakku.ui.auth.AuthViewModel
import com.example.ternakku.ui.hewan.HewanViewModel
import com.example.ternakku.ui.navigation.AppNavigation
import com.example.ternakku.ui.theme.TernakkuTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            TernakkuTheme {
                // Inisialisasi penyimpanan Token JWT dan Retrofit API sekali saja (diingat oleh remember)
                val tokenManager = remember { TokenManager(applicationContext) }
                val apiService = remember { RetrofitClient.create(tokenManager) }

                // Membuat ViewModel melalui lifecycle-viewmodel-compose agar data aman saat layar diputar
                val authViewModel: AuthViewModel = viewModel {
                    AuthViewModel(apiService = apiService, tokenManager = tokenManager)
                }
                val hewanViewModel: HewanViewModel = viewModel {
                    HewanViewModel(apiService = apiService)
                }

                // Menjalankan sistem navigasi utama aplikasi (Login -> Home -> Detail / Form)
                AppNavigation(
                    tokenManager = tokenManager,
                    authViewModel = authViewModel,
                    hewanViewModel = hewanViewModel
                )
            }
        }
    }
}
