package com.example.androidsemtwo.domain.usecase

import com.example.androidsemtwo.domain.model.Book
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject

class BookDetailsLoader @AssistedInject constructor(
    private val getBookDetails: GetBookDetailsUseCase,
    @Assisted("workId") private val workId: String,
    @Assisted private val book: Book,
) {
    suspend fun load() = getBookDetails(book.copy(workId = workId))

    @AssistedFactory
    interface Factory {
        fun create(
            @Assisted("workId") workId: String,
            book: Book,
        ): BookDetailsLoader
    }
}
