package com.example.ternakku.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ternakku.data.local.TokenManager
import com.example.ternakku.ui.auth.AuthViewModel
import com.example.ternakku.ui.auth.LoginScreen
import com.example.ternakku.ui.auth.RegisterScreen
import com.example.ternakku.ui.hewan.DetailHewanScreen
import com.example.ternakku.ui.hewan.FormHewanScreen
import com.example.ternakku.ui.hewan.HewanViewModel
import com.example.ternakku.ui.hewan.HomeScreen

// Daftar nama rute (alamat halaman) yang dipakai oleh Navigation Compose
object Routes {
    const val LOGIN = "login"
    const val REGISTER = "register"
    const val HOME = "home"
    const val ADD = "add"
    const val DETAIL = "detail/{hewanId}"
    const val EDIT = "edit/{hewanId}"

    fun detail(hewanId: Int) = "detail/$hewanId"
    fun edit(hewanId: Int) = "edit/$hewanId"
}

@Composable
fun AppNavigation(
    tokenManager: TokenManager,
    authViewModel: AuthViewModel,
    hewanViewModel: HewanViewModel
) {
    // NavController bertugas mengatur perpindahan antar layar (navigate / popBackStack)
    val navController = rememberNavController()

    // Jika user sudah login (punya Token JWT), langsung buka Home; jika belum, buka Login
    val startDestination = if (tokenManager.isLoggedIn()) Routes.HOME else Routes.LOGIN

    // Fungsi bantuan Logout: hapus token lalu pindah ke Login dan bersihkan riwayat back stack
    val handleLogout: () -> Unit = {
        authViewModel.logout()
        navController.navigate(Routes.LOGIN) {
            popUpTo(0) { inclusive = true }
        }
    }

    // NavHost adalah wadah utama yang menampilkan layar sesuai rute aktif saat ini
    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {
        // 1. Halaman Login
        composable(Routes.LOGIN) {
            LoginScreen(
                viewModel = authViewModel,
                onLoginSuccess = {
                    // Pindah ke Home dan hapus Login dari back stack agar tombol Back tidak balik ke Login
                    navController.navigate(Routes.HOME) {
                        popUpTo(Routes.LOGIN) { inclusive = true }
                    }
                },
                onNavigateToRegister = {
                    navController.navigate(Routes.REGISTER)
                }
            )
        }

        // 2. Halaman Register
        composable(Routes.REGISTER) {
            RegisterScreen(
                viewModel = authViewModel,
                onRegisterSuccess = { navController.popBackStack() },
                onNavigateBackToLogin = { navController.popBackStack() }
            )
        }

        // 3. Halaman Utama (Daftar Hewan + Search)
        composable(Routes.HOME) {
            HomeScreen(
                username = tokenManager.getUsername(),
                viewModel = hewanViewModel,
                onAddClick = { navController.navigate(Routes.ADD) },
                onItemClick = { id -> navController.navigate(Routes.detail(id)) },
                onLogout = handleLogout
            )
        }

        // 4. Halaman Detail Hewan (menerima argumen hewanId bertipe Int dari rute)
        composable(
            route = Routes.DETAIL,
            arguments = listOf(navArgument("hewanId") { type = NavType.IntType })
        ) { backStackEntry ->
            val hewanId = backStackEntry.arguments?.getInt("hewanId") ?: return@composable
            DetailHewanScreen(
                hewanId = hewanId,
                viewModel = hewanViewModel,
                onBack = { navController.popBackStack() },
                onEditClick = { id -> navController.navigate(Routes.edit(id)) },
                onLogout = handleLogout
            )
        }

        // 5. Halaman Tambah Hewan (FormHewanScreen dengan hewanId = null)
        composable(Routes.ADD) {
            FormHewanScreen(
                hewanId = null,
                viewModel = hewanViewModel,
                onBack = { navController.popBackStack() },
                onLogout = handleLogout
            )
        }

        // 6. Halaman Edit Hewan (FormHewanScreen dengan hewanId dari argumen rute)
        composable(
            route = Routes.EDIT,
            arguments = listOf(navArgument("hewanId") { type = NavType.IntType })
        ) { backStackEntry ->
            val hewanId = backStackEntry.arguments?.getInt("hewanId") ?: return@composable
            FormHewanScreen(
                hewanId = hewanId,
                viewModel = hewanViewModel,
                onBack = { navController.popBackStack() },
                onLogout = handleLogout
            )
        }
    }
}
