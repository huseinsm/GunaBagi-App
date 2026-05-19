package com.example.gunabagi_app.ui.testimonial

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.gunabagi_app.data.SupabaseClient
import com.example.gunabagi_app.data.Testimonial
import io.github.jan.supabase.postgrest.from
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface TestimonialState {
    object Idle : TestimonialState
    object Loading : TestimonialState
    data class Success(val testimonials: List<Testimonial>) : TestimonialState
    data class Error(val message: String) : TestimonialState
}

class TestimonialViewModel : ViewModel() {
    private val _state = MutableStateFlow<TestimonialState>(TestimonialState.Idle)
    val state: StateFlow<TestimonialState> = _state.asStateFlow()

    fun loadTestimonials() {
        viewModelScope.launch {
            _state.value = TestimonialState.Loading
            try {
                val testimonials = SupabaseClient.client.from("testimonials")
                    .select().decodeList<Testimonial>()
                _state.value = TestimonialState.Success(testimonials)
            } catch (e: Exception) {
                _state.value = TestimonialState.Error(e.localizedMessage ?: "Gagal memuat testimoni")
            }
        }
    }

    fun addTestimonial(userId: String, title: String, content: String) {
        viewModelScope.launch {
            try {
                val newT = Testimonial(userId = userId, title = title, content = content)
                SupabaseClient.client.from("testimonials").insert(newT)
                loadTestimonials()
            } catch (e: Exception) {
                _state.value = TestimonialState.Error(e.localizedMessage ?: "Gagal menambah testimoni")
            }
        }
    }
}
