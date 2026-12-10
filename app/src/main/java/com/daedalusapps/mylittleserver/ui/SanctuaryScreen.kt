package com.daedalusapps.mylittleserver.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.daedalusapps.mylittleserver.sim.RackStatus
import com.daedalusapps.mylittleserver.sim.RetiredLegend
import kotlin.math.abs

object SanctuaryQuotes {
    fun quoteFor(legend: RetiredLegend, index: Int): String {
        val days = legend.uptimeSeconds / 86_400L
        val pool = listOf(
            "${legend.name} served ${days}d of proud uptime~",
            "Enjoying retirement on the cozy shelf ♥",
            "All packets archived. Zero stress!",
            "${legend.name} still hums softly when you visit.",
        )
        return pool[abs(index) % pool.size]
    }
}

@Composable
fun SanctuaryScreen(
    legends: List<RetiredLegend>,
    onBack: () -> Unit,
) {
    val palette = LocalRackPalette.current
    Surface(modifier = Modifier.fillMaxSize(), color = palette.background) {
        Column(modifier = Modifier.fillMaxSize()) {
            IosNavHeader(title = "Sanctuary (${legends.size})", onBack = onBack)
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                if (legends.isEmpty()) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = palette.surface),
                        border = BorderStroke(1.dp, palette.border),
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text("No Retired Legends Yet", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = palette.textPrimary)
                            Spacer(Modifier.height(6.dp))
                            Text(
                                "Max out a server to Stage 4 and retire it from your Cluster to see it live here!",
                                style = MaterialTheme.typography.bodyMedium,
                                color = palette.textSecondary,
                            )
                        }
                    }
                } else {
                    legends.forEach { legend ->
                        var quoteIdx by remember { mutableIntStateOf(0) }
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = palette.surface),
                            border = BorderStroke(1.dp, palette.border),
                        ) {
                            Column(
                                modifier = Modifier.fillMaxWidth().padding(14.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                            ) {
                                Text(
                                    "${legend.name} • Stage ${legend.stage}",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = palette.textPrimary,
                                )
                                Text(
                                    "Retired after ${legend.uptimeSeconds / 86_400L}d uptime",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = palette.textSecondary,
                                )
                                Spacer(Modifier.height(6.dp))
                                RackieHero(
                                    stage = legend.stage,
                                    mood = Mood.HAPPY,
                                    skin = legend.skin,
                                    status = RackStatus.HEALTHY,
                                    branch = legend.branch,
                                    size = 110.dp,
                                    headAccessory = legend.headAccessory,
                                    faceAccessory = legend.faceAccessory,
                                    deskAccessory = legend.deskAccessory,
                                    rackName = legend.name,
                                    onBoop = { quoteIdx++ },
                                )
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    SanctuaryQuotes.quoteFor(legend, quoteIdx),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = palette.accent,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
