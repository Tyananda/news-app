package com.example.newsapp.ui.article

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import coil.compose.AsyncImage
import com.example.newsapp.domain.model.ArticleModel
import com.example.newsapp.ui.source.CenterText
import com.example.newsapp.ui.viewmodel.ArticleViewModel
import com.example.newsapp.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ArticleScreen(
    sourceId: String,
    onArticleClick: (ArticleModel) -> Unit,
    viewModel: ArticleViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(sourceId) {
        viewModel.loadArticles(sourceId)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text("Articles", style = MaterialTheme.typography.titleLarge)
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.tertiary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        }
    ) { padding ->
        ArticleContent(
            uiState = uiState,
            onArticleClick = onArticleClick,
            onLoadNext = viewModel::loadNextPage,
            onSearch = viewModel::onSearchQueryChanged,
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ArticleContent(
    uiState: StateUiUtil<List<ArticleModel>>,
    onArticleClick: (ArticleModel) -> Unit,
    onLoadNext: () -> Unit,
    onSearch: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var query by remember { mutableStateOf("") }

    Column(modifier = modifier) {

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
                    onQueryChange = {
                        query = it
                        onSearch(it)
                    },
                    onSearch = {},
                    expanded = false,
                    onExpandedChange = {},
                    placeholder = { Text("Search articles") }
                )
            }
        ) {}

        when (uiState) {

            is StateUiUtil.Loading -> {
                LoadingState()
            }

            is StateUiUtil.Error -> {
                ErrorState(uiState.message)
            }

            StateUiUtil.NoConnection -> {
                CenterText("No internet connection 😕")
            }

            StateUiUtil.TokenExpired -> {
                CenterText("Session expired, please login again")
            }

            is StateUiUtil.Suspended -> {
                CenterText(uiState.message)
            }

            is StateUiUtil.Success -> {
                if (uiState.data.isEmpty()) {
                    EmptyState()
                } else {
                    ArticleList(
                        articles = uiState.data,
                        onArticleClick = onArticleClick,
                        onLoadNext = onLoadNext
                    )
                }
            }
        }
    }
}

@Composable
private fun ArticleList(
    articles: List<ArticleModel>,
    onArticleClick: (ArticleModel) -> Unit,
    onLoadNext: () -> Unit
) {
    val listState = rememberLazyListState()

    // ✅ Correct scroll-based pagination trigger
    LaunchedEffect(listState, articles.size) {
        snapshotFlow {
            listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index
        }.collect { lastVisibleIndex ->
            if (lastVisibleIndex == articles.lastIndex) {
                onLoadNext()
            }
        }
    }

    LazyColumn(
        state = listState,
        contentPadding = PaddingValues(bottom = 24.dp)
    ) {
        items(
            items = articles,
            key = { it.url }
        ) { article ->
            ArticleItem(
                article = article,
                onClick = { onArticleClick(article) }
            )
        }

        // Footer spacing (NO infinite spinner)
        item {
            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

@Composable
private fun ArticleItem(
    article: ArticleModel,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .fillMaxWidth()
            .clickable { onClick() },
        shape = MaterialTheme.shapes.large,
        elevation = CardDefaults.cardElevation(6.dp)
    ) {
        Column {

            article.imageUrl?.let { imageUrl ->
                AsyncImage(
                    model = imageUrl,
                    contentDescription = null,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp),
                    contentScale = ContentScale.Crop
                )
            }

            Column(modifier = Modifier.padding(16.dp)) {

                Text(
                    text = article.title,
                    style = MaterialTheme.typography.titleMedium
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = article.description,
                    style = MaterialTheme.typography.bodyMedium,
                    maxLines = 3,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
