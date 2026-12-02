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

    @GET("sightings.php")
    suspend fun sightings(
        @Query("lat") lat: Double,
        @Query("lng") lng: Double,
        @Query("radius") radius: Int,
        @Query("taxa") taxa: String,
        @Query("limit") limit: Int,
        /** 1 = the animal in all of South Korea, whatever the place and radius (needs taxa) */
        @Query("korea") korea: Int? = null,
        @Query("from") from: String? = null,
        @Query("to") to: String? = null,
    ): SightingsResponse

    @GET("places.php")
    suspend fun places(@Query("q") q: String, @Query("lat") lat: Double? = null, @Query("lng") lng: Double? = null): PlacesResponse

    @GET("geocode.php")
    suspend fun geocode(@Query("q") query: String): GeoPlace

    @GET("photos.php")
    suspend fun photos(@Query("speciesKey") speciesKey: Long): PhotosResponse
}
