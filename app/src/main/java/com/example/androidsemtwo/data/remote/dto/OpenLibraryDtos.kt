package com.example.androidsemtwo.data.remote.dto

import com.example.androidsemtwo.domain.model.Book
import com.example.androidsemtwo.domain.model.BookDetails
import com.google.gson.JsonElement
import com.google.gson.annotations.SerializedName

data class SearchResponseDto(
    @SerializedName("docs")
    val docs: List<BookDto>? = null,
)

data class BookDto(
    @SerializedName("key")
    val key: String? = null,
    @SerializedName("title")
    val title: String? = null,
    @SerializedName("author_name")
    val authors: List<String>? = null,
    @SerializedName("first_publish_year")
    val firstPublishYear: Int? = null,
    @SerializedName("cover_i")
    val coverId: Int? = null,
    @SerializedName("edition_count")
    val editionCount: Int? = null,
    @SerializedName("language")
    val languages: List<String>? = null,
    @SerializedName("publisher")
    val publishers: List<String>? = null,
)

data class WorkDetailsDto(
    @SerializedName("title")
    val title: String? = null,
    @SerializedName("description")
    val description: JsonElement? = null,
    @SerializedName("first_publish_date")
    val firstPublishDate: String? = null,
    @SerializedName("covers")
    val covers: List<Int>? = null,
    @SerializedName("subjects")
    val subjects: List<String>? = null,
)

fun BookDto.toDomain(): Book? {
    val safeTitle = title?.trim().orEmpty()
    val workId = key
        ?.substringAfterLast("/")
        ?.takeIf { it.isNotBlank() }

    if (workId == null || safeTitle.isBlank()) return null

    return Book(
        workId = workId,
        title = safeTitle,
        authors = authors.orEmpty().filter { it.isNotBlank() }.take(4),
        firstPublishYear = firstPublishYear,
        coverId = coverId?.takeIf { it > 0 },
        editionCount = editionCount ?: 0,
        languages = languages.orEmpty().filter { it.isNotBlank() }.take(6),
        publishers = publishers.orEmpty().filter { it.isNotBlank() }.take(4),
    )
}

fun WorkDetailsDto.toDomain(summary: Book): BookDetails {
    return BookDetails(
        workId = summary.workId,
        title = title?.trim()?.takeIf { it.isNotBlank() } ?: summary.title,
        authors = summary.authors,
        firstPublishYear = summary.firstPublishYear,
        firstPublishDate = firstPublishDate?.takeIf { it.isNotBlank() },
        coverId = covers
            ?.firstOrNull { it > 0 }
            ?: summary.coverId,
        editionCount = summary.editionCount,
        subjects = subjects.orEmpty()
            .filter { it.isNotBlank() }
            .take(12),
        description = description.toPlainText(),
        languages = summary.languages,
        publishers = summary.publishers,
    )
}

private fun JsonElement?.toPlainText(): String {
    if (this == null || isJsonNull) return ""

    return when {
        isJsonPrimitive -> runCatching { asString }.getOrDefault("")
        isJsonObject -> asJsonObject.get("value")
            ?.takeIf { it.isJsonPrimitive }
            ?.let { runCatching { it.asString }.getOrDefault("") }
            .orEmpty()
        else -> ""
    }.trim()
}
