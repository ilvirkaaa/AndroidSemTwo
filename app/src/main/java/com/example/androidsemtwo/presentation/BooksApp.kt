package com.example.androidsemtwo.presentation

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.androidsemtwo.domain.model.Book
import com.example.androidsemtwo.domain.model.BookDetails
import com.example.androidsemtwo.domain.model.CoverSize
import java.util.Locale

@Composable
fun BooksApp(
    viewModel: BooksViewModel,
    onAppReadyForNotifications: () -> Unit = {},
) {
    val state by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    var showRingChart by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(state.showAppInfo) {
        if (!state.showAppInfo) {
            onAppReadyForNotifications()
        }
    }

    LaunchedEffect(viewModel) {
        viewModel.events.collect { event ->
            when (event) {
                is BooksEvent.ShowMessage -> snackbarHostState.showSnackbar(event.message)
            }
        }
    }

    BackHandler(enabled = state.showAppInfo) {
    }

    BackHandler(enabled = !state.showAppInfo && showRingChart) {
        showRingChart = false
    }

    BackHandler(enabled = !state.showAppInfo && !showRingChart && state.selectedBook != null) {
        viewModel.onBackFromDetails()
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = MaterialTheme.colorScheme.background,
    ) { innerPadding ->
        Box(modifier = Modifier.fillMaxSize()) {
            Surface(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                color = MaterialTheme.colorScheme.background,
            ) {
                val selectedBook = state.selectedBook
                if (showRingChart) {
                    RingChartScreen(onBack = { showRingChart = false })
                } else if (selectedBook == null) {
                    SearchScreen(
                        query = state.query,
                        results = state.results,
                        isSearching = state.isSearching,
                        hasSearched = state.hasSearched,
                        searchError = state.searchError,
                        onQueryChanged = viewModel::onQueryChanged,
                        onSearchClicked = viewModel::onSearchClicked,
                        onBookSelected = viewModel::onBookSelected,
                        onRetrySearch = viewModel::onRetrySearch,
                        onChartClicked = { showRingChart = true },
                    )
                } else {
                    DetailsScreen(
                        state = state,
                        book = selectedBook,
                        onBack = viewModel::onBackFromDetails,
                        onRetryDetails = viewModel::onRetryDetails,
                    )
                }
            }

            if (state.showAppInfo) {
                AppInfoScreen(onAccepted = viewModel::onAppInfoAccepted)
            }
        }
    }
}

@Composable
private fun AppInfoScreen(
    onAccepted: () -> Unit,
) {
    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 24.dp),
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(top = 24.dp, bottom = 16.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp),
            ) {
                Text(
                    text = "Open Library Finder",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                )
                Text(
                    text = "Приложение ищет книги в каталоге Open Library, показывает краткую выдачу и открывает экран подробностей по выбранной книге.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                MessagePanel(
                    title = "Что есть внутри",
                    message = "Поиск по названию, автору или теме. Карточки книг с обложками. Подробности, описание, темы, издатели и локальный кэш последних запросов.",
                )
                MessagePanel(
                    title = "Служебные возможности",
                    message = "Crashlytics получает ошибки с вашим app user id, Analytics фиксирует переходы по экранам, а data-пуши обрабатываются по полю kind.",
                )
            }
            Button(
                onClick = onAccepted,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                shape = RoundedCornerShape(8.dp),
            ) {
                Text("Понятно")
            }
        }
    }
}

@Composable
private fun SearchScreen(
    query: String,
    results: List<Book>,
    isSearching: Boolean,
    hasSearched: Boolean,
    searchError: String?,
    onQueryChanged: (String) -> Unit,
    onSearchClicked: () -> Unit,
    onBookSelected: (Book) -> Unit,
    onRetrySearch: () -> Unit,
    onChartClicked: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        HeaderBlock(onChartClicked = onChartClicked)

        SearchPanel(
            query = query,
            isLoading = isSearching,
            onQueryChanged = onQueryChanged,
            onSearchClicked = onSearchClicked,
        )

        if (isSearching) {
            LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
        }

        when {
            searchError != null -> MessagePanel(
                title = "Запрос не выполнен",
                message = searchError,
                actionText = "Повторить",
                onAction = onRetrySearch,
            )

            hasSearched && !isSearching && results.isEmpty() -> MessagePanel(
                title = "Ничего не найдено",
                message = "Попробуйте уточнить название, автора или тему.",
            )
        }

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = PaddingValues(bottom = 24.dp),
        ) {
            items(
                items = results,
                key = { it.workId },
                contentType = { "book_result" },
            ) { book ->
                BookRow(
                    book = book,
                    onClick = { onBookSelected(book) },
                )
            }
        }
    }
}

@Composable
private fun HeaderBlock(
    onChartClicked: () -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "Open Library",
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
            )
            TextButton(onClick = onChartClicked) {
                Text("Диаграмма")
            }
        }
        Text(
            text = "Поиск книг и подробная информация из открытого каталога",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun SearchPanel(
    query: String,
    isLoading: Boolean,
    onQueryChanged: (String) -> Unit,
    onSearchClicked: () -> Unit,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(8.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 2.dp,
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            OutlinedTextField(
                value = query,
                onValueChange = onQueryChanged,
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                label = { Text("Книга, автор или тема") },
                shape = RoundedCornerShape(8.dp),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = { onSearchClicked() }),
            )
            Button(
                onClick = onSearchClicked,
                modifier = Modifier.fillMaxWidth(),
                enabled = query.isNotBlank() && !isLoading,
                shape = RoundedCornerShape(8.dp),
            ) {
                if (isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        strokeWidth = 2.dp,
                        color = MaterialTheme.colorScheme.onPrimary,
                    )
                } else {
                    Text("Искать")
                }
            }
        }
    }
}

@Composable
private fun BookRow(
    book: Book,
    onClick: () -> Unit,
) {
    val metadata = remember(book.yearLine, book.editionCount) {
        buildList {
            add(book.yearLine)
            if (book.editionCount > 0) add("${book.editionCount} изд.")
        }.joinToString(" • ")
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(8.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 2.dp,
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            BookCover(
                url = book.coverUrl(CoverSize.Medium),
                title = book.title,
                modifier = Modifier
                    .width(62.dp)
                    .height(88.dp),
            )
            Spacer(modifier = Modifier.width(14.dp))
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(5.dp),
            ) {
                Text(
                    text = book.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = book.authorLine,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = metadata,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.secondary,
                )
            }
        }
    }
}

@Composable
private fun DetailsScreen(
    state: BooksUiState,
    book: Book,
    onBack: () -> Unit,
    onRetryDetails: () -> Unit,
) {
    val details = state.details
    val title = details?.title ?: book.title
    val authorLine = details?.authorLine ?: book.authorLine
    val yearLine = details?.yearLine ?: book.yearLine
    val coverUrl = details?.coverUrl(CoverSize.Large) ?: book.coverUrl(CoverSize.Large)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            TextButton(onClick = onBack) {
                Text("Назад")
            }
            Text(
                text = "Подробности",
                modifier = Modifier.weight(1f),
                textAlign = TextAlign.End,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(8.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 2.dp,
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                BookCover(
                    url = coverUrl,
                    title = title,
                    modifier = Modifier
                        .width(150.dp)
                        .height(220.dp),
                )

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = authorLine,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.secondary,
                    )
                }

                Spacer(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(1.dp)
                        .background(MaterialTheme.colorScheme.surfaceVariant),
                )

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    MetadataLine(label = "Год", value = yearLine)
                    if ((details?.editionCount ?: book.editionCount) > 0) {
                        MetadataLine(
                            label = "Изданий",
                            value = (details?.editionCount ?: book.editionCount).toString(),
                        )
                    }
                    (details?.languages ?: book.languages)
                        .takeIf { it.isNotEmpty() }
                        ?.let { MetadataLine("Языки", it.joinToString()) }
                    (details?.publishers ?: book.publishers)
                        .takeIf { it.isNotEmpty() }
                        ?.let { MetadataLine("Издатели", it.joinToString()) }
                }
            }
        }

        if (state.isLoadingDetails) {
            LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
        }

        state.detailsError?.let { error ->
            MessagePanel(
                title = "Детали не загрузились",
                message = error,
                actionText = "Повторить",
                onAction = onRetryDetails,
            )
        }

        DetailsTextBlock(details = details)
    }
}

@Composable
private fun DetailsTextBlock(details: BookDetails?) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(8.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp,
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Text(
                text = "Описание",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
            )
            Text(
                text = details?.description?.takeIf { it.isNotBlank() }
                    ?: "Описание в Open Library не указано.",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface,
            )

            details?.subjects
                ?.takeIf { it.isNotEmpty() }
                ?.let { subjects ->
                    Spacer(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(1.dp)
                            .background(MaterialTheme.colorScheme.surfaceVariant),
                    )
                    Text(
                        text = "Темы",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Text(
                        text = subjects.joinToString(", "),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
        }
    }
}

@Composable
private fun MetadataLine(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            text = label,
            modifier = Modifier.width(88.dp),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = value,
            modifier = Modifier.weight(1f),
            style = MaterialTheme.typography.bodyMedium,
            textAlign = TextAlign.End,
        )
    }
}

@Composable
private fun MessagePanel(
    title: String,
    message: String,
    actionText: String? = null,
    onAction: (() -> Unit)? = null,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(8.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
            )
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            if (actionText != null && onAction != null) {
                TextButton(
                    onClick = onAction,
                    modifier = Modifier.align(Alignment.End),
                ) {
                    Text(actionText)
                }
            }
        }
    }
}

@Composable
private fun BookCover(
    url: String?,
    title: String,
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(6.dp)
    val coverModifier = modifier
        .clip(shape)
        .background(MaterialTheme.colorScheme.surfaceVariant)

    if (url == null) {
        Box(
            modifier = coverModifier,
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = title.initials(),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
                textAlign = TextAlign.Center,
            )
        }
    } else {
        AsyncImage(
            model = url,
            contentDescription = title,
            contentScale = ContentScale.Crop,
            modifier = coverModifier,
        )
    }
}

private fun String.initials(): String =
    trim()
        .split(Regex("\\s+"))
        .mapNotNull { word -> word.firstOrNull()?.uppercaseChar()?.toString() }
        .take(2)
        .joinToString("")
        .ifBlank { "OL" }
        .uppercase(Locale.ROOT)
