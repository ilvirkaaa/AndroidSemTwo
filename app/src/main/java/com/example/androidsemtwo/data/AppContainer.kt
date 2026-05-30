package com.example.androidsemtwo.data

import android.content.Context
import com.example.androidsemtwo.data.cache.BooksFileCache
import com.example.androidsemtwo.data.remote.OpenLibraryApi
import com.example.androidsemtwo.data.repository.OpenLibraryBooksRepository
import com.example.androidsemtwo.domain.repository.BooksRepository
import com.google.gson.Gson
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object AppContainer {
    fun booksRepository(context: Context): BooksRepository {
        val gson = Gson()
        val api = Retrofit.Builder()
            .baseUrl(OPEN_LIBRARY_BASE_URL)
            .addConverterFactory(GsonConverterFactory.create(gson))
            .build()
            .create(OpenLibraryApi::class.java)

        return OpenLibraryBooksRepository(
            api = api,
            cache = BooksFileCache(context, gson),
        )
    }

    private const val OPEN_LIBRARY_BASE_URL = "https://openlibrary.org/"
}
