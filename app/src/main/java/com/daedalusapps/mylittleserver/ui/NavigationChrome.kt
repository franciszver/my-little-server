package com.daedalusapps.mylittleserver.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBackIos
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.ShoppingCart
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

enum class AppTab(val label: String) {
    DASHBOARD("Dashboard"),
    SHOP("Shop"),
    RACK_CARD("Rack Card"),
}

private fun AppTab.icon(): ImageVector = when (this) {
    AppTab.DASHBOARD -> Icons.Rounded.Home
    AppTab.SHOP -> Icons.Rounded.ShoppingCart
    AppTab.RACK_CARD -> Icons.Rounded.Badge
}

@Composable
fun IosNavHeader(
    title: String,
    backLabel: String = "Dashboard",
    onBack: () -> Unit,
    trailing: @Composable () -> Unit = {},
) {
    val palette = LocalRackPalette.current
    Surface(color = palette.surface, tonalElevation = 1.dp) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                modifier = Modifier
                    .clickable(onClick = onBack)
                    .padding(vertical = 4.dp, horizontal = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBackIos,
                    contentDescription = "Back to $backLabel",
                    tint = palette.accent,
                )
                Text(
                    backLabel,
                    color = palette.accent,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                )
            }
            Text(
                title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = palette.textPrimary,
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                trailing()
                Spacer(Modifier.width(4.dp))
            }
        }
    }
}

@Composable
fun IosBottomTabBar(
    activeTab: AppTab,
    onSelectTab: (AppTab) -> Unit,
) {
    val palette = LocalRackPalette.current
    NavigationBar(containerColor = palette.surface) {
        AppTab.entries.forEach { tab ->
            NavigationBarItem(
                selected = tab == activeTab,
                onClick = { onSelectTab(tab) },
                icon = { Icon(tab.icon(), contentDescription = tab.label) },
                label = { Text(tab.label) },
            )
        }
    }
}

@Composable
fun IosTopTabBar(
    activeTab: AppTab,
    onSelectTab: (AppTab) -> Unit,
) {
    val palette = LocalRackPalette.current
    Surface(color = palette.surface, tonalElevation = 2.dp) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            AppTab.entries.forEach { tab ->
                val selected = tab == activeTab
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .clickable { onSelectTab(tab) },
                    shape = androidx.compose.foundation.shape.RoundedCornerShape(14.dp),
                    color = if (selected) palette.accent.copy(alpha = 0.16f) else palette.surfaceElevated,
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = tab.icon(),
                            contentDescription = tab.label,
                            tint = if (selected) palette.accent else palette.textSecondary,
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            tab.label,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            color = if (selected) palette.accent else palette.textSecondary,
                        )
                    }
                }
            }
        }
    }
}
