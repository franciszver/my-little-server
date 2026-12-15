package com.daedalusapps.mylittleserver.update

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class UpdateCheckerTest {

    @Test
    fun evaluateReturnsManifestOnlyWhenRemoteVersionIsNewer() {
        val json = """
            {
              "versionCode": 2,
              "versionName": "1.1.0",
              "apkUrl": "https://example.com/app-release-1.1.0.apk",
              "sha256": "abc123",
              "notes": "v1.1.0 polish"
            }
        """.trimIndent()

        val newer = UpdateChecker.evaluate(currentVersionCode = 1, manifestJson = json)
        assertNotNull(newer)
        assertEquals(2, newer!!.versionCode)
        assertEquals("1.1.0", newer.versionName)

        assertNull(UpdateChecker.evaluate(currentVersionCode = 2, manifestJson = json))
        assertNull(UpdateChecker.evaluate(currentVersionCode = 3, manifestJson = json))
        assertNull(UpdateChecker.evaluate(currentVersionCode = 1, manifestJson = "not-json"))
        assertNull(
            UpdateChecker.evaluate(
                currentVersionCode = 1,
                manifestJson = """{"versionCode":2,"versionName":"1.1.0","apkUrl":"file:///tmp/x.apk"}""",
            ),
        )
    }

    @Test
    fun verifySha256MatchesCaseInsensitivelyAndRejectsMismatch() {
        val bytes = "hello-mls".toByteArray()
        val digest = java.security.MessageDigest.getInstance("SHA-256").digest(bytes)
        val hex = digest.joinToString("") { "%02x".format(it) }

        assertTrue(UpdateChecker.verifySha256(bytes, hex))
        assertTrue(UpdateChecker.verifySha256(bytes, hex.uppercase()))
        assertTrue(UpdateChecker.verifySha256(bytes, null))
        assertTrue(UpdateChecker.verifySha256(bytes, "   "))
        assertFalse(UpdateChecker.verifySha256(bytes, "0000000000000000"))
    }

    @Test
    fun `SaveData ignoredUpdateVersionCode defaults to null and persists`() {
        val base = com.daedalusapps.mylittleserver.save.SaveData(
            seed = 1L,
            rack = com.daedalusapps.mylittleserver.sim.RackState.new("Test", com.daedalusapps.mylittleserver.sim.GameMode.COZY, 1_000L),
            lastWallMs = 1_000L,
            bootNonce = "n",
        )
        assertNull(base.ignoredUpdateVersionCode)
        val ignored = base.copy(ignoredUpdateVersionCode = 33)
        assertEquals(33, ignored.ignoredUpdateVersionCode)
    }

    @Test
    fun `evaluateResult distinguishes Available, UpToDate, and Error`() {
        val newer = """{"versionCode":35,"versionName":"2.9.5","apkUrl":"https://example.com/a.apk"}"""
        val older = """{"versionCode":30,"versionName":"2.9.0","apkUrl":"https://example.com/a.apk"}"""
        assertTrue(UpdateChecker.evaluateResult(34, newer) is UpdateCheckResult.Available)
        assertEquals(UpdateCheckResult.UpToDate, UpdateChecker.evaluateResult(34, older))
        assertTrue(UpdateChecker.evaluateResult(34, "not-json") is UpdateCheckResult.Error)
    }

    @Test
    fun `resolveManifestUrl migrates blank or cleartext http URLs to DEFAULT_MANIFEST_URL`() {
        assertEquals(UpdateChecker.DEFAULT_MANIFEST_URL, UpdateChecker.resolveManifestUrl(null))
        assertEquals(UpdateChecker.DEFAULT_MANIFEST_URL, UpdateChecker.resolveManifestUrl(""))
        assertEquals(UpdateChecker.DEFAULT_MANIFEST_URL, UpdateChecker.resolveManifestUrl("http://100.64.0.1:8080/version.json"))
        assertEquals("https://custom.example.com/version.json", UpdateChecker.resolveManifestUrl("https://custom.example.com/version.json"))
    }
}
