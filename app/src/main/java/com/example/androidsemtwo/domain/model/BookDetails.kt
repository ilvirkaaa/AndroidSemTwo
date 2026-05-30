package com.example.androidsemtwo.domain.model

import androidx.compose.runtime.Immutable

@Immutable
data class BookDetails(
    val workId: String = "",
    val title: String = "",
    val authors: List<String> = emptyList(),
    val firstPublishYear: Int? = null,
    val firstPublishDate: String? = null,
    val coverId: Int? = null,
    val editionCount: Int = 0,
    val subjects: List<String> = emptyList(),
    val description: String = "",
    val languages: List<String> = emptyList(),
    val publishers: List<String> = emptyList(),
) {
    val authorLine: String
        get() = authors.takeIf { it.isNotEmpty() }?.joinToString()
            ?: "Автор не указан"

    val yearLine: String
        get() = firstPublishDate
            ?: firstPublishYear?.toString()
            ?: "Год не указан"

    fun coverUrl(size: CoverSize): String? =
        coverId?.let { "https://covers.openlibrary.org/b/id/$it-${size.code}.jpg" }
}
