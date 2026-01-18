package com.example.newsapp.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.newsapp.domain.model.ArticleModel
import com.example.newsapp.domain.usecase.GetArticlesBySourceUseCase
import com.example.newsapp.util.StateUiUtil
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ArticleViewModel @Inject constructor(
    private val getArticlesBySource: GetArticlesBySourceUseCase
) : ViewModel() {

    private val sourceIdFlow = MutableStateFlow("")
    private val queryFlow = MutableStateFlow("")
    private val pageFlow = MutableStateFlow(1)

    private var isLastPage = false
    private var isLoadingMore = false

    private val _uiState =
        MutableStateFlow<StateUiUtil<List<ArticleModel>>>(
            StateUiUtil.Loading()
        )
    val uiState = _uiState.asStateFlow()

    init {
        observeArticles()
    }

    fun loadArticles(sourceId: String) {
        if (sourceId.isBlank()) return

        sourceIdFlow.value = sourceId
        queryFlow.value = ""
        pageFlow.value = 1

        isLastPage = false
        isLoadingMore = false
    }

    fun onSearchQueryChanged(query: String) {
        queryFlow.value = query
        pageFlow.value = 1

        isLastPage = false
        isLoadingMore = false
    }

    fun loadNextPage() {
        if (isLoadingMore || isLastPage) return

        isLoadingMore = true
        pageFlow.value += 1
    }

    @OptIn(FlowPreview::class)
    private fun observeArticles() {
        viewModelScope.launch {
            combine(
                sourceIdFlow,
                queryFlow.debounce(500),
                pageFlow
            ) { sourceId, query, page ->
                Triple(sourceId, query, page)
            }.collect { (sourceId, query, page) ->
                if (sourceId.isNotBlank()) {
                    fetchArticles(sourceId, query, page)
                }
            }
        }
    }

    private suspend fun fetchArticles(
        sourceId: String,
        query: String,
        page: Int
    ) {
        if (page == 1) {
            _uiState.value = StateUiUtil.Loading()
        }

        val result = getArticlesBySource(
            sourceId = sourceId,
            query = query.ifBlank { null },
            page = page
        )

        result.fold(
            onSuccess = { newArticles ->

                if (newArticles.isEmpty()) {
                    isLastPage = true
                    isLoadingMore = false
                    return@fold
                }

                val currentList =
                    if (page == 1) {
                        emptyList()
                    } else {
                        (_uiState.value as? StateUiUtil.Success)
                            ?.data ?: emptyList()
                    }

                _uiState.value =
                    StateUiUtil.Success(currentList + newArticles)

                isLoadingMore = false
            },
            onFailure = {
                _uiState.value =
                    StateUiUtil.Error(it.message ?: "Failed to load articles")
                isLoadingMore = false
            }
        )
    }
}


