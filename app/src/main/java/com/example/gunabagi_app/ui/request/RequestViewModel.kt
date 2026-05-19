package com.example.gunabagi_app.ui.request

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.gunabagi_app.data.SupabaseClient
import com.example.gunabagi_app.data.Request
import io.github.jan.supabase.postgrest.from
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface RequestState {
    object Idle : RequestState
    object Loading : RequestState
    data class Success(val requests: List<Request>) : RequestState
    data class Error(val message: String) : RequestState
}

class RequestViewModel : ViewModel() {
    private val _state = MutableStateFlow<RequestState>(RequestState.Idle)
    val state: StateFlow<RequestState> = _state.asStateFlow()

    fun loadRequests(pantiId: String) {
        viewModelScope.launch {
            _state.value = RequestState.Loading
            try {
                val requests = SupabaseClient.client.from("requests")
                    .select { filter { eq("panti_id", pantiId) } }
                    .decodeList<Request>()
                _state.value = RequestState.Success(requests)
            } catch (e: Exception) {
                _state.value = RequestState.Error(e.localizedMessage ?: "Gagal memuat kebutuhan")
            }
        }
    }

    fun addRequest(pantiId: String, itemName: String, quantity: Int, urgency: String) {
        viewModelScope.launch {
            try {
                val newReq = Request(
                    pantiId = pantiId,
                    itemName = itemName,
                    quantity = quantity,
                    urgencyLevel = urgency
                )
                SupabaseClient.client.from("requests").insert(newReq)
                loadRequests(pantiId)
            } catch (e: Exception) {
                _state.value = RequestState.Error(e.localizedMessage ?: "Gagal menambah kebutuhan")
            }
        }
    }

    fun deleteRequest(requestId: Int, pantiId: String) {
        viewModelScope.launch {
            try {
                SupabaseClient.client.from("requests").delete {
                    filter { eq("id", requestId) }
                }
                loadRequests(pantiId)
            } catch (e: Exception) {
                _state.value = RequestState.Error(e.localizedMessage ?: "Gagal menghapus")
            }
        }
    }
}
