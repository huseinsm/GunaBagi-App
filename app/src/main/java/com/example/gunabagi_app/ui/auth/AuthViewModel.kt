package com.example.gunabagi_app.ui.auth


import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.gunabagi_app.data.SupabaseClient
import com.example.gunabagi_app.data.User
import io.github.jan.supabase.gotrue.auth
import io.github.jan.supabase.gotrue.providers.builtin.Email
import io.github.jan.supabase.postgrest.from
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

// State untuk memantau kondisi UI (Loading, Sukses, atau Error)
sealed interface AuthState {
    object Idle : AuthState
    object Loading : AuthState
    data class Success(val user: User) : AuthState
    data class Error(val message: String) : AuthState
}

class AuthViewModel : ViewModel() {

    private val _authState = MutableStateFlow<AuthState>(AuthState.Idle)
    val authState: StateFlow<AuthState> = _authState.asStateFlow()

    // Menyimpan userId dan nama dari user yang sedang login
    var currentUserId: String? = null
        private set
    var currentUserName: String? = null
        private set

    // 1. FUNGSI REGISTER (VERSI PERBAIKAN)
    fun register(email: String, password: String, nama: String, role: String, telepon: String) {
        viewModelScope.launch {
            _authState.value = AuthState.Loading
            try {
                // SignUp ke Supabase Auth
                val registeredUser = SupabaseClient.client.auth.signUpWith(Email) {
                    this.email = email
                    this.password = password
                }

                // Ambil User ID: coba dari hasil registrasi dulu, lalu fallback ke current session
                val userId: String = registeredUser?.id?.takeIf { it.isNotBlank() }
                    ?: SupabaseClient.client.auth.currentUserOrNull()?.id
                    ?: SupabaseClient.client.auth.currentSessionOrNull()?.user?.id
                    ?: throw Exception("Gagal mendapatkan User ID setelah registrasi")

                // Buat objek user untuk ditulis ke tabel publik 'users'
                val newUser = User(
                    id = userId,
                    role = role,
                    name = nama,
                    email = email,
                    phoneNumber = telepon
                )

                // Insert profile ke tabel 'users' di Supabase
                SupabaseClient.client.from("users").insert(newUser)

                currentUserId = userId
                currentUserName = newUser.name
                _authState.value = AuthState.Success(newUser)
            } catch (e: Exception) {
                val errorMsg = when {
                    e.message?.contains("User already registered") == true ->
                        "Email sudah terdaftar, gunakan email lain"
                    e.message?.contains("Password should be") == true ->
                        "Password minimal 6 karakter"
                    e.message?.contains("Unable to validate") == true ->
                        "Koneksi ke server gagal, cek SUPABASE_URL dan SUPABASE_KEY"
                    else -> e.localizedMessage ?: "Terjadi kesalahan saat Register"
                }
                _authState.value = AuthState.Error(errorMsg)
            }
        }
    }

    // 2. FUNGSI LOGIN
    fun login(email: String, password: String) {
        viewModelScope.launch {
            _authState.value = AuthState.Loading
            try {
                // Login ke Supabase Auth
                SupabaseClient.client.auth.signInWith(Email) {
                    this.email = email
                    this.password = password
                }

                // Jika login sukses, ambil data user dari tabel 'users' berdasarkan ID yang sedang login
                val currentAuthId = SupabaseClient.client.auth.currentUserOrNull()?.id
                    ?: throw Exception("User tidak ditemukan")

                val userProfile = SupabaseClient.client.from("users")
                    .select {
                        filter { eq("id", currentAuthId) }
                    }.decodeSingle<User>()

                currentUserId = currentAuthId
                currentUserName = userProfile.name
                _authState.value = AuthState.Success(userProfile)
            } catch (e: Exception) {
                _authState.value = AuthState.Error(e.localizedMessage ?: "Email atau Password salah")
            }
        }
    }

    // 3. FUNGSI LOGOUT
    fun logout() {
        viewModelScope.launch {
            try {
                SupabaseClient.client.auth.signOut()
            } catch (_: Exception) { }
            _authState.value = AuthState.Idle
        }
    }

    // Reset state kembali ke awal
    fun resetState() {
        _authState.value = AuthState.Idle
    }
}
