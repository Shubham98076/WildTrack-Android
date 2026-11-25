package com.wildtrack.app.data

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.KSerializer
import kotlinx.serialization.json.Json
import java.io.File

/**
 * Small JSON files in the app's private folder: the offline copy of what the user has seen, and
 * the saved animals. (Simple on purpose: no database is needed for a few hundred small answers.)
 */
class LocalStore(context: Context) {

    private val dir = File(context.filesDir, "wildtrack").apply { mkdirs() }
    private val json = Json { ignoreUnknownKeys = true; coerceInputValues = true }

    suspend fun <T> write(name: String, serializer: KSerializer<T>, value: T) = withContext(Dispatchers.IO) {
        runCatching { File(dir, name).writeText(json.encodeToString(serializer, value)) }
        Unit
    }

    suspend fun <T> read(name: String, serializer: KSerializer<T>): T? = withContext(Dispatchers.IO) {
        runCatching { json.decodeFromString(serializer, File(dir, name).readText()) }.getOrNull()
    }
}
