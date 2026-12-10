package com.daedalusapps.mylittleserver.save

import com.daedalusapps.mylittleserver.sim.Progression
import kotlin.random.Random
import kotlinx.serialization.Serializable

@Serializable
enum class ProceduralRarity(val costCredits: Int) {
    COMMON(25),
    UNCOMMON(45),
    RARE(75),
    LEGENDARY(120),
}

@Serializable
enum class ProceduralKind {
    CHASSIS_TRIM,
    DESK_CHARM,
    LED_ACCENT,
}

@Serializable
data class ProceduralItem(
    val id: String,
    val name: String,
    val kind: ProceduralKind,
    val rarity: ProceduralRarity,
    val accentHex: Long,
    val costCredits: Int,
    val seasonTag: String? = null,
)

object ProceduralShopEngine {

    val MATERIALS = listOf("Brushed", "Anodized", "Frosted", "Carbon", "Retro", "Matte", "Chrome", "Pastel")
    val COLORWAYS = listOf(
        "Mint" to 0xFF4CAF82L,
        "Cobalt" to 0xFF38BDF8L,
        "Amber" to 0xFFF59E0BL,
        "Rose" to 0xFFF472B6L,
        "Violet" to 0xFFA78BFAL,
        "Coral" to 0xFFFB7185L,
        "Emerald" to 0xFF10B981L,
        "Ivory" to 0xFFF5EFE6L,
    )
    val PATTERNS = listOf("Grid", "Wave", "Hex", "Circuit", "Pixel", "Stripe")
    val TRIMS = listOf("Bezel", "Trim", "Badge", "Fin", "Glow", "Plate")

    fun totalCombinations(): Int = MATERIALS.size * COLORWAYS.size * PATTERNS.size * TRIMS.size

    fun dailyFeatured(seed: Long, dayEpoch: Long, seasonTag: String? = null): List<ProceduralItem> {
        val rng = Random(seed xor (dayEpoch * 0x517CC1B727220A95L))
        val items = mutableListOf<ProceduralItem>()
        val usedIds = mutableSetOf<String>()
        var attempt = 0
        while (items.size < 6 && attempt < 64) {
            attempt++
            val mat = MATERIALS[rng.nextInt(MATERIALS.size)]
            val (colorName, hex) = COLORWAYS[rng.nextInt(COLORWAYS.size)]
            val pat = PATTERNS[rng.nextInt(PATTERNS.size)]
            val trim = TRIMS[rng.nextInt(TRIMS.size)]
            val id = "proc_${mat}_${colorName}_${pat}_$trim".lowercase()
            if (!usedIds.add(id)) continue
            val rarity = when (rng.nextInt(10)) {
                0 -> ProceduralRarity.LEGENDARY
                in 1..2 -> ProceduralRarity.RARE
                in 3..5 -> ProceduralRarity.UNCOMMON
                else -> ProceduralRarity.COMMON
            }
            val kind = ProceduralKind.entries[rng.nextInt(ProceduralKind.entries.size)]
            val tag = if (seasonTag != null && items.isEmpty()) seasonTag else null
            val prefix = if (tag != null) "${tag.lowercase().replaceFirstChar { it.uppercase() }} " else ""
            items += ProceduralItem(
                id = id,
                name = "$prefix$mat $colorName $pat $trim",
                kind = kind,
                rarity = rarity,
                accentHex = hex,
                costCredits = rarity.costCredits,
                seasonTag = tag,
            )
        }
        return items
    }

    fun purchase(save: SaveData, item: ProceduralItem): SaveData? {
        if (save.ownedProceduralItems.any { it.id == item.id }) return null
        val rack = Progression.spendCredits(save.rack, item.costCredits) ?: return null
        return save.copy(
            rack = rack,
            ownedProceduralItems = save.ownedProceduralItems + item,
        )
    }

    fun equipAccent(save: SaveData, itemId: String): SaveData? {
        val item = save.ownedProceduralItems.firstOrNull { it.id == itemId } ?: return null
        return save.copy(equippedProceduralAccentHex = item.accentHex)
    }
}
