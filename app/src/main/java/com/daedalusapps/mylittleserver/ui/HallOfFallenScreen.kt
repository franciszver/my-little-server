package com.daedalusapps.mylittleserver.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.daedalusapps.mylittleserver.save.RetiredRack
import com.daedalusapps.mylittleserver.sim.GameMode

@Composable
fun HallOfFallenScreen(
    brickedName: String,
    retiredRacks: List<RetiredRack>,
    onReprovision: (String, GameMode) -> Unit,
) {
    val palette = LocalRackPalette.current
    var newName by remember { mutableStateOf("") }
    var newMode by remember { mutableStateOf(GameMode.COZY) }

    Surface(modifier = Modifier.fillMaxSize(), color = palette.background) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
        ) {
            Text(
                "Hall of Fallen Hardware",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = palette.critical,
            )
            Spacer(Modifier.height(6.dp))
            Text(
                "$brickedName released the magic smoke. Provision a fresh Tier-1 rack below.",
                color = palette.textSecondary,
            )
            Spacer(Modifier.height(16.dp))

            OutlinedTextField(
                value = newName,
                onValueChange = { newName = it },
                label = { Text("New Rack Hostname") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(Modifier.height(10.dp))
            Button(
                onClick = { onReprovision(newName, newMode) },
                modifier = Modifier.fillMaxWidth().height(50.dp),
            ) {
                Text("Provision New Tier-1 (${newMode.name})", fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.height(8.dp))
            Button(
                onClick = { newMode = if (newMode == GameMode.COZY) GameMode.HARDCORE else GameMode.COZY },
                modifier = Modifier.fillMaxWidth().height(44.dp),
            ) {
                Text("Switch Mode (Current: ${newMode.name})")
            }

            if (retiredRacks.isNotEmpty()) {
                Spacer(Modifier.height(20.dp))
                Text("Retired Racks", style = MaterialTheme.typography.titleSmall, color = palette.textPrimary)
                Spacer(Modifier.height(8.dp))
                for (r in retiredRacks) {
                    Card(
                        modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                        colors = CardDefaults.cardColors(containerColor = palette.surface),
                        border = BorderStroke(1.dp, palette.border),
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(r.name, fontWeight = FontWeight.Bold, color = palette.textPrimary)
                            Text(
                                "${r.mode.name} • Stage ${r.stage} • Up ${UiStateMapper.formatUptime(r.uptimeSeconds)}",
                                fontFamily = FontFamily.Monospace,
                                style = MaterialTheme.typography.bodySmall,
                                color = palette.textSecondary,
                            )
                        }
                    }
                }
            }
        }
    }
}
