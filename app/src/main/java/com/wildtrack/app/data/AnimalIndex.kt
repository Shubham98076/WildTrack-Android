package com.wildtrack.app.data

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

/**
 * The 2,000 animals recorded most in South Korea (assets/korea-animals.json, the same list as the
 * website's public/data). It is inside the app, so search works at once and without internet.
 */
@Serializable
data class IndexAnimal(
    @SerialName("k") val key: Long,
    @SerialName("n") val name: String? = null,
    @SerialName("s") val scientific: String,
    @SerialName("c") val className: String? = null,
    @SerialName("r") val records: Long = 0,
    @SerialName("ko") val korean: List<String> = emptyList(),
) {
    /** English name if there is one, else the scientific name */
    val displayName: String get() = name?.takeIf { it.isNotBlank() }?.let { Names.clean(it, scientific) } ?: scientific

    /** "Bird", "Insect", … from the class, for the search results */
    val kind: String get() = when (className) {
        "Mammalia" -> "Mammal"
        "Aves" -> "Bird"
        "Squamata", "Testudines", "Crocodylia", "Reptilia" -> "Reptile"
        "Amphibia" -> "Amphibian"
        "Actinopterygii", "Elasmobranchii" -> "Fish"
        "Insecta" -> "Insect"
        "Arachnida" -> "Spider & relatives"
        "Malacostraca", "Copepoda", "Maxillopoda", "Branchiopoda" -> "Crab & shrimp"
        "Gastropoda", "Bivalvia", "Polyplacophora", "Cephalopoda" -> "Snail & shellfish"
        "Polychaeta", "Clitellata" -> "Worm"
        "Asteroidea", "Echinoidea", "Ophiuroidea", "Holothuroidea" -> "Starfish & urchin"
        else -> "Animal"
    }
}

class AnimalIndex(private val context: Context) {

    private val mutex = Mutex()
    private var animals: List<IndexAnimal>? = null
    private val json = Json { ignoreUnknownKeys = true }

    suspend fun all(): List<IndexAnimal> = mutex.withLock {
        animals ?: withContext(Dispatchers.IO) {
            context.assets.open("korea-animals.json").bufferedReader().use { json.decodeFromString<List<IndexAnimal>>(it.readText()) }
        }.also { animals = it }
    }

    /**
     * Animals matching the query, best first: whole name, then names that start with it, then a word
     * that starts with it, then names that contain it; ties go to the animal with more records.
     * Works with English ("water deer"), scientific ("Pica pica") and Korean ("고라니") names.
     */
    suspend fun search(query: String, limit: Int = 40): List<IndexAnimal> {
        val q = query.trim().lowercase()
        if (q.length < 2 && !HANGUL.containsMatchIn(q)) return emptyList()
        return withContext(Dispatchers.Default) {
            all().mapNotNull { a ->
                val names = buildList {
                    a.name?.let { add(it.lowercase()) }
                    add(a.scientific.lowercase())
                    addAll(a.korean)
                }
                val score = names.maxOf { score(it, q) }
                if (score > 0) a to score else null
            }
                .sortedWith(compareByDescending<Pair<IndexAnimal, Int>> { it.second }.thenByDescending { it.first.records })
                .take(limit)
                .map { it.first }
        }
    }

    private fun score(name: String, q: String): Int = when {
        name == q -> 4
        name.startsWith(q) -> 3
        name.split(' ', '-', '/').any { it.startsWith(q) } -> 2
        name.contains(q) -> 1
        else -> 0
    }

    private companion object {
        val HANGUL = Regex("[\\uAC00-\\uD7A3\\u3131-\\u318E]")
    }
}
