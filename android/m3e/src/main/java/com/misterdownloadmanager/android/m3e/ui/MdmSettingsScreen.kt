package com.misterdownloadmanager.android.m3e.ui

import androidx.activity.compose.BackHandler
import androidx.annotation.DrawableRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.toggleableState
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.misterdownloadmanager.android.m3e.R
import com.misterdownloadmanager.android.m3e.theme.MdmThemeMode
import com.misterdownloadmanager.android.m3e.theme.mdmTnum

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
    themeMode: MdmThemeMode = MdmThemeMode.System,
    onThemeModeChange: (MdmThemeMode) -> Unit = {},
) {
    var askWhereToSave by rememberSaveable { mutableStateOf(false) }
    var wifiOnly by rememberSaveable { mutableStateOf(false) }
    var blockAds by rememberSaveable { mutableStateOf(true) }
    var query by rememberSaveable { mutableStateOf("") }
    var sectionName by rememberSaveable { mutableStateOf(startSection?.name) }
    val section = sectionName?.let { name -> MdmSettingsSection.entries.firstOrNull { it.name == name } }
    val colors = MaterialTheme.colorScheme
    BackHandler(enabled = section != null) { sectionName = null }
    BackHandler(enabled = section == null && query.isNotEmpty()) { query = "" }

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
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Spacer(Modifier.height(4.dp))
                    Text(
                        stringResource(R.string.nav_settings),
                        style = MaterialTheme.typography.labelLargeEmphasized,
                        color = colors.primary,
                        modifier = Modifier.padding(horizontal = 4.dp),
                    )
                    TextField(
                        value = query,
                        onValueChange = { query = it },
                        placeholder = { Text("Buscar ajustes") },
                        leadingIcon = {
                            Icon(
                                painterResource(R.drawable.glyph_search),
                                contentDescription = null,
                            )
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        colors =
                            TextFieldDefaults.colors(
                                focusedContainerColor = colors.surfaceContainerHigh,
                                unfocusedContainerColor = colors.surfaceContainerHigh,
                                disabledContainerColor = colors.surfaceContainerHigh,
                                focusedIndicatorColor = Color.Transparent,
                                unfocusedIndicatorColor = Color.Transparent,
                                disabledIndicatorColor = Color.Transparent,
                                cursorColor = colors.primary,
                                focusedTextColor = colors.onSurface,
                                unfocusedTextColor = colors.onSurface,
                                focusedPlaceholderColor = colors.onSurfaceVariant,
                                unfocusedPlaceholderColor = colors.onSurfaceVariant,
                                focusedLeadingIconColor = colors.onSurfaceVariant,
                                unfocusedLeadingIconColor = colors.onSurfaceVariant,
                            ),
                        modifier = Modifier.fillMaxWidth(),
                    )
                    val visibleSections =
                        MdmSettingsSection.entries.filter {
                            query.isBlank() || it.title.contains(query.trim(), ignoreCase = true)
                        }
                    if (visibleSections.isEmpty()) {
                        Text(
                            "No settings found",
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 4.dp, vertical = 12.dp),
                        )
                    }
                    MdmGroupedColumn(count = visibleSections.size) { index, shape ->
                        val item = visibleSections[index]
                        MdmCompactCard(onClick = { sectionName = item.name }, shape = shape) {
                            Surface(
                                modifier = Modifier.size(36.dp),
                                shape = MaterialShapes.Cookie12Sided.toShape(),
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
                                color = colors.onSurface,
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
                verticalArrangement = Arrangement.spacedBy(12.dp),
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
                                0 ->
                                    ThemeSelectorRow(
                                        mode = themeMode,
                                        onModeChange = onThemeModeChange,
                                        shape = shape,
                                    )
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
                                else -> InfoRow(label = "License", value = "GPL-3.0", shape = shape)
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
                    supporting.ltrIsolated(),
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant,
                )
            }
        }
        if (value != null) {
            Text(
                value.ltrIsolated(),
                style = MaterialTheme.typography.bodyMedium.mdmTnum(),
                color = colors.onSurfaceVariant,
                maxLines = 2,
            )
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun ThemeSelectorRow(
    mode: MdmThemeMode,
    onModeChange: (MdmThemeMode) -> Unit,
    shape: Shape,
) {
    val colors = MaterialTheme.colorScheme
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = shape,
        color = colors.surfaceContainer,
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text("Theme", style = MaterialTheme.typography.bodyLarge)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                MdmThemeMode.entries.forEach { option ->
                    val selected = option == mode
                    val label =
                        stringResource(
                            when (option) {
                                MdmThemeMode.System -> R.string.theme_system
                                MdmThemeMode.Light -> R.string.theme_light
                                MdmThemeMode.Dark -> R.string.theme_dark
                            }
                        )
                    Surface(
                        onClick = { onModeChange(option) },
                        modifier = Modifier.weight(1f),
                        shape =
                            if (selected) CircleShape
                            else RoundedCornerShape(14.dp),
                        color =
                            if (selected) colors.secondaryContainer
                            else colors.surfaceContainerHigh,
                        contentColor =
                            if (selected) colors.primary else colors.onSurfaceVariant,
                    ) {
                        Text(
                            label,
                            style = MaterialTheme.typography.labelLargeEmphasized,
                            textAlign = TextAlign.Center,
                            maxLines = 1,
                            softWrap = false,
                            modifier = Modifier.padding(horizontal = 4.dp, vertical = 10.dp),
                        )
                    }
                }
            }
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
    val colors = MaterialTheme.colorScheme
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
            colors =
                SwitchDefaults.colors(
                    checkedThumbColor = colors.onPrimary,
                    checkedTrackColor = colors.primary,
                    checkedBorderColor = colors.primary,
                    checkedIconColor = colors.primary,
                    uncheckedThumbColor = colors.outline,
                    uncheckedTrackColor = colors.surfaceContainerHighest,
                    uncheckedBorderColor = colors.outline,
                    uncheckedIconColor = colors.onSurfaceVariant,
                ),
            thumbContent =
                if (checked) {
                    {
                        Icon(
                            painterResource(R.drawable.glyph_check),
                            contentDescription = null,
                            tint = colors.primary,
                            modifier = Modifier.size(16.dp),
                        )
                    }
                } else {
                    null
                },
        )
    }
}
