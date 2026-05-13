package com.example.shilpakalashowcase.network

import retrofit2.http.GET
import retrofit2.http.Path

interface WikipediaApiService {
    @GET("page/summary/{title}")
    suspend fun getSummary(
        @Path(value = "title", encoded = true) title: String
    ): WikiSummaryResponse
}
