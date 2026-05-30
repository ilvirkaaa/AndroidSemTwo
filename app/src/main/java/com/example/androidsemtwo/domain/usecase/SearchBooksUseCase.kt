package com.example.androidsemtwo.domain.usecase

import com.example.androidsemtwo.domain.repository.BooksRepository
import javax.inject.Inject

class SearchBooksUseCase @Inject constructor(
    private val repository: BooksRepository,
) {
    suspend operator fun invoke(query: String) = repository.searchBooks(query)
}
