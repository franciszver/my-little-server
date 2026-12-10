package com.daedalusapps.mylittleserver.social

import com.daedalusapps.mylittleserver.save.SaveData
import com.daedalusapps.mylittleserver.sim.DailyQuestEngine
import com.daedalusapps.mylittleserver.sim.Progression
import java.net.HttpURLConnection
import java.net.URL
import java.time.Instant
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

object GitHubActivityEngine {

    const val BONUS_CREDITS = 30
    const val BONUS_XP = 15
    private const val MS_PER_DAY = 86_400_000L

    private val qualifyingTypes = setOf("PushEvent", "PullRequestEvent", "IssuesEvent", "CreateEvent")
    private val typeRegex = Regex("\"type\"\\s*:\\s*\"([^\"]+)\"")
    private val dateRegex = Regex("\"created_at\"\\s*:\\s*\"([^\"]+)\"")

    fun sanitizeUsername(raw: String): String =
        raw.trim().filter { it.isLetterOrDigit() || it == '-' }.take(39)

    fun parseEventDays(jsonText: String): Set<Long> {
        val days = mutableSetOf<Long>()
        val chunks = jsonText.split(Regex("\\}\\s*,\\s*\\{"))
        for (chunk in chunks) {
            val type = typeRegex.find(chunk)?.groupValues?.getOrNull(1)
            val created = dateRegex.find(chunk)?.groupValues?.getOrNull(1) ?: continue
            if (type == null || type in qualifyingTypes) {
                val epochMs = runCatching { Instant.parse(created).toEpochMilli() }.getOrNull() ?: continue
                days += (epochMs / MS_PER_DAY)
            }
        }
        return days
    }

    fun applySync(save: SaveData, activeDayEpochs: Set<Long>, todayEpoch: Long): SaveData {
        var streak = 0
        var cursor = todayEpoch
        while (cursor in activeDayEpochs) {
            streak++
            cursor--
        }
        if (streak == 0 && (todayEpoch - 1L) in activeDayEpochs) {
            cursor = todayEpoch - 1L
            while (cursor in activeDayEpochs) {
                streak++
                cursor--
            }
        }
        var updated = save.copy(githubStreakDays = streak)
        if (todayEpoch in activeDayEpochs && save.lastGithubBonusDayEpoch != todayEpoch) {
            val rack = Progression.checkEvolution(
                updated.rack.copy(
                    credits = updated.rack.credits + BONUS_CREDITS,
                    xp = updated.rack.xp + BONUS_XP,
                ),
            )
            updated = DailyQuestEngine.recordCheckIn(
                updated.copy(rack = rack, lastGithubBonusDayEpoch = todayEpoch),
                todayEpoch,
            )
        }
        return updated
    }

    suspend fun fetchPublicEventDays(username: String): Set<Long>? = withContext(Dispatchers.IO) {
        val clean = sanitizeUsername(username)
        if (clean.isEmpty()) return@withContext null
        runCatching {
            val conn = (URL("https://api.github.com/users/$clean/events/public").openConnection() as HttpURLConnection).apply {
                connectTimeout = 3_000
                readTimeout = 3_000
                setRequestProperty("User-Agent", "MyLittleServer")
                setRequestProperty("Accept", "application/vnd.github+json")
            }
            try {
                if (conn.responseCode != 200) return@runCatching null
                val body = conn.inputStream.bufferedReader().readText()
                parseEventDays(body)
            } finally {
                conn.disconnect()
            }
        }.getOrNull()
    }
}
