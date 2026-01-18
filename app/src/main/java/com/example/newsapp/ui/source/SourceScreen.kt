package com.example.newsapp.ui.source

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SearchBar
import androidx.compose.material3.SearchBarDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.example.newsapp.domain.model.SourceModel
import com.example.newsapp.ui.viewmodel.SourceViewModel
import com.example.newsapp.util.StateUiUtil

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SourceScreen(
    category: String,
    viewModel: SourceViewModel = hiltViewModel(),
    onSourceClick: (SourceModel) -> Unit
) {
    val state by viewModel.uiState.collectAsState()

    LaunchedEffect(category) {
        viewModel.loadSources(category)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = category.replaceFirstChar { it.uppercase() },
                            style = MaterialTheme.typography.titleLarge
                        )
                        Text(
                            text = "News Sources",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.8f)
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        }
    ) { padding ->
        SourceContent(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize(),
            state = state,
            onSourceClick = onSourceClick,
            viewModel = viewModel
        )
    }
}

@Composable
fun SourceContent(
    modifier: Modifier = Modifier,
    state: StateUiUtil<List<SourceModel>>,
    onSourceClick: (SourceModel) -> Unit,
    viewModel: SourceViewModel
) {
    var query by remember { mutableStateOf("") }

    Column(modifier = modifier) {

        SourceSearchBar(
            query = query,
            onQueryChange = {
                query = it
                viewModel.onSearchQueryChanged(it)
            }
        )

        when (state) {

            is StateUiUtil.Loading -> CenterLoading()

            is StateUiUtil.Success -> {
                LazyColumn(
                    contentPadding = PaddingValues(
                        start = 16.dp,
                        end = 16.dp,
                        bottom = 32.dp
                    ),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    itemsIndexed(state.data) { index, source ->
                        SourceItem(
                            source = source,
                            onClick = { onSourceClick(source) }
                        )

                        if (index == state.data.lastIndex) {
                            LaunchedEffect(Unit) {
                                viewModel.loadNextPage()
                            }
                        }
                    }
                }
            }

            is StateUiUtil.Error -> CenterText(state.message)
            StateUiUtil.NoConnection -> CenterText("No internet connection 😕")
            StateUiUtil.TokenExpired -> CenterText("Session expired. Please login again.")
            is StateUiUtil.Suspended -> CenterText(state.message)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SourceSearchBar(
    query: String,
    onQueryChange: (String) -> Unit
) {
    SearchBar(
        expanded = false,
        onExpandedChange = {},
        modifier = Modifier
            .fillMaxWidth()
            .padding(
                top = 0.dp, bottom = 12.dp,
                start = 16.dp,
                end = 16.dp
            ),
        inputField = {
            SearchBarDefaults.InputField(
                query = query,
                onQueryChange = onQueryChange,
                onSearch = {},
                expanded = false,
                onExpandedChange = {},
                placeholder = { Text("Search sources") }
            )
        }
    ) {}
}

@Composable
fun CenterLoading() {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        CircularProgressIndicator()
    }
}

@Composable
fun CenterText(text: String) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Text(text)
    }
}

@Composable
fun SourceItem(
    source: SourceModel,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = MaterialTheme.shapes.large,
        elevation = CardDefaults.cardElevation(6.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {

            Text(
                text = source.name,
                style = MaterialTheme.typography.titleMedium
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = source.description,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 3
            )
        }
    }
}




