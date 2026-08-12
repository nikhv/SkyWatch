package com.skywatch.data.remote

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class OpenSkyResponse(
    @Json(name = "time") val time: Long,
    @Json(name = "states") val states: List<List<Any?>>?
)
