package com.example.gunabagi_app

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.example.gunabagi_app.ui.auth.AuthScreen
import com.example.gunabagi_app.ui.auth.AuthViewModel
import com.example.gunabagi_app.ui.theme.GunaBagiAppTheme

class MainActivity : ComponentActivity() {

    // Inisialisasi AuthViewModel menggunakan delegasi viewModels()
    private val authViewModel: AuthViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            // Bungkus dengan Theme bawaan Android Studio agar desain Material 3 aktif
            GunaBagiAppTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    // Panggil AuthScreen yang sudah kita buat
                    AuthScreen(
                        viewModel = authViewModel,
                        onAuthSuccess = { role ->
                            // Sementara waktu, karena halaman dashboard donatur/panti belum dibuat,
                            // kita tampilkan Toast penanda terlebih dahulu untuk mengetes apakah alur berhasil.
                            Toast.makeText(
                                this,
                                "Login Sukses sebagai: ${role.uppercase()}",
                                Toast.LENGTH_LONG
                            ).show()

                            // NANTI DI SINI: Tempat kalian menaruh logika NavHost untuk pindah
                            // ke halaman Haidar (jika donatur) atau halaman Ferry (jika panti).
                        }
                    )
                }
            }
        }
    }
}