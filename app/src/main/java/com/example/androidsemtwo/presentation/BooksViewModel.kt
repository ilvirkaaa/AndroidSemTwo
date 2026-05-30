package com.example.androidsemtwo.presentation

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.androidsemtwo.data.preferences.AppInfoPreferences
import com.example.androidsemtwo.domain.model.Book
import com.example.androidsemtwo.domain.model.DataSource
import com.example.androidsemtwo.domain.model.NetworkConnectionException
import com.example.androidsemtwo.domain.model.RemoteServerException
import com.example.androidsemtwo.domain.usecase.BookDetailsLoader
import com.example.androidsemtwo.domain.usecase.SearchBooksUseCase
import com.example.androidsemtwo.telemetry.FirebaseTelemetry
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class BooksViewModel(
    private val searchBooks: SearchBooksUseCase,
    private val detailsLoaderFactory: BookDetailsLoader.Factory,
    private val appInfoPreferences: AppInfoPreferences,
    private val telemetry: FirebaseTelemetry,
    private val savedStateHandle: SavedStateHandle,
) : ViewModel() {
    private val _uiState = MutableStateFlow(
        BooksUiState(
            query = savedStateHandle[KEY_QUERY] ?: "",
            selectedBook = savedStateHandle.restoreSelectedBook(),
            hasSearched = savedStateHandle[KEY_HAS_SEARCHED] ?: false,
            showAppInfo = appInfoPreferences.shouldShowInfo(),
        ),
    )
    val uiState: StateFlow<BooksUiState> = _uiState.asStateFlow()

    private val _events = MutableSharedFlow<BooksEvent>(extraBufferCapacity = 1)
    val events: SharedFlow<BooksEvent> = _events.asSharedFlow()

    init {
        val restoredState = _uiState.value
        telemetry.logScreen(
            if (restoredState.selectedBook == null) SCREEN_SEARCH else SCREEN_DETAILS,
        )
        if (restoredState.showAppInfo) {
            telemetry.logAppInfoShown()
        }
        if (restoredState.query.isNotBlank() && restoredState.hasSearched) {
            search(restoredState.query)
        }
        restoredState.selectedBook?.let { loadDetails(it) }
    }

    fun onQueryChanged(value: String) {
        savedStateHandle[KEY_QUERY] = value
        _uiState.update {
            it.copy(
                query = value,
                searchError = null,
            )
        }
    }

    fun onSearchClicked() {
        val query = _uiState.value.query.trim()
        if (query.isBlank()) {
            emitMessage("Введите название книги, автора или тему")
            return
        }

        savedStateHandle[KEY_HAS_SEARCHED] = true
        _uiState.update { it.copy(hasSearched = true) }
        search(query)
    }

    fun onRetrySearch() {
        onSearchClicked()
    }

    fun onBookSelected(book: Book) {
        savedStateHandle.saveSelectedBook(book)
        telemetry.logScreen(SCREEN_DETAILS)
        _uiState.update {
            it.copy(
                selectedBook = book,
                details = null,
                detailsError = null,
            )
        }
        loadDetails(book)
    }

    fun onRetryDetails() {
        _uiState.value.selectedBook?.let { loadDetails(it) }
    }

    fun onBackFromDetails() {
        savedStateHandle.clearSelectedBook()
        telemetry.logScreen(SCREEN_SEARCH)
        _uiState.update {
            it.copy(
                selectedBook = null,
                details = null,
                detailsError = null,
                isLoadingDetails = false,
            )
        }
    }

    fun onAppInfoAccepted() {
        appInfoPreferences.markInfoAccepted()
        telemetry.logAppInfoClosed()
        _uiState.update { it.copy(showAppInfo = false) }
    }

    private fun search(query: String) {
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isSearching = true,
                    searchError = null,
                    results = if (it.selectedBook == null) emptyList() else it.results,
                )
            }

            runCatching { searchBooks(query) }
                .onSuccess { result ->
                    _uiState.update {
                        it.copy(
                            results = result.data,
                            isSearching = false,
                            hasSearched = true,
                        )
                    }
                    _events.emit(
                        BooksEvent.ShowMessage("Поиск: данные получены ${result.source.label()}"),
                    )
                }
                .onFailure { error ->
                    _uiState.update {
                        it.copy(
                            results = emptyList(),
                            isSearching = false,
                            hasSearched = true,
                            searchError = error.toUserMessage(),
                        )
                    }
                    _events.emit(BooksEvent.ShowMessage(error.toUserMessage()))
                }
        }
    }

    private fun loadDetails(book: Book) {
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isLoadingDetails = true,
                    detailsError = null,
                )
            }

            // Dagger AssistedInject receives the dynamic workId selected on the search screen.
            val detailsLoader = detailsLoaderFactory.create(workId = book.workId, book = book)
            runCatching { detailsLoader.load() }
                .onSuccess { result ->
                    _uiState.update {
                        it.copy(
                            details = result.data,
                            isLoadingDetails = false,
                        )
                    }
                    _events.emit(
                        BooksEvent.ShowMessage("Детали: данные получены ${result.source.label()}"),
                    )
                }
                .onFailure { error ->
                    _uiState.update {
                        it.copy(
                            isLoadingDetails = false,
                            detailsError = error.toUserMessage(),
                        )
                    }
                    _events.emit(BooksEvent.ShowMessage(error.toUserMessage()))
                }
        }
    }

    private fun DataSource.label(): String =
        when (this) {
            DataSource.Server -> "с сервера"
            DataSource.Cache -> "из локального кэша"
        }

    private fun Throwable.toUserMessage(): String =
        when (this) {
            is RemoteServerException -> "Сервер вернул ошибку $code. Попробуйте повторить запрос."
            is NetworkConnectionException -> "Нет соединения с Open Library. Проверьте интернет."
            else -> "Не удалось загрузить данные. Попробуйте еще раз."
        }

    private fun emitMessage(message: String) {
        viewModelScope.launch {
            _events.emit(BooksEvent.ShowMessage(message))
        }
    }
}

private fun SavedStateHandle.saveSelectedBook(book: Book) {
    this[KEY_SELECTED_WORK_ID] = book.workId
    this[KEY_SELECTED_TITLE] = book.title
    this[KEY_SELECTED_AUTHORS] = book.authors.joinToString(LIST_SEPARATOR)
    this[KEY_SELECTED_YEAR] = book.firstPublishYear
    this[KEY_SELECTED_COVER_ID] = book.coverId
    this[KEY_SELECTED_EDITION_COUNT] = book.editionCount
    this[KEY_SELECTED_LANGUAGES] = book.languages.joinToString(LIST_SEPARATOR)
    this[KEY_SELECTED_PUBLISHERS] = book.publishers.joinToString(LIST_SEPARATOR)
}

private fun SavedStateHandle.restoreSelectedBook(): Book? {
    val workId = get<String>(KEY_SELECTED_WORK_ID)?.takeIf { it.isNotBlank() }
        ?: return null
    val title = get<String>(KEY_SELECTED_TITLE)?.takeIf { it.isNotBlank() }
        ?: return null

    return Book(
        workId = workId,
        title = title,
        authors = get<String>(KEY_SELECTED_AUTHORS).toSavedList(),
        firstPublishYear = get<Int>(KEY_SELECTED_YEAR),
        coverId = get<Int>(KEY_SELECTED_COVER_ID),
        editionCount = get<Int>(KEY_SELECTED_EDITION_COUNT) ?: 0,
        languages = get<String>(KEY_SELECTED_LANGUAGES).toSavedList(),
        publishers = get<String>(KEY_SELECTED_PUBLISHERS).toSavedList(),
    )
}

private fun SavedStateHandle.clearSelectedBook() {
    remove<String>(KEY_SELECTED_WORK_ID)
    remove<String>(KEY_SELECTED_TITLE)
    remove<String>(KEY_SELECTED_AUTHORS)
    remove<Int>(KEY_SELECTED_YEAR)
    remove<Int>(KEY_SELECTED_COVER_ID)
    remove<Int>(KEY_SELECTED_EDITION_COUNT)
    remove<String>(KEY_SELECTED_LANGUAGES)
    remove<String>(KEY_SELECTED_PUBLISHERS)
}

private fun String?.toSavedList(): List<String> =
    this?.split(LIST_SEPARATOR)
        ?.map { it.trim() }
        ?.filter { it.isNotBlank() }
        .orEmpty()

private const val KEY_QUERY = "query"
private const val KEY_HAS_SEARCHED = "has_searched"
private const val KEY_SELECTED_WORK_ID = "selected_work_id"
private const val KEY_SELECTED_TITLE = "selected_title"
private const val KEY_SELECTED_AUTHORS = "selected_authors"
private const val KEY_SELECTED_YEAR = "selected_year"
private const val KEY_SELECTED_COVER_ID = "selected_cover_id"
private const val KEY_SELECTED_EDITION_COUNT = "selected_edition_count"
private const val KEY_SELECTED_LANGUAGES = "selected_languages"
private const val KEY_SELECTED_PUBLISHERS = "selected_publishers"
private const val LIST_SEPARATOR = " | "
private const val SCREEN_SEARCH = "book_search"
private const val SCREEN_DETAILS = "book_details"
