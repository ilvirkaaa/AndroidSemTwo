package com.example.androidsemtwo.domain.usecase

import com.example.androidsemtwo.domain.model.Book
import com.example.androidsemtwo.domain.model.DataResult
import com.example.androidsemtwo.domain.model.DataSource
import com.example.androidsemtwo.domain.repository.BooksRepository
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.confirmVerified
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class SearchBooksUseCaseTest {
    private val repository: BooksRepository = mockk()
    private val useCase = SearchBooksUseCase(repository)

    @Test
    fun `invoke calls repository once and returns search result`() = runTest {
        val query = "android"
        val expected = DataResult(
            data = listOf(Book(workId = "OL1W", title = "Android")),
            source = DataSource.Server,
        )
        coEvery { repository.searchBooks(query) } returns expected

        val result = useCase(query)

        assertEquals(expected, result)
        coVerify(exactly = 1) { repository.searchBooks(query) }
        confirmVerified(repository)
    }
}
