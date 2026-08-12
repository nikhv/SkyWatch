package com.skywatch.data.remote

import retrofit2.http.GET
import retrofit2.http.Query

interface OpenSkyApiService {
    @GET("states/all")
    suspend fun getStates(
        @Query("lamin") lamin: Double,
        @Query("lomin") lomin: Double,
        @Query("lamax") lamax: Double,
        @Query("lomax") lomax: Double
    ): OpenSkyResponse
}
