package com.example.gunabagi_app.ui.articles

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.gunabagi_app.data.Article
import com.example.gunabagi_app.data.SupabaseClient
import io.github.jan.supabase.postgrest.from
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface ArticleListState {
    object Idle : ArticleListState
    object Loading : ArticleListState
    data class Success(val articles: List<Article>) : ArticleListState
    data class Error(val message: String) : ArticleListState
}

class ArticleViewModel : ViewModel() {
    private val _state = MutableStateFlow<ArticleListState>(ArticleListState.Idle)
    val state: StateFlow<ArticleListState> = _state.asStateFlow()

    fun loadArticles() {
        viewModelScope.launch {
            _state.value = ArticleListState.Loading
            try {
                val articles = SupabaseClient.client.from("articles")
                    .select().decodeList<Article>()
                _state.value = ArticleListState.Success(articles)
            } catch (e: Exception) {
                _state.value = ArticleListState.Error(e.localizedMessage ?: "Gagal memuat artikel")
            }
        }
    }

    fun addArticle(userId: String, authorName: String, title: String, content: String) {
        viewModelScope.launch {
            try {
                val article = Article(
                    userId = userId,
                    title = title,
                    content = content,
                    authorName = authorName
                )
                SupabaseClient.client.from("articles").insert(article)
                loadArticles()
            } catch (e: Exception) {
                _state.value = ArticleListState.Error(e.localizedMessage ?: "Gagal menambah artikel")
            }
        }
    }
}
