package com.example.watchvault.data.local

import android.content.Context
import com.example.watchvault.data.model.WatchlistItem
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.File

class WatchlistStorage(
    private val storageFile: File,
    private val onError: (String, Throwable) -> Unit = { _, _ -> }
) {
    constructor(
        context: Context,
        onError: (String, Throwable) -> Unit = { _, _ -> }
    ) : this(File(context.filesDir, FILE_NAME), onError)

    private val json = Json {
        prettyPrint = true
        ignoreUnknownKeys = true
        coerceInputValues = true
    }

    fun loadWatchlist(): List<WatchlistItem> {
        if (!storageFile.exists()) {
            return emptyList()
        }
        return try {
            val rawText = storageFile.readText(Charsets.UTF_8)
            if (rawText.isBlank()) {
                emptyList()
            } else {
                json.decodeFromString<List<WatchlistItem>>(rawText)
            }
        } catch (e: Exception) {
            onError("Failed to read watchlist JSON, falling back to empty list", e)
            emptyList()
        }
    }

    fun saveWatchlist(items: List<WatchlistItem>) {
        try {
            storageFile.parentFile?.mkdirs()
            val encoded = json.encodeToString(items)
            val tempFile = File(storageFile.parentFile, "${storageFile.name}.tmp")
            tempFile.writeText(encoded, Charsets.UTF_8)
            if (!tempFile.renameTo(storageFile)) {
                storageFile.writeText(encoded, Charsets.UTF_8)
                tempFile.delete()
            }
        } catch (e: Exception) {
            onError("Failed to save watchlist JSON", e)
        }
    }

    companion object {
        private const val FILE_NAME = "watchlist.json"
    }
}
