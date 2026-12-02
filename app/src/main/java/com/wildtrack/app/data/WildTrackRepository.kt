package com.wildtrack.app.data

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.serialization.KSerializer
import kotlinx.serialization.builtins.ListSerializer

/**
 * The one place the screens get their data from.
 * 1. An answer already loaded while the app runs is given at once (memory).
 * 2. Otherwise it is asked from the WildTrack API, and a copy is saved on the phone.
 * 3. If the API cannot be reached (no internet), the saved copy is given, and [offline] turns on.
 */
class WildTrackRepository(private val api: WildTrackApi, private val store: LocalStore) {

    private val mutex = Mutex()
    private val memory = mutableMapOf<String, Any>()

    private val _offline = MutableStateFlow(false)
    /** true while the app is showing saved copies because the server could not be reached */
    val offline: StateFlow<Boolean> = _offline

    @Suppress("UNCHECKED_CAST")
    private suspend fun <T : Any> get(file: String, serializer: KSerializer<T>, save: (T) -> Boolean = { true }, load: suspend () -> T): T {
        mutex.withLock { memory[file] }?.let { return it as T }
        val value = try {
            load().also { _offline.value = false; if (save(it)) store.write(file, serializer, it) }
        } catch (e: Exception) {
            if (e is kotlinx.coroutines.CancellationException) throw e
            val saved = store.read(file, serializer) ?: throw e
            _offline.value = true
            saved
        }
        mutex.withLock { memory[file] = value }
        return value
    }

    suspend fun topSpecies(group: AnimalGroup): TopResponse =
        get("top-${group.key}.json", TopResponse.serializer()) { api.topSpecies(group.taxa.joinToString(",")) }

    suspend fun species(key: Long): Species = get("species-$key.json", Species.serializer()) { api.species(key) }

    /** A species already loaded, without waiting (for the first frame of the animal screen) */
    fun speciesNow(key: Long): Species? = memory["species-$key.json"] as? Species

    suspend fun photos(key: Long): List<Photo> = get("photos-$key.json", ListSerializer(Photo.serializer())) { api.photos(key).photos }

    suspend fun extras(key: Long): Extras = get("extras-$key.json", Extras.serializer()) { api.extras(key) }

    suspend fun facts(key: Long): Facts = get("facts-$key.json", Facts.serializer()) { api.facts(key) }

    /** Records near a place (or one animal in all of Korea); taxa empty = all animals. Sample data is not kept. */
    suspend fun sightings(
        lat: Double, lng: Double, radiusKm: Int, taxa: List<Long>, limit: Int,
        allKorea: Boolean = false, from: String? = null, to: String? = null,
    ): SightingsResponse {
        val id = (if (allKorea) "KR,${taxa.joinToString(",")},$limit" else "$lat,$lng,$radiusKm,${taxa.joinToString(",")},$limit") + ",$from,$to"
        return get("sightings-${id.hashCode()}.json", SightingsResponse.serializer(), save = { !it.fallback }) {
            api.sightings(lat, lng, radiusKm, taxa.joinToString(","), limit, if (allKorea) 1 else null, from, to)
        }.also { if (it.fallback) mutex.withLock { memory.remove("sightings-${id.hashCode()}.json") } }
    }

    suspend fun geocode(query: String): GeoPlace = api.geocode(query)

    /** Place suggestions while typing (not saved: they are only useful online) */
    suspend fun places(query: String, lat: Double?, lng: Double?): List<PlaceHit> = api.places(query, lat, lng).places
}
