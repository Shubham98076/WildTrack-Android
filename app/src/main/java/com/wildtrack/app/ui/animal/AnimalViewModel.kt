package com.wildtrack.app.ui.animal

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.wildtrack.app.data.Extras
import com.wildtrack.app.data.Facts
import com.wildtrack.app.data.Favorites
import com.wildtrack.app.data.Names
import com.wildtrack.app.data.SavedAnimal
import com.wildtrack.app.data.Photo
import com.wildtrack.app.data.Species
import com.wildtrack.app.data.WildTrackRepository
import com.wildtrack.app.ui.common.Load
import com.wildtrack.app.ui.common.friendly
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

/**
 * One animal: its details first, then photos, extras (months + sound) and the IUCN status
 * load at the same time. Only the details are needed to show the screen; the rest fills in.
 */
class AnimalViewModel(
    private val key: Long,
    private val repository: WildTrackRepository,
    private val favorites: Favorites,
) : ViewModel() {

    /** The saved animals, to show "♥ Saved" when this one is among them */
    val saved: StateFlow<List<SavedAnimal>> = favorites.items

    /** ♡ Save / ♥ Saved: save this animal (with its first photo), or remove it again */
    fun toggleSaved(records: Long?) {
        val s = (species as? Load.Ready)?.data ?: return
        favorites.toggle(SavedAnimal(key, Names.display(s), s.species ?: s.scientificName.orEmpty(), photos.firstOrNull()?.url ?: s.imageUrl, records))
    }


    var species by mutableStateOf<Load<Species>>(repository.speciesNow(key)?.let { Load.Ready(it) } ?: Load.Loading)
        private set
    var photos by mutableStateOf<List<Photo>>(emptyList())
        private set
    var extras by mutableStateOf<Extras?>(null)
        private set
    var facts by mutableStateOf<Facts?>(null)
        private set

    init { load() }

    fun load() {
        if (species !is Load.Ready) species = Load.Loading
        viewModelScope.launch {
            species = try { Load.Ready(repository.species(key)) } catch (e: Exception) { Load.Error(e.friendly()) }
        }
        viewModelScope.launch { runCatching { repository.photos(key) }.onSuccess { photos = it } }
        viewModelScope.launch { runCatching { repository.extras(key) }.onSuccess { extras = it } }
        viewModelScope.launch { runCatching { repository.facts(key) }.onSuccess { facts = it } }
    }
}
