package com.daedalusapps.mylittleserver.social

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class RackCardCodecTest {

    private val card = RackCard(
        name = "Rackie",
        stage = 3,
        skinId = "classic",
        streakDays = 12,
        mood = "content",
        note = "visit my rack",
        isPing = false,
    )

    @Test
    fun encodeDecodeRoundTripPreservesFields() {
        val code = RackCardCodec.encode(card)!!
        val decoded = RackCardCodec.decode(code)
        assertEquals(card, decoded)
    }

    @Test
    fun tamperedPayloadIsRejected() {
        val code = RackCardCodec.encode(card)!!
        val parts = code.split(".")
        val flipped = parts[1].take(1) + (if (parts[1][1] == 'A') 'B' else 'A') + parts[1].drop(2)
        assertNull(RackCardCodec.decode(listOf(parts[0], flipped, parts[2]).joinToString(".")))
    }

    @Test
    fun forgedSignatureIsRejected() {
        val code = RackCardCodec.encode(card)!!
        val parts = code.split(".")
        val forged = parts[0] + "." + parts[1] + "." + "AAAA"
        assertNull(RackCardCodec.decode(forged))
    }

    @Test
    fun noteLongerThanFortyCharsIsRejectedAtEncode() {
        assertNull(RackCardCodec.encode(card.copy(note = "x".repeat(41))))
    }

    @Test
    fun noteOfExactlyFortyCharsIsAllowed() {
        assertNotNull(RackCardCodec.encode(card.copy(note = "x".repeat(40))))
    }

    @Test
    fun pingReturnCodeRoundTrips() {
        val ping = card.copy(note = null, isPing = true)
        val decoded = RackCardCodec.decode(RackCardCodec.encode(ping)!!)!!
        assertTrue(decoded.isPing)
        assertNull(decoded.note)
    }

    @Test
    fun codeIsUrlSafeBase64() {
        val code = RackCardCodec.encode(card)!!
        assertTrue(code.all { it.isLetterOrDigit() || it == '-' || it == '_' || it == '.' })
    }

    @Test
    fun stickyNoteIsCappedAtFortyChars() {
        val note = com.daedalusapps.mylittleserver.save.StickyNote(
            fromName = "friend",
            message = "a".repeat(60),
            wallMs = 1_000L,
        )
        assertEquals(40, note.trimmedMessage().length)
    }
}
