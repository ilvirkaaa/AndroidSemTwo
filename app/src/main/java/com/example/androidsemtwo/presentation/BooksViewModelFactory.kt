package com.example.androidsemtwo.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.CreationExtras
import com.example.androidsemtwo.data.preferences.AppInfoPreferences
import com.example.androidsemtwo.domain.usecase.BookDetailsLoader
import com.example.androidsemtwo.domain.usecase.SearchBooksUseCase
import com.example.androidsemtwo.telemetry.FirebaseTelemetry
import javax.inject.Inject

class BooksViewModelFactory @Inject constructor(
    private val searchBooks: SearchBooksUseCase,
    private val detailsLoaderFactory: BookDetailsLoader.Factory,
    private val appInfoPreferences: AppInfoPreferences,
    private val telemetry: FirebaseTelemetry,
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(
        modelClass: Class<T>,
        extras: CreationExtras,
    ): T {
        if (!modelClass.isAssignableFrom(BooksViewModel::class.java)) {
            throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
        }

        return BooksViewModel(
            searchBooks = searchBooks,
            detailsLoaderFactory = detailsLoaderFactory,
            appInfoPreferences = appInfoPreferences,
            telemetry = telemetry,
            savedStateHandle = extras.createSavedStateHandle(),
        ) as T
    }
}
