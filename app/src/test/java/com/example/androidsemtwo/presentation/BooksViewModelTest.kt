package com.example.androidsemtwo.presentation

import androidx.lifecycle.SavedStateHandle
import com.example.androidsemtwo.MainDispatcherRule
import com.example.androidsemtwo.data.preferences.AppInfoPreferences
import com.example.androidsemtwo.domain.model.Book
import com.example.androidsemtwo.domain.model.BookDetails
import com.example.androidsemtwo.domain.model.DataResult
import com.example.androidsemtwo.domain.model.DataSource
import com.example.androidsemtwo.domain.usecase.BookDetailsLoader
import com.example.androidsemtwo.domain.usecase.SearchBooksUseCase
import com.example.androidsemtwo.telemetry.FirebaseTelemetry
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.ExperimentalCoroutinesApi
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class BooksViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private lateinit var searchBooks: SearchBooksUseCase
    private lateinit var detailsLoaderFactory: BookDetailsLoader.Factory
    private lateinit var appInfoPreferences: AppInfoPreferences
    private lateinit var telemetry: FirebaseTelemetry

    @Before
    fun setUp() {
        searchBooks = mockk()
        detailsLoaderFactory = mockk()
        appInfoPreferences = mockk()
        telemetry = mockk(relaxed = true)

        every { appInfoPreferences.shouldShowInfo() } returns false
    }

    @Test
    fun `onSearchClicked loads books into state`() {
        val books = listOf(Book(workId = "OL1W", title = "Android"))
        coEvery { searchBooks("android") } returns DataResult(books, DataSource.Server)
        val viewModel = createViewModel(
            savedStateHandle = SavedStateHandle(mapOf("query" to " android ")),
        )

        viewModel.onSearchClicked()
        mainDispatcherRule.testDispatcher.scheduler.advanceUntilIdle()

        val state = viewModel.uiState.value
        assertEquals(books, state.results)
        assertTrue(state.hasSearched)
        assertFalse(state.isSearching)
        assertNull(state.searchError)
        coVerify(exactly = 1) { searchBooks("android") }
    }

    @Test
    fun `onBookSelected stores selected book and loads details`() {
        val book = Book(workId = "OL2W", title = "Compose")
        val details = BookDetails(
            workId = book.workId,
            title = book.title,
            description = "Compose details",
        )
        val detailsLoader: BookDetailsLoader = mockk()
        every { detailsLoaderFactory.create(book.workId, book) } returns detailsLoader
        coEvery { detailsLoader.load() } returns DataResult(details, DataSource.Cache)
        val viewModel = createViewModel()

        viewModel.onBookSelected(book)
        mainDispatcherRule.testDispatcher.scheduler.advanceUntilIdle()

        val state = viewModel.uiState.value
        assertEquals(book, state.selectedBook)
        assertEquals(details, state.details)
        assertFalse(state.isLoadingDetails)
        assertNull(state.detailsError)
        verify { telemetry.logScreen("book_details") }
        verify(exactly = 1) { detailsLoaderFactory.create(book.workId, book) }
        coVerify(exactly = 1) { detailsLoader.load() }
    }

    private fun createViewModel(
        savedStateHandle: SavedStateHandle = SavedStateHandle(),
    ): BooksViewModel =
        BooksViewModel(
            searchBooks = searchBooks,
            detailsLoaderFactory = detailsLoaderFactory,
            appInfoPreferences = appInfoPreferences,
            telemetry = telemetry,
            savedStateHandle = savedStateHandle,
        )
}
