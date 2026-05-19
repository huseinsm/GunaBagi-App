package com.example.gunabagi_app.ui.catalog

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.gunabagi_app.data.Item
import com.example.gunabagi_app.data.ItemRequest
import com.example.gunabagi_app.data.SupabaseClient
import com.example.gunabagi_app.data.User
import io.github.jan.supabase.postgrest.from
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class ItemWithDonatur(
    val item: Item,
    val donaturName: String
)

sealed interface BrowseState {
    object Idle : BrowseState
    object Loading : BrowseState
    data class Success(val items: List<ItemWithDonatur>) : BrowseState
    data class Error(val message: String) : BrowseState
}

class BrowseCatalogViewModel : ViewModel() {
    private val _state = MutableStateFlow<BrowseState>(BrowseState.Idle)
    val state: StateFlow<BrowseState> = _state.asStateFlow()

    fun loadAllItems() {
        viewModelScope.launch {
            _state.value = BrowseState.Loading
            try {
                val items = SupabaseClient.client.from("items")
                    .select().decodeList<Item>()

                // Ambil nama donatur untuk setiap item yang unik
                val donaturIds = items.map { it.donaturId }.distinct()
                val nameMap = mutableMapOf<String, String>()
                for (id in donaturIds) {
                    try {
                        val user = SupabaseClient.client.from("users")
                            .select { filter { eq("id", id) } }
                            .decodeSingle<User>()
                        nameMap[id] = user.name
                    } catch (_: Exception) {
                        nameMap[id] = "Donatur"
                    }
                }

                val result = items.map { item ->
                    ItemWithDonatur(
                        item = item,
                        donaturName = nameMap[item.donaturId] ?: "Donatur"
                    )
                }

                _state.value = BrowseState.Success(result)
            } catch (e: Exception) {
                _state.value = BrowseState.Error(e.localizedMessage ?: "Gagal memuat barang")
            }
        }
    }

    suspend fun requestItem(itemId: Int, itemTitle: String, donaturId: String, pantiId: String, pantiName: String): Boolean {
        return try {
            val req = ItemRequest(
                itemId = itemId,
                itemTitle = itemTitle,
                donaturId = donaturId,
                pantiId = pantiId,
                pantiName = pantiName
            )
            SupabaseClient.client.from("item_requests").insert(req)
            true
        } catch (_: Exception) { false }
    }
}
