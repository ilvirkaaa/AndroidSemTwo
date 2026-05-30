package com.example.androidsemtwo.data.remote

import com.example.androidsemtwo.data.remote.dto.SearchResponseDto
import com.example.androidsemtwo.data.remote.dto.WorkDetailsDto
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface OpenLibraryApi {
    @GET("search.json")
    suspend fun searchBooks(
        @Query("q") query: String,
        @Query("limit") limit: Int = 20,
    ): SearchResponseDto

    @GET("works/{workId}.json")
    suspend fun getWorkDetails(
        @Path("workId") workId: String,
    ): WorkDetailsDto
}
