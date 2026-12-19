package com.misterdownloadmanager.android.m3e.ui

import androidx.annotation.DrawableRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedListItem
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.toggleableState
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.unit.dp
import com.misterdownloadmanager.android.m3e.R

enum class MdmSettingsSection(val title: String, @DrawableRes val icon: Int) {
    Downloads("Downloads", R.drawable.glyph_download),
    Connection("Connection", R.drawable.glyph_wifi),
    Appearance("Appearance", R.drawable.glyph_sun),
    Browser("Browser", R.drawable.glyph_globe),
    About("About", R.drawable.glyph_info),
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun MdmSettingsScreen(
    onTab: (MdmTab) -> Unit = {},
    startSection: MdmSettingsSection? = null,
) {
    var askWhereToSave by rememberSaveable { mutableStateOf(false) }
    var wifiOnly by rememberSaveable { mutableStateOf(false) }
    var blockAds by rememberSaveable { mutableStateOf(true) }
    var sectionName by rememberSaveable { mutableStateOf(startSection?.name) }
    val section = sectionName?.let { name -> MdmSettingsSection.entries.firstOrNull { it.name == name } }
    val colors = MaterialTheme.colorScheme
    val rowColors =
        ListItemDefaults.segmentedColors(containerColor = colors.surfaceContainerHigh)

    if (section == null) {
        MdmShell(tab = MdmTab.Settings, onTab = onTab) { inner ->
            Column(
                modifier =
                    Modifier.fillMaxSize()
                        .padding(inner)
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp)
            ) {
                Column(
                    modifier =
                        Modifier.fillMaxWidth()
                            .widthIn(max = 560.dp)
                            .align(Alignment.CenterHorizontally),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    Spacer(Modifier.height(4.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(ListItemDefaults.SegmentedGap)) {
                        MdmSettingsSection.entries.forEachIndexed { index, item ->
                            SegmentedListItem(
                                onClick = { sectionName = item.name },
                                shapes =
                                    ListItemDefaults.segmentedShapes(
                                        index,
                                        MdmSettingsSection.entries.size,
                                    ),
                                colors = rowColors,
                                leadingContent = {
                                    Surface(
                                        modifier = Modifier.size(36.dp),
                                        shape = MaterialTheme.shapes.medium,
                                        color = colors.secondaryContainer,
                                        contentColor = colors.onSecondaryContainer,
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                painterResource(item.icon),
                                                contentDescription = null,
                                                modifier = Modifier.size(20.dp),
                                            )
                                        }
                                    }
                                },
                                trailingContent = {
                                    Icon(
                                        painterResource(R.drawable.glyph_chevron),
                                        contentDescription = null,
                                        tint = colors.onSurfaceVariant,
                                        modifier = Modifier.size(20.dp),
                                    )
                                },
                            ) {
                                Text(item.title, style = MaterialTheme.typography.titleMedium)
                            }
                        }
                    }
                    Spacer(Modifier.height(96.dp))
                }
            }
        }
        return
    }

    MdmShell(
        tab = MdmTab.Settings,
        onTab = onTab,
        back = { sectionName = null },
        screenTitle = section.title,
    ) { inner ->
        Column(
            modifier =
                Modifier.fillMaxSize()
                    .padding(inner)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp)
        ) {
            Column(
                modifier =
                    Modifier.fillMaxWidth()
                        .widthIn(max = 560.dp)
                        .align(Alignment.CenterHorizontally),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Spacer(Modifier.height(4.dp))
                Column(verticalArrangement = Arrangement.spacedBy(ListItemDefaults.SegmentedGap)) {
                    when (section) {
                        MdmSettingsSection.Downloads -> {
                            InfoRow(
                                label = "Save to",
                                supporting = "Download/MisterDownloadManager",
                                shapes = ListItemDefaults.segmentedShapes(0, 3),
                                colors = rowColors,
                            )
                            SwitchRow(
                                label = "Ask where to save",
                                checked = askWhereToSave,
                                onCheckedChange = { askWhereToSave = it },
                                shapes = ListItemDefaults.segmentedShapes(1, 3),
                                colors = rowColors,
                            )
                            SwitchRow(
                                label = "Download only on Wi-Fi",
                                checked = wifiOnly,
                                onCheckedChange = { wifiOnly = it },
                                shapes = ListItemDefaults.segmentedShapes(2, 3),
                                colors = rowColors,
                            )
                        }
                        MdmSettingsSection.Connection -> {
                            InfoRow(
                                label = "Speed limit",
                                value = "Unlimited",
                                shapes = ListItemDefaults.segmentedShapes(0, 2),
                                colors = rowColors,
                            )
                            InfoRow(
                                label = "Connections per file",
                                value = "8",
                                shapes = ListItemDefaults.segmentedShapes(1, 2),
                                colors = rowColors,
                            )
                        }
                        MdmSettingsSection.Appearance -> {
                            InfoRow(
                                label = "Theme",
                                value = "System",
                                shapes = ListItemDefaults.segmentedShapes(0, 1),
                                colors = rowColors,
                            )
                        }
                        MdmSettingsSection.Browser -> {
                            SwitchRow(
                                label = "Block ads and trackers",
                                checked = blockAds,
                                onCheckedChange = { blockAds = it },
                                shapes = ListItemDefaults.segmentedShapes(0, 2),
                                colors = rowColors,
                            )
                            InfoRow(
                                label = "Search engine",
                                value = "Google",
                                shapes = ListItemDefaults.segmentedShapes(1, 2),
                                colors = rowColors,
                            )
                        }
                        MdmSettingsSection.About -> {
                            InfoRow(
                                label = "Version",
                                value = "0.6.0",
                                shapes = ListItemDefaults.segmentedShapes(0, 2),
                                colors = rowColors,
                            )
                            InfoRow(
                                label = "Licence",
                                value = "GPL-3.0",
                                shapes = ListItemDefaults.segmentedShapes(1, 2),
                                colors = rowColors,
                            )
                        }
                    }
                }
                Spacer(Modifier.height(96.dp))
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun InfoRow(
    label: String,
    value: String? = null,
    supporting: String? = null,
    shapes: androidx.compose.material3.ListItemShapes,
    colors: androidx.compose.material3.ListItemColors,
) {
    SegmentedListItem(
        shapes = shapes,
        colors = colors,
        supportingContent =
            if (supporting != null) {
                {
                    Text(
                        supporting,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            } else {
                null
            },
        trailingContent =
            if (value != null) {
                {
                    Text(
                        value,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                    )
                }
            } else {
                null
            },
    ) {
        Text(label, style = MaterialTheme.typography.bodyLarge)
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun SwitchRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    shapes: androidx.compose.material3.ListItemShapes,
    colors: androidx.compose.material3.ListItemColors,
) {
    SegmentedListItem(
        onClick = { onCheckedChange(!checked) },
        modifier =
            Modifier.semantics {
                role = Role.Switch
                toggleableState = ToggleableState(checked)
            },
        shapes = shapes,
        colors = colors,
        trailingContent = {
            Switch(
                checked = checked,
                onCheckedChange = null,
                thumbContent =
                    if (checked) {
                        {
                            Icon(
                                painterResource(R.drawable.glyph_check),
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                            )
                        }
                    } else {
                        null
                    },
            )
        },
    ) {
        Text(label, style = MaterialTheme.typography.bodyLarge)
    }
}
