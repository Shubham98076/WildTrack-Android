package com.wildtrack.app.ui.group

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.wildtrack.app.data.AnimalGroup
import com.wildtrack.app.data.Species
import com.wildtrack.app.data.TopResponse
import com.wildtrack.app.data.WildTrackRepository
import com.wildtrack.app.ui.common.Load
import com.wildtrack.app.ui.common.friendly
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit

/** Loads the most-recorded animals of one group, then each animal's name and photo */
class GroupViewModel(private val group: AnimalGroup, private val repository: WildTrackRepository) : ViewModel() {

    var top by mutableStateOf<Load<TopResponse>>(Load.Loading)
        private set

    /** Species details as they arrive (the cards fill in one by one) */
    val details = mutableStateMapOf<Long, Species>()

    init { load() }

    fun load() {
        top = Load.Loading
        viewModelScope.launch {
            top = try {
                Load.Ready(repository.topSpecies(group))
            } catch (e: Exception) {
                Load.Error(e.friendly())
            }
            (top as? Load.Ready)?.let { loadDetails(it.data) }
        }
    }

    private fun loadDetails(list: TopResponse) {
        val gate = Semaphore(6)   // at most 6 requests at the same time, kind to the free server
        list.species.forEach { item ->
            if (details.containsKey(item.speciesKey)) return@forEach
            viewModelScope.launch {
                gate.withPermit {
                    runCatching { repository.species(item.speciesKey) }.onSuccess { details[item.speciesKey] = it }
                }
            }
        }
    }
}
