package com.wildtrack.app.data

import retrofit2.http.GET
import retrofit2.http.Query

/** The endpoints of the WildTrack PHP API that the app uses (base URL in BuildConfig.API_BASE_URL) */
interface WildTrackApi {

    @GET("encyclopedia.php?action=top")
    suspend fun topSpecies(
        @Query("taxa") taxa: String,
        @Query("country") country: String = "KR",
    ): TopResponse

    @GET("encyclopedia.php?action=extras")
    suspend fun extras(@Query("speciesKey") speciesKey: Long): Extras

    @GET("encyclopedia.php?action=facts")
    suspend fun facts(@Query("speciesKey") speciesKey: Long): Facts

    @GET("species.php")
    suspend fun species(@Query("speciesKey") speciesKey: Long): Species

    @GET("photos.php")
    suspend fun photos(@Query("speciesKey") speciesKey: Long): PhotosResponse
}
