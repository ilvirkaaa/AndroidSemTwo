package com.example.androidsemtwo.di

import com.example.androidsemtwo.data.remote.OpenLibraryApi
import com.example.androidsemtwo.data.repository.OpenLibraryBooksRepository
import com.example.androidsemtwo.domain.repository.BooksRepository
import com.google.gson.Gson
import dagger.Binds
import dagger.Module
import dagger.Provides
import javax.inject.Singleton
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

@Module
interface AppModule {
    @Binds
    @Singleton
    fun bindBooksRepository(repository: OpenLibraryBooksRepository): BooksRepository

    companion object {
        @Provides
        @Singleton
        fun provideGson(): Gson = Gson()

        @Provides
        @Singleton
        fun provideRetrofit(gson: Gson): Retrofit =
            Retrofit.Builder()
                .baseUrl(OPEN_LIBRARY_BASE_URL)
                .addConverterFactory(GsonConverterFactory.create(gson))
                .build()

        @Provides
        @Singleton
        fun provideOpenLibraryApi(retrofit: Retrofit): OpenLibraryApi =
            retrofit.create(OpenLibraryApi::class.java)

        private const val OPEN_LIBRARY_BASE_URL = "https://openlibrary.org/"
    }
}
