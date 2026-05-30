package com.example.androidsemtwo.domain.model

enum class DataSource {
    Server,
    Cache,
}

data class DataResult<T>(
    val data: T,
    val source: DataSource,
)
