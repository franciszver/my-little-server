package com.daedalusapps.mylittleserver.save

import kotlinx.serialization.json.Json

object SaveBackup {

    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
        prettyPrint = true
    }

    fun exportJson(save: SaveData): String = json.encodeToString(save)

    fun importJson(raw: String): SaveData? {
        val parsed = runCatching { json.decodeFromString<SaveData>(raw) }.getOrNull() ?: return null
        if (parsed.version > SaveData.CURRENT_VERSION) return null
        return parsed
    }
}
