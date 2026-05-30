package com.example.androidsemtwo.domain.model

sealed class BooksException(
    message: String,
    cause: Throwable? = null,
) : Exception(message, cause)

class RemoteServerException(
    val code: Int,
    message: String,
    cause: Throwable? = null,
) : BooksException(message, cause)

class NetworkConnectionException(
    cause: Throwable,
) : BooksException("Нет соединения с сервером", cause)
