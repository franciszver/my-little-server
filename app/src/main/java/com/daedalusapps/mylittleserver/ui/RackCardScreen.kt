package com.daedalusapps.mylittleserver.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.unit.dp
import com.daedalusapps.mylittleserver.save.SaveData
import com.daedalusapps.mylittleserver.social.RackCard
import com.daedalusapps.mylittleserver.social.RackCardCodec
import com.daedalusapps.mylittleserver.social.RackCardFactory
import com.daedalusapps.mylittleserver.social.QrRenderer

@Composable
fun RackCardScreen(
    save: SaveData,
    onCoopBoost: (String, String) -> Unit = { _, _ -> },
    onDone: () -> Unit,
) {
    var note by remember { mutableStateOf("") }
    var pastedCode by remember { mutableStateOf("") }
    val myCode = RackCardCodec.encode(RackCardFactory.fromSave(save, note.ifEmpty { null }))
    val visited: RackCard? = pastedCode.takeIf { it.isNotBlank() }?.let(RackCardCodec::decode)

    Column(modifier = Modifier.fillMaxSize()) {
        IosNavHeader(title = "Rack Card", onBack = onDone)
        Column(modifier = Modifier.weight(1f).padding(16.dp).verticalScroll(rememberScrollState())) {
        Text("My Rack Card", style = MaterialTheme.typography.headlineSmall)
        OutlinedTextField(
            value = note,
            onValueChange = { if (it.length <= RackCardCodec.NOTE_MAX_CHARS) note = it },
            label = { Text("Sticky note (${RackCardCodec.NOTE_MAX_CHARS} chars max)") },
            modifier = Modifier.fillMaxWidth(),
        )
        if (myCode != null) {
            QrImage(text = myCode)
            Text(myCode, style = MaterialTheme.typography.bodySmall)
        }

        Text("Visit a card", style = MaterialTheme.typography.headlineSmall, modifier = Modifier.padding(top = 24.dp))
        OutlinedTextField(
            value = pastedCode,
            onValueChange = { pastedCode = it },
            label = { Text("Paste rack card code") },
            modifier = Modifier.fillMaxWidth(),
        )
        if (pastedCode.isNotBlank() && visited == null) {
            Text("Invalid or tampered card.", color = MaterialTheme.colorScheme.error)
        }
        if (visited != null) {
            Text("${visited.name} — stage ${visited.stage}, ${visited.mood}, ${visited.streakDays}d streak")
            if (visited.note != null) Text("Note: ${visited.note}")
            val replyCode = RackCardCodec.encode(RackCardFactory.pingReply(visited))
            if (replyCode != null) {
                Text("Send this Ping reply back to your friend:")
                QrImage(text = replyCode)
                Text(replyCode, style = MaterialTheme.typography.bodySmall)
            }
        }

        Button(onClick = onDone, modifier = Modifier.fillMaxWidth().height(48.dp).padding(top = 12.dp)) {
            Text("Back")
        }
        }
    }
}

@Composable
private fun QrImage(text: String) {
    val bitmap = remember(text) { QrRenderer.render(text) }
    if (bitmap != null) {
        Image(
            bitmap = bitmap.asImageBitmap(),
            contentDescription = "Rack card QR code",
            modifier = Modifier.fillMaxWidth().height(240.dp),
        )
    }
}
