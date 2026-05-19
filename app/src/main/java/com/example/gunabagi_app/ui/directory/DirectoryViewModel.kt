package com.example.gunabagi_app.ui.directory

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.gunabagi_app.data.Request
import com.example.gunabagi_app.data.SupabaseClient
import com.example.gunabagi_app.data.User
import io.github.jan.supabase.postgrest.from
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class OrphanageInfo(
    val pantiId: String,
    val name: String,
    val email: String,
    val phoneNumber: String?,
    val description: String = "Panti Asuhan",
    val address: String = "-",
    val headcount: Int = 0,
    val requests: List<Request> = emptyList()
)

sealed interface DirectoryState {
    object Idle : DirectoryState
    object Loading : DirectoryState
    data class Success(val list: List<OrphanageInfo>) : DirectoryState
    data class Error(val message: String) : DirectoryState
}

class DirectoryViewModel : ViewModel() {
    private val _state = MutableStateFlow<DirectoryState>(DirectoryState.Idle)
    val state: StateFlow<DirectoryState> = _state.asStateFlow()

    fun loadOrphanages() {
        viewModelScope.launch {
            _state.value = DirectoryState.Loading
            try {
                // 1. Ambil SEMUA user dengan role "panti"
                val pantiUsers = SupabaseClient.client.from("users")
                    .select { filter { eq("role", "panti") } }
                    .decodeList<User>()

                Log.d("DirectoryVM", "Found ${pantiUsers.size} panti users")

                // 2. Ambil SEMUA requests
                val allRequests = try {
                    SupabaseClient.client.from("requests")
                        .select()
                        .decodeList<Request>()
                } catch (e: Exception) {
                    Log.w("DirectoryVM", "Gagal ambil requests: ${e.message}")
                    emptyList()
                }
                Log.d("DirectoryVM", "Found ${allRequests.size} total requests")

                // 3. Group requests by panti_id
                val requestsByPanti = allRequests.groupBy { it.pantiId }

                // 4. Buat daftar info panti
                val result = pantiUsers.map { user ->
                    OrphanageInfo(
                        pantiId = user.id,
                        name = user.name,
                        email = user.email,
                        phoneNumber = user.phoneNumber,
                        requests = requestsByPanti[user.id] ?: emptyList()
                    )
                }
                _state.value = DirectoryState.Success(result)
            } catch (e: Exception) {
                _state.value = DirectoryState.Error(e.localizedMessage ?: "Gagal memuat direktori")
            }
        }
    }

    fun donateRequest(requestId: Int) {
        viewModelScope.launch {
            try {
                SupabaseClient.client.from("requests").delete {
                    filter { eq("id", requestId) }
                }
                // Reload setelah hapus
                loadOrphanages()
            } catch (e: Exception) {
                Log.w("DirectoryVM", "Gagal donasi: ${e.message}")
            }
        }
    }
}
