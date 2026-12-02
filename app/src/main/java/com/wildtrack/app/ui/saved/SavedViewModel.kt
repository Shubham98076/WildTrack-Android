package com.wildtrack.app.ui.saved

import androidx.lifecycle.ViewModel
import com.wildtrack.app.data.Favorites
import com.wildtrack.app.data.SavedAnimal
import kotlinx.coroutines.flow.StateFlow

/** The Saved page: the saved animals (newest first), and removing one */
class SavedViewModel(private val favorites: Favorites) : ViewModel() {
    val items: StateFlow<List<SavedAnimal>> = favorites.items

    fun remove(key: Long) = favorites.remove(key)
}
