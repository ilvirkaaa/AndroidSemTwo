package com.example.androidsemtwo.domain.repository

import com.example.androidsemtwo.domain.model.Book
import com.example.androidsemtwo.domain.model.BookDetails
import com.example.androidsemtwo.domain.model.DataResult

interface BooksRepository {
    suspend fun searchBooks(query: String): DataResult<List<Book>>

    suspend fun getBookDetails(book: Book): DataResult<BookDetails>
}
