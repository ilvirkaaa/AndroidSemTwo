package com.example.androidsemtwo.domain.usecase

import com.example.androidsemtwo.domain.repository.BooksRepository

class SearchBooksUseCase(
    private val repository: BooksRepository,
) {
    suspend operator fun invoke(query: String) = repository.searchBooks(query)
}
