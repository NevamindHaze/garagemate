package com.nevamind.meteorcare.data

import android.content.Context
import kotlinx.serialization.json.Json
import java.io.File

/** Persists [AppData] as a single JSON file in the app's private storage. */
class Repository(context: Context) {

    private val file = File(context.filesDir, "meteorcare.json")
    private val json = Json {
        prettyPrint = true
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    fun load(): AppData =
        try {
            if (file.exists()) json.decodeFromString(AppData.serializer(), file.readText())
            else AppData()
        } catch (_: Exception) {
            AppData()
        }

    fun save(data: AppData) {
        try {
            file.writeText(json.encodeToString(AppData.serializer(), data))
        } catch (_: Exception) {
            // On-device storage failure: keep the in-memory state rather than crash.
        }
    }
}
