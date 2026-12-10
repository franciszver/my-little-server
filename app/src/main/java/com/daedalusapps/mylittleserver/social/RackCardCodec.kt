package com.daedalusapps.mylittleserver.social

import java.util.Base64
import javax.crypto.Mac
import javax.crypto.spec.SecretKeySpec
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

@Serializable
data class RackCard(
    val name: String,
    val stage: Int,
    val skinId: String,
    val streakDays: Int,
    val mood: String,
    val note: String? = null,
    val isPing: Boolean = false,
)

object RackCardCodec {

    const val NOTE_MAX_CHARS = 40

    private const val PREFIX = "rackcard"

    private val json = Json { encodeDefaults = true }

    fun encode(card: RackCard): String? {
        val note = card.note
        if (note != null && note.length > NOTE_MAX_CHARS) return null
        val payload = Base64.getUrlEncoder().withoutPadding()
            .encodeToString(json.encodeToString(card).toByteArray(Charsets.UTF_8))
        return "$PREFIX.$payload.${signature(payload)}"
    }

    fun decode(code: String): RackCard? {
        val parts = code.split(".")
        if (parts.size != 3 || parts[0] != PREFIX) return null
        val payload = parts[1]
        if (parts[2] != signature(payload)) return null
        val decoded = try {
            String(Base64.getUrlDecoder().decode(payload), Charsets.UTF_8)
        } catch (e: IllegalArgumentException) {
            return null
        }
        return try {
            json.decodeFromString<RackCard>(decoded)
        } catch (e: Exception) {
            null
        }
    }

    private fun signature(payload: String): String {
        val mac = Mac.getInstance("HmacSHA256")
        mac.init(SecretKeySpec(SIGNING_KEY.toByteArray(Charsets.UTF_8), "HmacSHA256"))
        return Base64.getUrlEncoder().withoutPadding().encodeToString(mac.doFinal(payload.toByteArray(Charsets.UTF_8)))
    }

    // Embedded in the APK. This stops casual forgery and tampering between
    // friends. It is not a security boundary; anyone with the APK can read
    // the key.
    private const val SIGNING_KEY = "mls-v1-rackcard"
}
