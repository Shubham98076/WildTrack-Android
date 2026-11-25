package com.wildtrack.app.ui.map

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.wildtrack.app.data.MapGroup
import com.wildtrack.app.data.Place
import com.wildtrack.app.data.QuickPlaces
import com.wildtrack.app.data.Sighting
import com.wildtrack.app.data.SightingsResponse
import com.wildtrack.app.data.WildTrackRepository
import com.wildtrack.app.ui.common.Load
import com.wildtrack.app.ui.common.friendly
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

/** One animal shown on the map ("See … on the map" from the animal page) */
data class SpeciesFilter(val key: Long, val name: String)

/**
 * The map's search: place, radius and groups → sightings. Every change starts a new search.
 * With a [species] filter the map shows that animal in all of South Korea instead.
 */
class MapViewModel(private val repository: WildTrackRepository, species: SpeciesFilter? = null) : ViewModel() {

    var place by mutableStateOf(QuickPlaces.all.first())   // Ulsan, as on the website
        private set
    var radiusKm by mutableStateOf(10)
        private set
    var groups by mutableStateOf(MapGroup.entries.toSet())
        private set
    var species by mutableStateOf(species)
        private set
    var result by mutableStateOf<Load<SightingsResponse>>(Load.Loading)
        private set
    var selected by mutableStateOf<Sighting?>(null)
    var placeError by mutableStateOf<String?>(null)
        private set
    var findingPlace by mutableStateOf(false)
        private set

    val limit get() = if (species != null) 300 else 75
    private var job: Job? = null

    init { search() }

    fun choosePlace(p: Place) { place = p; species = null; search() }
    fun chooseRadius(km: Int) { radiusKm = km; species = null; search() }
    fun clearSpecies() { species = null; search() }

    fun toggleGroup(g: MapGroup) {
        val next = if (g in groups) groups - g else groups + g
        if (next.isEmpty()) return            // at least one group stays on
        groups = next
        search()
    }

    /** "Near me": the phone's position (or a message when it is unknown) */
    fun useMyLocation(lat: Double?, lng: Double?) {
        if (lat == null || lng == null) {
            placeError = "Your location is not known yet. Turn on location and try again."
            return
        }
        placeError = if (lat !in 33.0..38.7 || lng !in 124.5..131.0) "You seem to be outside South Korea: animals near you may be few." else null
        choosePlace(Place("Near me", lat, lng))
    }

    /** Find a typed place with the website's geocoder (South Korea only), then search there */
    fun findPlace(query: String) {
        if (query.isBlank()) return
        placeError = null
        findingPlace = true
        viewModelScope.launch {
            try {
                val p = repository.geocode(query.trim())
                choosePlace(Place(p.displayName.substringBefore(",").ifBlank { query.trim() }, p.lat, p.lng))
            } catch (e: retrofit2.HttpException) {
                placeError = if (e.code() == 404) "Place not found in South Korea. Try a different spelling." else e.friendly()
            } catch (e: Exception) {
                placeError = e.friendly()
            } finally {
                findingPlace = false
            }
        }
    }

    fun search() {
        job?.cancel()
        selected = null
        result = Load.Loading
        val sp = species
        // One animal: its key, in all of South Korea. Else all six groups = all animals (empty taxa).
        val taxa: List<Long> = when {
            sp != null -> listOf(sp.key)
            groups.size == MapGroup.entries.size -> emptyList()
            else -> groups.flatMap { it.taxa }.map { it.toLong() }
        }
        job = viewModelScope.launch {
            result = try {
                Load.Ready(repository.sightings(place.lat, place.lng, radiusKm, taxa, limit, allKorea = sp != null))
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (e: Exception) {
                Load.Error(e.friendly())
            }
        }
    }
}
