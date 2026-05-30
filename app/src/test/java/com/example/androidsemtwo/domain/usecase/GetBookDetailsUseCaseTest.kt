package com.example.androidsemtwo.domain.usecase

import com.example.androidsemtwo.domain.model.Book
import com.example.androidsemtwo.domain.model.BookDetails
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

class GetBookDetailsUseCaseTest {
    private val repository: BooksRepository = mockk()
    private val useCase = GetBookDetailsUseCase(repository)

    @Test
    fun `invoke calls repository once and returns details`() = runTest {
        val book = Book(workId = "OL1W", title = "Android")
        val expected = DataResult(
            data = BookDetails(
                workId = book.workId,
                title = book.title,
                description = "Book about Android",
            ),
            source = DataSource.Cache,
        )
        coEvery { repository.getBookDetails(book) } returns expected

        val result = useCase(book)

        assertEquals(expected, result)
        coVerify(exactly = 1) { repository.getBookDetails(book) }
        confirmVerified(repository)
    }
}
