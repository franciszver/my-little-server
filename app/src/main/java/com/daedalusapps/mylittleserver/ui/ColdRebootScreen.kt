package com.daedalusapps.mylittleserver.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@Composable
fun ColdRebootScreen(
    rackName: String,
    onCompleteReboot: () -> Unit,
) {
    val haptics = LocalHapticFeedback.current
    var step by remember { mutableIntStateOf(0) }
    val labels = listOf(
        "1/3: Cut PSU Main Breaker",
        "2/3: Hold BIOS CMOS Reset",
        "3/3: Trigger POST & Boot Kernel",
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0A246A))
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
    ) {
        Text(
            "KERNEL PANIC — $rackName",
            fontFamily = FontFamily.Monospace,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = Color.White,
        )
        Spacer(Modifier.height(12.dp))
        Text(
            "A critical meter dropped below threshold in Hardcore Mode. Complete emergency Cold Reboot within 24h or hardware will brick permanently.",
            fontFamily = FontFamily.Monospace,
            color = Color(0xFFDBEAFE),
        )
        Spacer(Modifier.height(24.dp))
        Button(
            onClick = {
                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                if (step < 2) {
                    step++
                } else {
                    onCompleteReboot()
                }
            },
            colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = Color(0xFF0A246A)),
            modifier = Modifier.fillMaxWidth().height(54.dp),
        ) {
            Text(labels[step], fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
        }
    }
}
