package com.example.androidsemtwo.presentation

import androidx.compose.runtime.Immutable
import com.example.androidsemtwo.domain.model.Book
import com.example.androidsemtwo.domain.model.BookDetails

@Immutable
data class BooksUiState(
    val query: String = "",
    val results: List<Book> = emptyList(),
    val selectedBook: Book? = null,
    val details: BookDetails? = null,
    val isSearching: Boolean = false,
    val isLoadingDetails: Boolean = false,
    val hasSearched: Boolean = false,
    val showAppInfo: Boolean = false,
    val searchError: String? = null,
    val detailsError: String? = null,
)

@Immutable
sealed interface BooksEvent {
    data class ShowMessage(val message: String) : BooksEvent
}
