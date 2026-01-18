package com.example.newsapp.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.newsapp.domain.model.SourceModel
import com.example.newsapp.domain.usecase.GetSourcesByCategoryUseCase
import com.example.newsapp.util.StateUiUtil
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SourceViewModel @Inject constructor(
    private val getSourcesByCategory: GetSourcesByCategoryUseCase
) : ViewModel() {

    private val queryFlow = MutableStateFlow("")
    private val categoryFlow = MutableStateFlow("")

    private val pageSize = 10
    private var currentPage = 1

    private var originalList: List<SourceModel> = emptyList()
    private var filteredList: List<SourceModel> = emptyList()

    private val _uiState =
        MutableStateFlow<StateUiUtil<List<SourceModel>>>(StateUiUtil.Loading())
    val uiState = _uiState.asStateFlow()

    init {
        observeSearch()
    }

    fun loadSources(category: String) {
        categoryFlow.value = category
        queryFlow.value = ""
        fetchSources(category)
    }

    fun onSearchQueryChanged(query: String) {
        queryFlow.value = query
    }

    private fun fetchSources(category: String) {
        viewModelScope.launch {
            _uiState.value = StateUiUtil.Loading()

            val result = getSourcesByCategory(category, null)

            result.fold(
                onSuccess = {
                    originalList = it
                    applyFilter("")
                },
                onFailure = {
                    _uiState.value =
                        StateUiUtil.Error(it.message ?: "Failed to load sources")
                }
            )
        }
    }

    @OptIn(FlowPreview::class)
    private fun observeSearch() {
        viewModelScope.launch {
            queryFlow
                .debounce(400)
                .collectLatest { query ->
                    applyFilter(query)
                }
        }
    }

    private fun applyFilter(query: String) {
        currentPage = 1

        filteredList =
            if (query.isBlank()) {
                originalList
            } else {
                originalList.filter {
                    it.name.contains(query, ignoreCase = true)
                }
            }

        emitPage()
    }

    fun loadNextPage() {
        if ((currentPage * pageSize) >= filteredList.size) return
        currentPage++
        emitPage()
    }

    private fun emitPage() {
        _uiState.value =
            StateUiUtil.Success(filteredList.take(currentPage * pageSize))
    }
}




