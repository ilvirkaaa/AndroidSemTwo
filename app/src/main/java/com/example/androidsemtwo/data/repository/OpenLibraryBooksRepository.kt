package com.example.androidsemtwo.data.repository

import com.example.androidsemtwo.data.cache.BooksFileCache
import com.example.androidsemtwo.data.remote.OpenLibraryApi
import com.example.androidsemtwo.data.remote.dto.toDomain
import com.example.androidsemtwo.domain.model.Book
import com.example.androidsemtwo.domain.model.BookDetails
import com.example.androidsemtwo.domain.model.DataResult
import com.example.androidsemtwo.domain.model.DataSource
import com.example.androidsemtwo.domain.model.NetworkConnectionException
import com.example.androidsemtwo.domain.model.RemoteServerException
import com.example.androidsemtwo.domain.repository.BooksRepository
import java.io.IOException
import java.util.Locale
import java.util.concurrent.atomic.AtomicInteger
import javax.inject.Inject
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import retrofit2.HttpException

class OpenLibraryBooksRepository @Inject constructor(
    private val api: OpenLibraryApi,
    private val cache: BooksFileCache,
) : BooksRepository {
    private val serverSearchCounter = AtomicInteger(0)

    override suspend fun searchBooks(query: String): DataResult<List<Book>> =
        withContext(Dispatchers.IO) {
            val trimmedQuery = query.trim()
            val normalizedQuery = trimmedQuery.lowercase(Locale.ROOT)
            val now = System.currentTimeMillis()

            cache.getSearch(normalizedQuery)
                ?.takeIf { now - it.savedAtMillis < CACHE_TTL_MILLIS }
                ?.let { return@withContext DataResult(it.books, DataSource.Cache) }

            if (shouldSimulateServerError()) {
                throw RemoteServerException(
                    code = 404,
                    message = "Тестовая ошибка сервера 404 для демонстрации обработки ошибок",
                )
            }

            val response = requestRemote { api.searchBooks(query = trimmedQuery) }
            val books = response.docs.orEmpty()
                .mapNotNull { it.toDomain() }
                .distinctBy { it.workId }

            cache.putSearch(normalizedQuery, books, now)
            DataResult(books, DataSource.Server)
        }

    override suspend fun getBookDetails(book: Book): DataResult<BookDetails> =
        withContext(Dispatchers.IO) {
            val now = System.currentTimeMillis()

            cache.getDetails(book.workId)
                ?.takeIf { now - it.savedAtMillis < CACHE_TTL_MILLIS }
                ?.details
                ?.let { return@withContext DataResult(it, DataSource.Cache) }

            val response = requestRemote { api.getWorkDetails(book.workId) }
            val details = response.toDomain(book)
            cache.putDetails(book.workId, details, now)
            DataResult(details, DataSource.Server)
        }

    private fun shouldSimulateServerError(): Boolean =
        serverSearchCounter.incrementAndGet() % ERROR_EVERY_NEW_SEARCH == 0

    private suspend fun <T> requestRemote(block: suspend () -> T): T =
        try {
            block()
        } catch (error: CancellationException) {
            throw error
        } catch (error: HttpException) {
            throw RemoteServerException(
                code = error.code(),
                message = "Сервер вернул ошибку ${error.code()}",
                cause = error,
            )
        } catch (error: IOException) {
            throw NetworkConnectionException(error)
        }

    private companion object {
        const val CACHE_TTL_MILLIS = 30_000L
        const val ERROR_EVERY_NEW_SEARCH = 3
    }
}
