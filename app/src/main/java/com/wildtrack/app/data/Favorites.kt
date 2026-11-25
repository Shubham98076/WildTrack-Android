package com.wildtrack.app.data

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable
import kotlinx.serialization.builtins.ListSerializer

/** An animal the user saved with ♥ */
@Serializable
data class SavedAnimal(
    val key: Long,
    val name: String,
    val latin: String = "",
    val imageUrl: String? = null,
    val records: Long? = null,
    val savedAt: Long = System.currentTimeMillis(),
)

/** The saved animals, kept in favorites.json; the newest first */
class Favorites(private val store: LocalStore) {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val serializer = ListSerializer(SavedAnimal.serializer())
    private val _items = MutableStateFlow<List<SavedAnimal>>(emptyList())
    val items: StateFlow<List<SavedAnimal>> = _items

    init {
        scope.launch { _items.value = store.read(FILE, serializer).orEmpty() }
    }

    fun isSaved(key: Long): Boolean = _items.value.any { it.key == key }

    fun toggle(animal: SavedAnimal) {
        val now = _items.value
        _items.value = if (now.any { it.key == animal.key }) now.filterNot { it.key == animal.key } else listOf(animal) + now
        scope.launch { store.write(FILE, serializer, _items.value) }
    }

    fun remove(key: Long) {
        _items.value = _items.value.filterNot { it.key == key }
        scope.launch { store.write(FILE, serializer, _items.value) }
    }

    private companion object { const val FILE = "favorites.json" }
}
