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

/** The map's search: place, radius and groups → sightings. Every change starts a new search. */
class MapViewModel(private val repository: WildTrackRepository) : ViewModel() {

    var place by mutableStateOf(QuickPlaces.all.first())   // Ulsan, as on the website
        private set
    var radiusKm by mutableStateOf(10)
        private set
    var groups by mutableStateOf(MapGroup.entries.toSet())
        private set
    var result by mutableStateOf<Load<SightingsResponse>>(Load.Loading)
        private set
    var selected by mutableStateOf<Sighting?>(null)
    var placeError by mutableStateOf<String?>(null)
        private set
    var findingPlace by mutableStateOf(false)
        private set

    val limit = 75
    private var job: Job? = null

    init { search() }

    fun choosePlace(p: Place) { place = p; search() }
    fun chooseRadius(km: Int) { radiusKm = km; search() }

    fun toggleGroup(g: MapGroup) {
        val next = if (g in groups) groups - g else groups + g
        if (next.isEmpty()) return            // at least one group stays on
        groups = next
        search()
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
        // All six groups = all animals (empty taxa), as on the website
        val taxa = if (groups.size == MapGroup.entries.size) emptyList() else groups.flatMap { it.taxa }
        job = viewModelScope.launch {
            result = try {
                Load.Ready(repository.sightings(place.lat, place.lng, radiusKm, taxa, limit))
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (e: Exception) {
                Load.Error(e.friendly())
            }
        }
    }
}
