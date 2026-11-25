package com.wildtrack.app.data

import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/**
 * The one place the screens get their data from. Answers are kept in memory while the app runs,
 * so going back to a group or an animal shows it at once. (Later: Room for offline use.)
 */
class WildTrackRepository(private val api: WildTrackApi) {

    private val mutex = Mutex()
    private val topCache = mutableMapOf<String, TopResponse>()
    private val speciesCache = mutableMapOf<Long, Species>()
    private val photosCache = mutableMapOf<Long, List<Photo>>()
    private val extrasCache = mutableMapOf<Long, Extras>()
    private val factsCache = mutableMapOf<Long, Facts>()

    private suspend fun <K, V> cached(map: MutableMap<K, V>, key: K, load: suspend () -> V): V {
        mutex.withLock { map[key] }?.let { return it }
        val value = load()
        mutex.withLock { map[key] = value }
        return value
    }

    suspend fun topSpecies(group: AnimalGroup): TopResponse =
        cached(topCache, group.key) { api.topSpecies(group.taxa.joinToString(",")) }

    suspend fun species(key: Long): Species = cached(speciesCache, key) { api.species(key) }

    /** A species already loaded, without waiting (for the first frame of the animal screen) */
    fun speciesNow(key: Long): Species? = speciesCache[key]

    suspend fun photos(key: Long): List<Photo> = cached(photosCache, key) { api.photos(key).photos }

    suspend fun extras(key: Long): Extras = cached(extrasCache, key) { api.extras(key) }

    suspend fun facts(key: Long): Facts = cached(factsCache, key) { api.facts(key) }

    private val sightingsCache = mutableMapOf<String, SightingsResponse>()

    /** Records near a place; taxa empty = all animals. Sample data (fallback) is not kept. */
    suspend fun sightings(lat: Double, lng: Double, radiusKm: Int, taxa: List<Long>, limit: Int, allKorea: Boolean = false): SightingsResponse {
        val key = if (allKorea) "KR,${taxa.joinToString(",")},$limit" else "$lat,$lng,$radiusKm,${taxa.joinToString(",")},$limit"
        mutex.withLock { sightingsCache[key] }?.let { return it }
        val answer = api.sightings(lat, lng, radiusKm, taxa.joinToString(","), limit, if (allKorea) 1 else null)
        if (!answer.fallback) mutex.withLock { sightingsCache[key] = answer }
        return answer
    }

    suspend fun geocode(query: String): GeoPlace = api.geocode(query)
}
