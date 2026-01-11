package com.example.thmanyahapplication.data.remote

import com.example.thmanyahapplication.data.model.SearchResponse
import com.example.thmanyahapplication.data.model.ThmanyahResponse
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Query
import retrofit2.http.Url

interface ThmanyahApi {
    @GET("home_sections")
    suspend fun getHomeSections(
        @Query("page") page: Int = 1,
    ): Response<ThmanyahResponse>


    @GET
    suspend fun search(
        @Url url: String = "https://mock.apidog.com/m1/735111-711675-default/search",
        @Query("q") query: String
    ): Response<SearchResponse>
}
