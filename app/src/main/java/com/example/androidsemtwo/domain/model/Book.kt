package com.example.androidsemtwo.domain.model

import androidx.compose.runtime.Immutable

@Immutable
data class Book(
    val workId: String = "",
    val title: String = "",
    val authors: List<String> = emptyList(),
    val firstPublishYear: Int? = null,
    val coverId: Int? = null,
    val editionCount: Int = 0,
    val languages: List<String> = emptyList(),
    val publishers: List<String> = emptyList(),
) {
    val authorLine: String
        get() = authors.takeIf { it.isNotEmpty() }?.joinToString()
            ?: "Автор не указан"

    val yearLine: String
        get() = firstPublishYear?.toString() ?: "Год не указан"

    fun coverUrl(size: CoverSize): String? =
        coverId?.let { "https://covers.openlibrary.org/b/id/$it-${size.code}.jpg" }
}

@Immutable
enum class CoverSize(val code: String) {
    Small("S"),
    Medium("M"),
    Large("L"),
}
