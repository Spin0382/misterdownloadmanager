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
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.graphics.Shape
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
    amoled: Boolean = false,
    onAmoledChange: (Boolean) -> Unit = {},
) {
    var askWhereToSave by rememberSaveable { mutableStateOf(false) }
    var wifiOnly by rememberSaveable { mutableStateOf(false) }
    var blockAds by rememberSaveable { mutableStateOf(true) }
    var sectionName by rememberSaveable { mutableStateOf(startSection?.name) }
    val section = sectionName?.let { name -> MdmSettingsSection.entries.firstOrNull { it.name == name } }
    val colors = MaterialTheme.colorScheme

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
                    MdmGroupedColumn(count = MdmSettingsSection.entries.size) { index, shape ->
                        val item = MdmSettingsSection.entries[index]
                        MdmCompactCard(onClick = { sectionName = item.name }, shape = shape) {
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
                            Text(
                                item.title,
                                style = MaterialTheme.typography.titleMediumEmphasized,
                                color = colors.primary,
                                modifier = Modifier.weight(1f),
                            )
                            Icon(
                                painterResource(R.drawable.glyph_chevron),
                                contentDescription = null,
                                tint = colors.onSurfaceVariant,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    }
                    Spacer(Modifier.height(MdmFabClearance))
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
                when (section) {
                    MdmSettingsSection.Downloads ->
                        MdmGroupedColumn(count = 3) { index, shape ->
                            when (index) {
                                0 ->
                                    InfoRow(
                                        label = "Save to",
                                        supporting = "Download/MisterDownloadManager",
                                        shape = shape,
                                    )
                                1 ->
                                    SwitchRow(
                                        label = "Ask where to save",
                                        checked = askWhereToSave,
                                        onCheckedChange = { askWhereToSave = it },
                                        shape = shape,
                                    )
                                else ->
                                    SwitchRow(
                                        label = "Download only on Wi-Fi",
                                        checked = wifiOnly,
                                        onCheckedChange = { wifiOnly = it },
                                        shape = shape,
                                    )
                            }
                        }
                    MdmSettingsSection.Connection ->
                        MdmGroupedColumn(count = 2) { index, shape ->
                            when (index) {
                                0 ->
                                    InfoRow(
                                        label = "Speed limit",
                                        value = "Unlimited",
                                        shape = shape,
                                    )
                                else ->
                                    InfoRow(
                                        label = "Connections per file",
                                        value = "8",
                                        shape = shape,
                                    )
                            }
                        }
                    MdmSettingsSection.Appearance ->
                        MdmGroupedColumn(count = 2) { index, shape ->
                            when (index) {
                                0 -> InfoRow(label = "Theme", value = "System", shape = shape)
                                else ->
                                    SwitchRow(
                                        label = "Pure black (AMOLED)",
                                        checked = amoled,
                                        onCheckedChange = onAmoledChange,
                                        shape = shape,
                                    )
                            }
                        }
                    MdmSettingsSection.Browser ->
                        MdmGroupedColumn(count = 2) { index, shape ->
                            when (index) {
                                0 ->
                                    SwitchRow(
                                        label = "Block ads and trackers",
                                        checked = blockAds,
                                        onCheckedChange = { blockAds = it },
                                        shape = shape,
                                    )
                                else ->
                                    InfoRow(
                                        label = "Search engine",
                                        value = "Google",
                                        shape = shape,
                                    )
                            }
                        }
                    MdmSettingsSection.About ->
                        MdmGroupedColumn(count = 2) { index, shape ->
                            when (index) {
                                0 -> InfoRow(label = "Version", value = "0.6.0", shape = shape)
                                else -> InfoRow(label = "Licence", value = "GPL-3.0", shape = shape)
                            }
                        }
                }
                Spacer(Modifier.height(MdmFabClearance))
            }
        }
    }
}

@Composable
private fun InfoRow(
    label: String,
    value: String? = null,
    supporting: String? = null,
    shape: Shape,
) {
    val colors = MaterialTheme.colorScheme
    MdmCompactCard(shape = shape) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(label, style = MaterialTheme.typography.bodyLarge)
            if (supporting != null) {
                Text(
                    supporting,
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant,
                )
            }
        }
        if (value != null) {
            Text(
                value,
                style = MaterialTheme.typography.bodyMedium,
                color = colors.onSurfaceVariant,
                maxLines = 2,
            )
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun SwitchRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    shape: Shape,
) {
    MdmCompactCard(
        onClick = { onCheckedChange(!checked) },
        modifier =
            Modifier.semantics {
                role = Role.Switch
                toggleableState = ToggleableState(checked)
            },
        shape = shape,
    ) {
        Text(
            label,
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.weight(1f),
        )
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
    }
}
