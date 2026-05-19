package com.example.gunabagi_app.ui.catalog

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.gunabagi_app.data.SupabaseClient
import com.example.gunabagi_app.data.Item
import io.github.jan.supabase.postgrest.from
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface CatalogState {
    object Idle : CatalogState
    object Loading : CatalogState
    data class Success(val items: List<Item>) : CatalogState
    data class Error(val message: String) : CatalogState
}

class CatalogViewModel : ViewModel() {
    private val _state = MutableStateFlow<CatalogState>(CatalogState.Idle)
    val state: StateFlow<CatalogState> = _state.asStateFlow()

    fun loadItems(userId: String) {
        viewModelScope.launch {
            _state.value = CatalogState.Loading
            try {
                val items = SupabaseClient.client.from("items")
                    .select { filter { eq("donatur_id", userId) } }
                    .decodeList<Item>()
                _state.value = CatalogState.Success(items)
            } catch (e: Exception) {
                _state.value = CatalogState.Error(e.localizedMessage ?: "Gagal memuat katalog")
            }
        }
    }

    fun addItem(userId: String, title: String, description: String) {
        viewModelScope.launch {
            try {
                val newItem = Item(
                    donaturId = userId,
                    title = title,
                    description = description
                )
                SupabaseClient.client.from("items").insert(newItem)
                loadItems(userId)
            } catch (e: Exception) {
                _state.value = CatalogState.Error(e.localizedMessage ?: "Gagal menambah item")
            }
        }
    }

    fun deleteItem(itemId: Int, userId: String) {
        viewModelScope.launch {
            try {
                SupabaseClient.client.from("items").delete {
                    filter { eq("id", itemId) }
                }
                loadItems(userId)
            } catch (e: Exception) {
                _state.value = CatalogState.Error(e.localizedMessage ?: "Gagal menghapus item")
            }
        }
    }
}
