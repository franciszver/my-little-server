package com.daedalusapps.mylittleserver.sim

import com.daedalusapps.mylittleserver.save.SaveData
import kotlin.random.Random
import kotlinx.serialization.Serializable

@Serializable
enum class DailyQuestKind {
    BOOP,
    CARE_LOOP,
    COOLING,
    SECURITY,
    STORAGE,
    POWER,
    RESOLVE_EVENT,
    KEEP_HEALTHY,
}

@Serializable
data class DailyQuest(
    val id: String,
    val kind: DailyQuestKind,
    val title: String,
    val target: Int,
    val progress: Int = 0,
    val rewardCredits: Int,
    val claimed: Boolean = false,
) {
    val isComplete: Boolean get() = progress >= target
}

@Serializable
data class DailyQuestState(
    val dayEpoch: Long = -1L,
    val quests: List<DailyQuest> = emptyList(),
    val bonusClaimed: Boolean = false,
) {
    val allClaimed: Boolean get() = quests.isNotEmpty() && quests.all { it.claimed }
}

object DailyQuestEngine {

    const val BONUS_CHEST_CREDITS = 50
    const val BONUS_CHEST_XP = 25
    private const val MS_PER_DAY = 86_400_000L

    fun dayEpochFor(wallMs: Long): Long = wallMs / MS_PER_DAY

    fun howTo(kind: DailyQuestKind, rackName: String = "your server"): String = when (kind) {
        DailyQuestKind.BOOP -> "Tap $rackName above (or feed Data Packets / widget Boop)"
        DailyQuestKind.CARE_LOOP -> "Finish any 2 care mini-games below (Cooling, Security, Storage, Power)"
        DailyQuestKind.COOLING -> "Tap Cooling below and finish dusting the vents"
        DailyQuestKind.SECURITY -> "Tap Security below, zap packets, and swipe to patch"
        DailyQuestKind.STORAGE -> "Tap Storage below, clear logs, and finish defrag"
        DailyQuestKind.POWER -> "Tap Power below and snap matching cables into ports"
        DailyQuestKind.RESOLVE_EVENT -> "Tap an active alert banner (or its care loop) to resolve it"
        DailyQuestKind.KEEP_HEALTHY -> "Keep $rackName healthy when checking in today"
    }

    fun displayTitle(quest: DailyQuest, rackName: String): String =
        if (quest.kind == DailyQuestKind.BOOP) "Boop $rackName ${quest.target} times" else quest.title

    private data class QuestTemplate(
        val kind: DailyQuestKind,
        val title: String,
        val target: Int,
        val rewardCredits: Int,
    )

    private val templates = listOf(
        QuestTemplate(DailyQuestKind.BOOP, "Boop Rackie 3 times", 3, 20),
        QuestTemplate(DailyQuestKind.CARE_LOOP, "Complete 2 care loops", 2, 35),
        QuestTemplate(DailyQuestKind.COOLING, "Run Cooling & Dusting", 1, 25),
        QuestTemplate(DailyQuestKind.SECURITY, "Patch & block DDoS", 1, 25),
        QuestTemplate(DailyQuestKind.STORAGE, "Clear logs & defrag", 1, 25),
        QuestTemplate(DailyQuestKind.POWER, "Check cables & power", 1, 25),
        QuestTemplate(DailyQuestKind.RESOLVE_EVENT, "Resolve a rack alert", 1, 30),
        QuestTemplate(DailyQuestKind.KEEP_HEALTHY, "Check in while healthy", 1, 20),
    )

    fun ensureForDay(save: SaveData, dayEpoch: Long): SaveData {
        if (save.dailyQuests.dayEpoch == dayEpoch && save.dailyQuests.quests.size == 3) {
            return save
        }
        val rng = Random(save.seed xor (dayEpoch * 0x517CC1B727220A95L))
        val picked = templates.shuffled(rng).take(3).mapIndexed { index, tmpl ->
            DailyQuest(
                id = "d${dayEpoch}_q$index",
                kind = tmpl.kind,
                title = if (tmpl.kind == DailyQuestKind.BOOP) "Boop ${save.rack.name} ${tmpl.target} times" else tmpl.title,
                target = tmpl.target,
                progress = if (tmpl.kind == DailyQuestKind.KEEP_HEALTHY && save.rack.status == RackStatus.HEALTHY) 1 else 0,
                rewardCredits = tmpl.rewardCredits,
                claimed = false,
            )
        }
        return save.copy(
            dailyQuests = DailyQuestState(
                dayEpoch = dayEpoch,
                quests = picked,
                bonusClaimed = false,
            ),
        )
    }

    fun recordAction(save: SaveData, kind: DailyQuestKind, dayEpoch: Long): SaveData {
        val ensured = ensureForDay(save, dayEpoch)
        val updated = ensured.dailyQuests.quests.map { q ->
            if (q.kind == kind && q.progress < q.target) {
                q.copy(progress = (q.progress + 1).coerceAtMost(q.target))
            } else {
                q
            }
        }
        return ensured.copy(dailyQuests = ensured.dailyQuests.copy(quests = updated))
    }

    fun claimQuest(save: SaveData, questId: String): SaveData {
        val quest = save.dailyQuests.quests.firstOrNull { it.id == questId } ?: return save
        if (!quest.isComplete || quest.claimed) return save
        val updatedQuests = save.dailyQuests.quests.map {
            if (it.id == questId) it.copy(claimed = true) else it
        }
        return save.copy(
            rack = save.rack.copy(credits = save.rack.credits + quest.rewardCredits),
            dailyQuests = save.dailyQuests.copy(quests = updatedQuests),
        )
    }

    fun claimBonusChest(save: SaveData): SaveData {
        if (save.dailyQuests.bonusClaimed || !save.dailyQuests.allClaimed) return save
        val rack = Progression.checkEvolution(
            save.rack.copy(
                credits = save.rack.credits + BONUS_CHEST_CREDITS,
                xp = save.rack.xp + BONUS_CHEST_XP,
            ),
        )
        return save.copy(
            rack = rack,
            dailyQuests = save.dailyQuests.copy(bonusClaimed = true),
        )
    }

    fun recordCheckIn(save: SaveData, dayEpoch: Long): SaveData {
        val last = save.lastCheckInDayEpoch
        if (last == dayEpoch) return save
        return when {
            last == null -> save.copy(dailyStreakDays = 1, lastCheckInDayEpoch = dayEpoch)
            dayEpoch == last + 1L -> save.copy(
                dailyStreakDays = save.dailyStreakDays + 1,
                lastCheckInDayEpoch = dayEpoch,
            )
            dayEpoch == last + 2L && save.streakFreezes > 0 -> save.copy(
                dailyStreakDays = save.dailyStreakDays + 1,
                streakFreezes = save.streakFreezes - 1,
                lastCheckInDayEpoch = dayEpoch,
            )
            else -> save.copy(dailyStreakDays = 1, lastCheckInDayEpoch = dayEpoch)
        }
    }
}
