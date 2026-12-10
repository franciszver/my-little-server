package com.daedalusapps.mylittleserver.save

import java.io.File
import kotlinx.serialization.json.Json

class SaveRepository(private val file: File) {

    companion object {
        const val SAVE_FILE_NAME = "rack.json"
    }

    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    fun load(): SaveData? {
        if (!file.exists()) return null
        val text = try {
            file.readText()
        } catch (e: Exception) {
            return null
        }
        val data = try {
            json.decodeFromString<SaveData>(text)
        } catch (e: Exception) {
            return null
        }
        if (data.version > SaveData.CURRENT_VERSION) return null
        return data
    }

    fun save(data: SaveData) {
        val parent = file.parentFile
        if (parent != null) parent.mkdirs()
        val temp = File(file.parentFile, file.name + ".tmp")
        temp.writeText(json.encodeToString(data))
        if (!temp.renameTo(file)) {
            file.delete()
            if (!temp.renameTo(file)) {
                temp.delete()
                throw java.io.IOException("Could not atomically replace ${file.name}")
            }
        }
    }
}
