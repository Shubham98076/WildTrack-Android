package com.wildtrack.app.ui.groups

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.wildtrack.app.data.AnimalIndex
import com.wildtrack.app.data.IndexAnimal
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/** The Encyclopedia start: "Search all animals of South Korea" in the list of about 2,000 animals */
class GroupsViewModel(private val animalIndex: AnimalIndex) : ViewModel() {
    var query by mutableStateOf("")
        private set
    var results by mutableStateOf<List<IndexAnimal>>(emptyList())
        private set
    private var searchJob: Job? = null

    /** The typed text: search after a short pause in typing */
    fun onQueryChange(text: String) {
        query = text
        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            delay(150)
            results = animalIndex.search(text)
        }
    }
}
