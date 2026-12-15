package com.daedalusapps.mylittleserver.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.daedalusapps.mylittleserver.graphics.SpriteLookup
import com.daedalusapps.mylittleserver.save.SaveData
import com.daedalusapps.mylittleserver.save.ShopCatalog
import com.daedalusapps.mylittleserver.save.SkinCatalog

@Composable
fun ShopScreen(
    save: SaveData,
    onBuyPart: (String) -> Unit,
    onBuySkin: (String) -> Unit,
    onEquipSkin: (String) -> Unit = {},
    onBuyStreakFreeze: () -> Unit = {},
    onBuyAccessory: (String) -> Unit = {},
    onEquipAccessory: (String) -> Unit = {},
    onUnequipAccessory: (com.daedalusapps.mylittleserver.save.AccessorySlot) -> Unit = {},
    onBuyBackground: (String) -> Unit = {},
    onEquipBackground: (String) -> Unit = {},
    onPickCustomBackground: () -> Unit = {},
    onBuyConsumable: (String) -> Unit = {},
    onBuyProceduralItem: (com.daedalusapps.mylittleserver.save.ProceduralItem) -> Unit = {},
    onEquipProceduralAccent: (String) -> Unit = {},
    onDone: () -> Unit,
) {
    val palette = LocalRackPalette.current
    val mood = UiStateMapper.mood(save.rack)

    Surface(modifier = Modifier.fillMaxSize(), color = palette.background) {
        Column(modifier = Modifier.fillMaxSize()) {
            IosNavHeader(
                title = "Shop",
                onBack = onDone,
                trailing = {
                    Text("${save.rack.credits}c", fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, color = palette.accent)
                },
            )
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
            ) {

            Spacer(Modifier.height(10.dp))
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = palette.surface),
                border = BorderStroke(1.dp, palette.border),
            ) {
                Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    RackieHero(
                        stage = save.rack.stage,
                        mood = mood,
                        skin = save.equippedSkin,
                        branch = save.rack.branch,
                        size = 84.dp,
                    )
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text("Stage ${save.rack.stage}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = palette.textPrimary)
                        val branchName = save.rack.branch?.let { SpriteLookup.branchLabel(it) } ?: "Evolves at 1,200 XP"
                        Text(branchName, style = MaterialTheme.typography.bodySmall, color = palette.textSecondary)
                        Text("Parts: ${save.ownedParts.size}/${ShopCatalog.PARTS.size}", style = MaterialTheme.typography.bodySmall, fontFamily = FontFamily.Monospace, color = palette.accent)
                    }
                }
            }

            Spacer(Modifier.height(16.dp))
            Spacer(Modifier.height(12.dp))
            Text("Daily Featured Stock", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, color = palette.textPrimary)
            Spacer(Modifier.height(6.dp))
            val dayEpoch = com.daedalusapps.mylittleserver.sim.DailyQuestEngine.dayEpochFor(System.currentTimeMillis())
            val seasonTag = com.daedalusapps.mylittleserver.sim.SeasonEngine.currentEvent().season.name
            val featured = remember(save.seed, dayEpoch, seasonTag) {
                com.daedalusapps.mylittleserver.save.ProceduralShopEngine.dailyFeatured(save.seed, dayEpoch, seasonTag)
            }
            featured.forEach { item ->
                val owned = save.ownedProceduralItems.any { it.id == item.id }
                val equipped = save.equippedProceduralAccentHex == item.accentHex
                Card(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp),
                    colors = CardDefaults.cardColors(containerColor = palette.surface),
                    border = BorderStroke(1.dp, palette.border),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(item.name, fontWeight = FontWeight.SemiBold, color = palette.textPrimary)
                            Text("${item.rarity.name} • ${item.costCredits}c", style = MaterialTheme.typography.labelSmall, color = palette.textSecondary)
                        }
                        when {
                            equipped -> OutlinedButton(onClick = {}, enabled = false) { Text("Active") }
                            owned -> Button(onClick = { onEquipProceduralAccent(item.id) }) { Text("Equip") }
                            else -> Button(
                                onClick = { onBuyProceduralItem(item) },
                                enabled = save.rack.credits >= item.costCredits,
                            ) { Text("Buy") }
                        }
                    }
                }
            }

            Spacer(Modifier.height(12.dp))
            Text("Hardware Upgrades (Passive + Instant Boost)", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, color = palette.textPrimary)
            Spacer(Modifier.height(8.dp))

            for (part in ShopCatalog.PARTS) {
                val owned = part.id in save.ownedParts
                Card(
                    modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                    colors = CardDefaults.cardColors(containerColor = palette.surface),
                    border = BorderStroke(1.dp, palette.border),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("${part.name} (${part.costCredits}c)", fontWeight = FontWeight.SemiBold, color = palette.textPrimary)
                            if (part.description.isNotBlank()) {
                                Text(part.description, style = MaterialTheme.typography.bodySmall, color = palette.textSecondary)
                            }
                        }
                        Spacer(Modifier.width(8.dp))
                        Button(onClick = { onBuyPart(part.id) }, enabled = !owned && save.rack.credits >= part.costCredits) {
                            Text(if (owned) "Owned" else "Buy")
                        }
                    }
                }
            }

            Spacer(Modifier.height(12.dp))
            Text("Chassis Skins", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, color = palette.textPrimary)
            Spacer(Modifier.height(8.dp))

            for (skin in SkinCatalog.BASE) {
                val owned = skin.id in save.ownedSkins
                val equipped = save.equippedSkin == skin.id
                Card(
                    modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                    colors = CardDefaults.cardColors(containerColor = palette.surface),
                    border = BorderStroke(1.dp, if (equipped) palette.accent else palette.border),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        RackieHero(stage = save.rack.stage, mood = Mood.CHILL, skin = skin.id, size = 48.dp)
                        Spacer(Modifier.width(10.dp))
                        Text("${skin.name} (${skin.costCredits}c)", modifier = Modifier.weight(1f), color = palette.textPrimary)
                        if (owned) {
                            Button(onClick = { onEquipSkin(skin.id) }, enabled = !equipped) {
                                Text(if (equipped) "Equipped" else "Equip")
                            }
                        } else {
                            Button(onClick = { onBuySkin(skin.id) }, enabled = save.rack.credits >= skin.costCredits) {
                                Text("Buy")
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(12.dp))
            Text("Streak Insurance", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, color = palette.textPrimary)
            Spacer(Modifier.height(6.dp))
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = palette.surface),
                border = BorderStroke(1.dp, palette.border),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Streak Freeze (${save.streakFreezes}/${com.daedalusapps.mylittleserver.save.Shop.MAX_STREAK_FREEZES})", fontWeight = FontWeight.SemiBold, color = palette.textPrimary)
                        Text("Protects your daily streak if you miss 1 day", style = MaterialTheme.typography.bodySmall, color = palette.textSecondary)
                    }
                    val canBuyFreeze = save.streakFreezes < com.daedalusapps.mylittleserver.save.Shop.MAX_STREAK_FREEZES &&
                        save.rack.credits >= com.daedalusapps.mylittleserver.save.Shop.STREAK_FREEZE_COST
                    Button(onClick = onBuyStreakFreeze, enabled = canBuyFreeze) {
                        Text("${com.daedalusapps.mylittleserver.save.Shop.STREAK_FREEZE_COST}c")
                    }
                }
            }

            Spacer(Modifier.height(12.dp))
            Text("Accessories", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, color = palette.textPrimary)
            Spacer(Modifier.height(6.dp))
            com.daedalusapps.mylittleserver.save.AccessoryCatalog.ITEMS.forEach { acc ->
                val owned = acc.id in save.ownedAccessories
                val equipped = when (acc.slot) {
                    com.daedalusapps.mylittleserver.save.AccessorySlot.HEAD -> save.equippedHeadAccessory == acc.id
                    com.daedalusapps.mylittleserver.save.AccessorySlot.FACE -> save.equippedFaceAccessory == acc.id
                    com.daedalusapps.mylittleserver.save.AccessorySlot.DESK -> save.equippedDeskAccessory == acc.id
                }
                Card(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp),
                    colors = CardDefaults.cardColors(containerColor = palette.surface),
                    border = BorderStroke(1.dp, palette.border),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("${acc.name} (${acc.slot.name.lowercase()})", fontWeight = FontWeight.SemiBold, color = palette.textPrimary)
                            Text("${acc.costCredits}c", style = MaterialTheme.typography.labelSmall, color = palette.textSecondary)
                        }
                        when {
                            equipped -> OutlinedButton(onClick = { onUnequipAccessory(acc.slot) }) { Text("Unequip") }
                            owned -> Button(onClick = { onEquipAccessory(acc.id) }) { Text("Equip") }
                            else -> Button(
                                onClick = { onBuyAccessory(acc.id) },
                                enabled = save.rack.credits >= acc.costCredits,
                            ) { Text("Buy") }
                        }
                    }
                }
            }

            Spacer(Modifier.height(12.dp))
            Text("Backgrounds", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, color = palette.textPrimary)
            Spacer(Modifier.height(6.dp))
            com.daedalusapps.mylittleserver.save.BackgroundCatalog.ITEMS.forEach { bg ->
                val owned = bg.id in save.ownedBackgrounds
                val equipped = save.equippedBackground == bg.id
                Card(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp),
                    colors = CardDefaults.cardColors(containerColor = palette.surface),
                    border = BorderStroke(1.dp, palette.border),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(bg.name, fontWeight = FontWeight.SemiBold, color = palette.textPrimary)
                            Text("${bg.costCredits}c", style = MaterialTheme.typography.labelSmall, color = palette.textSecondary)
                        }
                        when {
                            equipped -> OutlinedButton(onClick = {}, enabled = false) { Text("Equipped") }
                            owned -> Button(onClick = { onEquipBackground(bg.id) }) { Text("Equip") }
                            else -> Button(
                                onClick = { onBuyBackground(bg.id) },
                                enabled = save.rack.credits >= bg.costCredits,
                            ) { Text("Buy") }
                        }
                    }
                }
            }

            val customReady = !save.customBackgroundPath.isNullOrBlank()
            val customEquipped = save.equippedBackground == com.daedalusapps.mylittleserver.save.BackgroundCatalog.CUSTOM_BACKGROUND
            Card(
                modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp),
                colors = CardDefaults.cardColors(containerColor = palette.surface),
                border = BorderStroke(1.dp, palette.border),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(10.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Custom Photo", fontWeight = FontWeight.SemiBold, color = palette.textPrimary)
                        Text(
                            if (customReady) "Device image ready" else "Pick an image from your device",
                            style = MaterialTheme.typography.labelSmall,
                            color = palette.textSecondary,
                        )
                    }
                    OutlinedButton(onClick = onPickCustomBackground) {
                        Text(if (customReady) "Change" else "Upload")
                    }
                    if (customReady) {
                        if (customEquipped) {
                            OutlinedButton(onClick = {}, enabled = false) { Text("Equipped") }
                        } else {
                            Button(onClick = {
                                onEquipBackground(com.daedalusapps.mylittleserver.save.BackgroundCatalog.CUSTOM_BACKGROUND)
                            }) { Text("Equip") }
                        }
                    }
                }
            }

            Spacer(Modifier.height(12.dp))
            Text("Server Consumables", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, color = palette.textPrimary)
            Spacer(Modifier.height(6.dp))
            com.daedalusapps.mylittleserver.save.ConsumableCatalog.ITEMS.forEach { item ->
                val ownedCount = save.consumableInventory[item.id] ?: 0
                Card(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp),
                    colors = CardDefaults.cardColors(containerColor = palette.surface),
                    border = BorderStroke(1.dp, palette.border),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("${item.name} (Owned: $ownedCount)", fontWeight = FontWeight.SemiBold, color = palette.textPrimary)
                            Text("+${item.boost.toInt()} ${item.meter.name.lowercase()} & +${item.xpBonus} XP • ${item.costCredits}c", style = MaterialTheme.typography.labelSmall, color = palette.textSecondary)
                        }
                        Button(
                            onClick = { onBuyConsumable(item.id) },
                            enabled = save.rack.credits >= item.costCredits,
                        ) { Text("Buy") }
                    }
                }
            }

            Spacer(Modifier.height(8.dp))
            OutlinedButton(onClick = onDone, modifier = Modifier.fillMaxWidth().height(48.dp)) {
                Text("Back to Dashboard")
            }
            Spacer(Modifier.height(24.dp))
            }
        }
    }
}
