package com.example.androidsemtwo.domain.usecase

import com.example.androidsemtwo.domain.model.Book
import com.example.androidsemtwo.domain.repository.BooksRepository

class GetBookDetailsUseCase(
    private val repository: BooksRepository,
) {
    suspend operator fun invoke(book: Book) = repository.getBookDetails(book)
}
