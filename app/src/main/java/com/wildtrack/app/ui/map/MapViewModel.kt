package com.wildtrack.app.ui.map

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.wildtrack.app.data.AnimalIndex
import com.wildtrack.app.data.IndexAnimal
import com.wildtrack.app.data.Iucn
import com.wildtrack.app.data.MapGroup
import com.wildtrack.app.data.Place
import com.wildtrack.app.data.PlaceHit
import com.wildtrack.app.data.QuickPlaces
import com.wildtrack.app.data.Sighting
import com.wildtrack.app.data.SightingsResponse
import com.wildtrack.app.data.Species
import com.wildtrack.app.data.WildTrackRepository
import com.wildtrack.app.ui.common.Load
import com.wildtrack.app.ui.common.friendly
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/** One animal shown on the map in all of South Korea ("See … on the map" from the Encyclopedia) */
data class SpeciesFilter(val key: Long, val name: String)

/** "Find an Animal": the typed keyword and the animals it found (one when a suggestion was picked) */
data class AnimalFilter(val query: String, val animals: List<FoundAnimal>)

data class FoundAnimal(val key: Long, val name: String, val group: MapGroup?)

/**
 * The Map page, as on the website (js/app.js): every setting searches by itself (after a short
 * pause), the bar above the map says what is shown, the table shows 10 sightings a page, and a
 * sighting picked on the map or in the table opens its Species Profile.
 */
class MapViewModel(
    private val repository: WildTrackRepository,
    private val animalIndex: AnimalIndex,
    species: SpeciesFilter? = null,
) : ViewModel() {

    // ---- the search settings ----
    var place by mutableStateOf(QuickPlaces.start)
        private set
    var radiusKm by mutableIntStateOf(10)
        private set
    var limit by mutableIntStateOf(if (species != null) 300 else 75)
        private set
    var groups by mutableStateOf(MapGroup.entries.toSet())
        private set
    var fromDate by mutableStateOf<String?>(null)
        private set
    var toDate by mutableStateOf<String?>(null)
        private set
    var animalFilter by mutableStateOf<AnimalFilter?>(null)
        private set
    /** One animal in all of South Korea (from the Encyclopedia) */
    var species by mutableStateOf(species)
        private set
    /** Where Locate Me found the phone (the blue dot) */
    var myLocation by mutableStateOf<Pair<Double, Double>?>(null)
        private set

    // ---- what was found ----
    var result by mutableStateOf<Load<SightingsResponse>>(Load.Loading)
        private set
    var page by mutableIntStateOf(0)
        private set
    var selected by mutableStateOf<Sighting?>(null)
        private set
    var message by mutableStateOf<String?>(null)
        private set
    var locating by mutableStateOf(false)

    // ---- the Species Profile of the selected sighting ----
    var profileSpecies by mutableStateOf<Species?>(null)
        private set
    var profileIucn by mutableStateOf<Iucn?>(null)
        private set

    // ---- place suggestions while typing ----
    var placeHits by mutableStateOf<List<PlaceHit>>(emptyList())
        private set
    var findingPlace by mutableStateOf(false)
        private set

    // ---- animal suggestions while typing (Find an Animal) ----
    var animalHits by mutableStateOf<List<IndexAnimal>>(emptyList())
        private set
    private var animalJob: Job? = null

    val pageSize = 10
    private var searchJob: Job? = null
    private var suggestJob: Job? = null
    private var profileJob: Job? = null

    init { search() }

    /** "Ulsan · 10 km · all animals · max 75", the text after "✓ Showing" */
    val summary: String
        get() {
            val sp = species
            if (sp != null) return "${sp.name} · all of South Korea · max $limit"
            val allGroups = groups.size == MapGroup.entries.size
            val what = when {
                animalFilter != null -> if (allGroups) "" else groups.joinToString(", ") { it.label }
                allGroups -> "all animals"
                else -> groups.joinToString(", ") { it.label }
            }
            val dates = if (fromDate != null || toDate != null) "${fromDate ?: "…"} to ${toDate ?: "today"}" else ""
            return listOf(place.name, "$radiusKm km", what, dates, "max $limit").filter { it.isNotEmpty() }.joinToString(" · ")
        }

    fun choosePlace(p: Place) { place = p; species = null; placeHits = emptyList(); message = null; scheduleSearch(0) }
    fun chooseRadius(km: Int) { radiusKm = km; species = null; scheduleSearch() }
    fun chooseLimit(n: Int) { limit = n.coerceIn(30, 1000); scheduleSearch() }

    /** The legend and the switches turn a group on or off (at least one stays on) */
    fun toggleGroup(g: MapGroup) {
        val next = if (g in groups) groups - g else groups + g
        if (next.isEmpty()) { message = "At least one animal group must stay on."; return }
        groups = next
        scheduleSearch()
    }

    fun setDates(from: String?, to: String?) {
        if (from != null && to != null && from > to) { message = "The From date must be on or before the To date."; return }
        fromDate = from; toDate = to
        scheduleSearch(0)
    }

    fun clearSpecies() { species = null; scheduleSearch(0) }

    /** Find an Animal: show only these animals (within the place and radius) */
    fun showAnimals(filter: AnimalFilter?) { animalFilter = filter; species = null; scheduleSearch(0) }

    /** Animal suggestions for the typed text, a moment after typing stops */
    fun suggestAnimals(text: String) {
        animalJob?.cancel()
        if (text.isBlank() || text == animalFilter?.query) { animalHits = emptyList(); return }
        animalJob = viewModelScope.launch {
            delay(150)
            animalHits = animalIndex.search(text, limit = 6)
        }
    }

    fun clearAnimalHits() { animalJob?.cancel(); animalHits = emptyList() }

    /** A suggestion picked: show only that animal */
    fun pickAnimal(a: IndexAnimal) {
        clearAnimalHits()
        showAnimals(AnimalFilter(a.displayName, listOf(a.toFound())))
    }

    /** Enter in the animal box: every animal the word fits ([onFound] when there is at least one) */
    fun findAnimals(query: String, onFound: () -> Unit) {
        clearAnimalHits()
        val q = query.trim()
        if (q.isEmpty()) { showAnimals(null); return }
        viewModelScope.launch {
            val all = animalIndex.search(q, limit = 40)
            showAnimals(AnimalFilter(q, all.map { it.toFound() }))
            if (all.isNotEmpty()) onFound()
        }
    }

    private fun IndexAnimal.toFound() = FoundAnimal(key, displayName, className?.let { MapGroup.of(it) })

    fun dismissMessage() { message = null }

    /** Locate Me: the phone's position, or a message when it is unknown */
    fun useMyLocation(lat: Double?, lng: Double?) {
        locating = false
        if (lat == null || lng == null) {
            message = "Your location is not known yet. Turn on location and try again."
            return
        }
        myLocation = lat to lng
        message = if (lat !in 33.0..38.7 || lng !in 124.5..131.0) "You seem to be outside South Korea: animals near you may be few." else null
        choosePlace(Place("My Location", lat, lng))
    }

    /** Place suggestions for the typed text (api/places.php), a moment after typing stops */
    fun suggestPlaces(text: String) {
        suggestJob?.cancel()
        if (text.trim().length < 2) { placeHits = emptyList(); return }
        suggestJob = viewModelScope.launch {
            delay(250)
            placeHits = runCatching { repository.places(text.trim(), place.lat, place.lng) }.getOrDefault(emptyList())
        }
    }

    fun clearPlaceHits() { suggestJob?.cancel(); placeHits = emptyList() }

    /** Enter in the place box: the first suggestion, or else the website's geocoder */
    fun findPlace(query: String) {
        val q = query.trim()
        if (q.isEmpty()) { message = "Type a place name, for example \"Busan\" or \"Jirisan\"."; return }
        placeHits.firstOrNull()?.let { choosePlace(Place(it.name, it.lat, it.lng)); return }
        findingPlace = true
        viewModelScope.launch {
            try {
                val p = repository.geocode(q)
                choosePlace(Place(p.displayName.substringBefore(",").ifBlank { q }, p.lat, p.lng))
            } catch (e: retrofit2.HttpException) {
                message = if (e.code() == 404) "\"$q\" was not found in South Korea. Try a different spelling." else e.friendly()
            } catch (e: Exception) {
                message = e.friendly()
            } finally {
                findingPlace = false
            }
        }
    }

    fun goToPage(p: Int) {
        val total = (result as? Load.Ready)?.data?.results?.size ?: 0
        page = p.coerceIn(0, ((total - 1) / pageSize).coerceAtLeast(0))
    }

    /** A sighting picked on the map or in the table: its page, and its Species Profile */
    fun select(s: Sighting?) {
        selected = s
        profileSpecies = null
        profileIucn = null
        profileJob?.cancel()
        if (s == null) return
        val i = (result as? Load.Ready)?.data?.results?.indexOf(s) ?: -1
        if (i >= 0) page = i / pageSize
        val key = s.speciesKey ?: return
        profileJob = viewModelScope.launch {
            launch { profileSpecies = runCatching { repository.species(key) }.getOrNull() }
            launch { profileIucn = runCatching { repository.facts(key).iucn }.getOrNull() }
        }
    }

    /** A setting changed: search again after a short pause, so quick taps make one search */
    private fun scheduleSearch(delayMs: Long = 300) {
        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            delay(delayMs)
            runSearch()
        }
    }

    fun search() = scheduleSearch(0)

    private suspend fun runSearch() {
        select(null)
        page = 0
        result = Load.Loading
        val sp = species
        val animals = animalFilter?.animals?.filter { it.group == null || it.group in groups }
        // One animal: its key. Else all six groups = all animals (empty taxa), or the groups switched on.
        val taxa: List<Long> = when {
            sp != null -> listOf(sp.key)
            animals != null -> animals.map { it.key }
            groups.size == MapGroup.entries.size -> emptyList()
            else -> groups.flatMap { it.taxa }.map { it.toLong() }
        }
        if (animals != null && animals.isEmpty()) {
            result = Load.Ready(SightingsResponse())
            return
        }
        result = try {
            Load.Ready(repository.sightings(place.lat, place.lng, radiusKm, taxa, limit, allKorea = sp != null, from = fromDate, to = toDate))
        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
        } catch (e: Exception) {
            Load.Error(e.friendly())
        }
    }
}
