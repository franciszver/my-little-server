package com.daedalusapps.mylittleserver.update

import android.content.Context
import android.content.Intent
import androidx.core.content.FileProvider
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import java.security.MessageDigest
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

@Serializable
data class UpdateManifest(
    val versionCode: Int,
    val versionName: String,
    val apkUrl: String,
    val sha256: String? = null,
    val notes: String? = null,
)

object UpdateChecker {

    const val DEFAULT_MANIFEST_URL = "https://github.com/franciszver/my-little-server/releases/latest/download/version.json"
    private const val TIMEOUT_MS = 2_500

    private val json = Json { ignoreUnknownKeys = true }

    fun evaluate(currentVersionCode: Int, manifestJson: String): UpdateManifest? {
        val manifest = runCatching { json.decodeFromString<UpdateManifest>(manifestJson) }.getOrNull()
            ?: return null
        if (manifest.versionCode <= currentVersionCode) return null
        if (!manifest.apkUrl.startsWith("http://") && !manifest.apkUrl.startsWith("https://")) return null
        return manifest
    }

    fun verifySha256(bytes: ByteArray, expectedHex: String?): Boolean {
        val expected = expectedHex?.trim()?.takeIf { it.isNotEmpty() } ?: return true
        val digest = MessageDigest.getInstance("SHA-256").digest(bytes)
        val actual = digest.joinToString("") { "%02x".format(it) }
        return actual.equals(expected, ignoreCase = true)
    }

    suspend fun fetchAvailableUpdate(
        manifestUrl: String,
        currentVersionCode: Int,
    ): UpdateManifest? = withContext(Dispatchers.IO) {
        if (manifestUrl.isBlank()) return@withContext null
        runCatching {
            val conn = (URL(manifestUrl).openConnection() as HttpURLConnection).apply {
                connectTimeout = TIMEOUT_MS
                readTimeout = TIMEOUT_MS
                requestMethod = "GET"
            }
            try {
                if (conn.responseCode !in 200..299) return@runCatching null
                val body = conn.inputStream.bufferedReader().use { it.readText() }
                evaluate(currentVersionCode, body)
            } finally {
                conn.disconnect()
            }
        }.getOrNull()
    }

    suspend fun downloadApk(
        context: Context,
        manifest: UpdateManifest,
    ): File? = withContext(Dispatchers.IO) {
        runCatching {
            val conn = (URL(manifest.apkUrl).openConnection() as HttpURLConnection).apply {
                connectTimeout = 5_000
                readTimeout = 15_000
                requestMethod = "GET"
            }
            try {
                if (conn.responseCode !in 200..299) return@runCatching null
                val bytes = conn.inputStream.readBytes()
                if (!verifySha256(bytes, manifest.sha256)) return@runCatching null
                val dir = File(context.cacheDir, "updates").apply { mkdirs() }
                val out = File(dir, "mls-${manifest.versionName}.apk")
                out.writeBytes(bytes)
                out
            } finally {
                conn.disconnect()
            }
        }.getOrNull()
    }

    fun launchApkInstaller(context: Context, apkFile: File) {
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            apkFile,
        )
        val intent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, "application/vnd.android.package-archive")
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(intent)
    }
}
