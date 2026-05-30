package com.example.androidsemtwo.domain.usecase

import com.example.androidsemtwo.domain.model.Book
import com.example.androidsemtwo.domain.repository.BooksRepository
import javax.inject.Inject

class GetBookDetailsUseCase @Inject constructor(
    private val repository: BooksRepository,
) {
    suspend operator fun invoke(book: Book) = repository.getBookDetails(book)
}
