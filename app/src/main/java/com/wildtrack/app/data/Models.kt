package com.wildtrack.app.data

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

// The JSON answers of the WildTrack API (public/api/*.php). Fields the app does not use are
// ignored (ignoreUnknownKeys), and every field that can be missing has a default.

/** encyclopedia.php?action=top: the most-recorded species of a group in South Korea */
@Serializable
data class TopResponse(
    val total: Long = 0,
    val species: List<TopSpecies> = emptyList(),
)

@Serializable
data class TopSpecies(
    val speciesKey: Long,
    val records: Long = 0,
)

/** species.php: name, classification, photo and Wikipedia summary of one species */
@Serializable
data class Species(
    val speciesKey: Long,
    val scientificName: String? = null,
    val vernacularName: String? = null,
    val rank: String? = null,
    val kingdom: String? = null,
    val phylum: String? = null,
    @SerialName("class") val className: String? = null,
    @SerialName("order") val orderName: String? = null,
    val family: String? = null,
    val genus: String? = null,
    val species: String? = null,
    val imageUrl: String? = null,
    val summary: String? = null,
    val wikiUrl: String? = null,
    val gbifUrl: String? = null,
)

/** photos.php: photos of the animal, Korean ones and photos of the living animal first */
@Serializable
data class PhotosResponse(val photos: List<Photo> = emptyList())

@Serializable
data class Photo(
    val url: String,
    val credit: String? = null,
    val license: String? = null,
)

/** encyclopedia.php?action=extras: sightings per month in Korea and one sound */
@Serializable
data class Extras(
    val months: List<Long> = emptyList(),
    val sound: Sound? = null,
    val located: Long? = null,
)

@Serializable
data class Sound(
    val url: String,
    val credit: String? = null,
    val license: String? = null,
    val korea: Boolean = false,
)

/** sightings.php: animal records near a place, newest first */
@Serializable
data class SightingsResponse(
    val count: Int = 0,
    val total: Long = 0,
    val results: List<Sighting> = emptyList(),
    /** true when GBIF could not be reached and the API sent sample records */
    val fallback: Boolean = false,
)

@Serializable
data class Sighting(
    val key: Long? = null,
    val speciesKey: Long? = null,
    val scientificName: String? = null,
    val commonName: String? = null,
    val species: String? = null,
    val taxonGroup: String? = null,
    val image: String? = null,
    val imageCredit: String? = null,
    val imageLicense: String? = null,
    val phylum: String? = null,
    val lat: Double? = null,
    val lng: Double? = null,
    val eventDate: String? = null,
    val locality: String? = null,
    val country: String? = null,
    /** when the record was last changed at its source */
    val updated: String? = null,
) {
    val latin: String get() = species ?: scientificName.orEmpty()
    val displayName: String get() = commonName?.takeIf { it.isNotBlank() }?.let { Names.clean(it, latin) } ?: latin
    val group: MapGroup get() = MapGroup.of(taxonGroup)
}

/** places.php: place suggestions while typing (South Korea), at most 6 */
@Serializable
data class PlacesResponse(val places: List<PlaceHit> = emptyList())

@Serializable
data class PlaceHit(
    val name: String,
    val area: String = "",
    val kind: String = "town",
    val lat: Double,
    val lng: Double,
)

/** geocode.php: a place in South Korea */
@Serializable
data class GeoPlace(val lat: Double, val lng: Double, val displayName: String = "")

/** encyclopedia.php?action=facts: IUCN Red List status */
@Serializable
data class Facts(val iucn: Iucn? = null)

@Serializable
data class Iucn(val code: String? = null, val category: String? = null)
