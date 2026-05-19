package com.example.gunabagi_app.ui.requests

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.gunabagi_app.data.ItemRequest
import com.example.gunabagi_app.data.SupabaseClient
import io.github.jan.supabase.postgrest.from
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface IncomingRequestState {
    object Idle : IncomingRequestState
    object Loading : IncomingRequestState
    data class Success(val requests: List<ItemRequest>) : IncomingRequestState
    data class Error(val message: String) : IncomingRequestState
}

class IncomingRequestViewModel : ViewModel() {
    private val _state = MutableStateFlow<IncomingRequestState>(IncomingRequestState.Idle)
    val state: StateFlow<IncomingRequestState> = _state.asStateFlow()

    fun loadIncoming(donaturId: String) {
        viewModelScope.launch {
            _state.value = IncomingRequestState.Loading
            try {
                val requests = SupabaseClient.client.from("item_requests")
                    .select { filter { eq("donatur_id", donaturId) } }
                    .decodeList<ItemRequest>()
                _state.value = IncomingRequestState.Success(requests)
            } catch (e: Exception) {
                _state.value = IncomingRequestState.Error(e.localizedMessage ?: "Gagal memuat")
            }
        }
    }

    fun respond(requestId: Int, newStatus: String, donaturId: String) {
        viewModelScope.launch {
            try {
                SupabaseClient.client.from("item_requests").update(
                    mapOf("status" to newStatus)
                ) { filter { eq("id", requestId) } }
                loadIncoming(donaturId)
            } catch (e: Exception) {
                _state.value = IncomingRequestState.Error(e.localizedMessage ?: "Gagal memperbarui")
            }
        }
    }
}
