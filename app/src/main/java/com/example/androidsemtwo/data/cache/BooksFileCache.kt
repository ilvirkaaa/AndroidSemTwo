package com.example.androidsemtwo.data.cache

import android.content.Context
import com.example.androidsemtwo.di.ApplicationContext
import com.example.androidsemtwo.domain.model.Book
import com.example.androidsemtwo.domain.model.BookDetails
import com.google.gson.Gson
import java.io.File
import javax.inject.Inject

class BooksFileCache @Inject constructor(
    @ApplicationContext context: Context,
    private val gson: Gson,
) {
    private val cacheFile = File(context.applicationContext.filesDir, CACHE_FILE_NAME)

    @Synchronized
    fun getSearch(query: String): CachedSearchEntry? =
        readState().safeSearches()[query]

    @Synchronized
    fun putSearch(query: String, books: List<Book>, savedAtMillis: Long) {
        val state = readState()
        state.safeSearches()[query] = CachedSearchEntry(savedAtMillis, books)
        writeState(state)
    }

    @Synchronized
    fun getDetails(workId: String): CachedDetailsEntry? =
        readState().safeDetails()[workId]

    @Synchronized
    fun putDetails(workId: String, details: BookDetails, savedAtMillis: Long) {
        val state = readState()
        state.safeDetails()[workId] = CachedDetailsEntry(savedAtMillis, details)
        writeState(state)
    }

    private fun readState(): CacheState {
        if (!cacheFile.exists()) return CacheState()

        return runCatching {
            gson.fromJson(cacheFile.readText(), CacheState::class.java) ?: CacheState()
        }.getOrElse {
            CacheState()
        }
    }

    private fun writeState(state: CacheState) {
        cacheFile.parentFile?.mkdirs()
        cacheFile.writeText(gson.toJson(state))
    }

    private class CacheState(
        var searches: MutableMap<String, CachedSearchEntry>? = mutableMapOf(),
        var details: MutableMap<String, CachedDetailsEntry>? = mutableMapOf(),
    ) {
        fun safeSearches(): MutableMap<String, CachedSearchEntry> {
            if (searches == null) searches = mutableMapOf()
            return searches.orEmpty().toMutableMap().also { searches = it }
        }

        fun safeDetails(): MutableMap<String, CachedDetailsEntry> {
            if (details == null) details = mutableMapOf()
            return details.orEmpty().toMutableMap().also { details = it }
        }
    }

    data class CachedSearchEntry(
        val savedAtMillis: Long = 0L,
        val books: List<Book> = emptyList(),
    )

    data class CachedDetailsEntry(
        val savedAtMillis: Long = 0L,
        val details: BookDetails? = null,
    )

    private companion object {
        const val CACHE_FILE_NAME = "open_library_cache.json"
    }
}
