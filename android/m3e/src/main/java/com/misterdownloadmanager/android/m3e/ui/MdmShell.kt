package com.misterdownloadmanager.android.m3e.ui

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.misterdownloadmanager.android.m3e.R

/** MDM's five destinations, all equal in the floating navigation bar. */
enum class MdmTab(@StringRes val label: Int, @DrawableRes val icon: Int, val source: String) {
    Home(R.string.nav_home, R.drawable.glyph_home, "Home"),
    Downloads(R.string.nav_downloads, R.drawable.glyph_download, "Downloads"),
    Browser(R.string.nav_browser, R.drawable.glyph_globe, "Browser"),
    Queues(R.string.nav_queues, R.drawable.glyph_queues, "Queues"),
    Settings(R.string.nav_settings, R.drawable.glyph_sliders, "Settings"),
}

/**
 * The frame every M3E screen shares: a compact top bar with MDM's logo and name, the floating
 * pill navigation bar with five equal destinations, and the one constructive action (Add link)
 * as a round floating button above it when the screen has one.
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun MdmShell(
    tab: MdmTab,
    onTab: (MdmTab) -> Unit,
    onAddLink: (() -> Unit)? = null,
    onAddClipboard: (() -> Unit)? = null,
    onImportFile: (() -> Unit)? = null,
    onBatch: (() -> Unit)? = null,
    onLinkGrabber: (() -> Unit)? = null,
    onAddTorrent: (() -> Unit)? = null,
    back: (() -> Unit)? = null,
    screenTitle: String? = null,
    topBarSearch: (@Composable () -> Unit)? = null,
    topBarAction: (@Composable () -> Unit)? = null,
    bottomBar: (@Composable () -> Unit)? = null,
    notice: (@Composable () -> Unit)? = null,
    content: @Composable (PaddingValues) -> Unit,
) {
    var addExpanded by remember { mutableStateOf(false) }
    val configuration = LocalConfiguration.current
    val wide = back == null && configuration.screenWidthDp >= 720 && configuration.screenWidthDp > configuration.screenHeightDp
    Scaffold(
        containerColor = MaterialTheme.colorScheme.surface,
        topBar = {
            Column {
            TopAppBar(
                title = {
                    if (back != null) {
                        Text(
                            screenTitle.orEmpty(),
                            style = MaterialTheme.typography.titleLarge,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    } else {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Image(
                                painterResource(R.drawable.mdm_logo),
                                contentDescription = null,
                                modifier = Modifier.size(26.dp).clip(CircleShape),
                            )
                            Text(
                                "MDM",
                                style = MaterialTheme.typography.titleMediumEmphasized,
                                maxLines = 1,
                                softWrap = false,
                            )
                            if (topBarSearch != null) {
                                Box(modifier = Modifier.weight(1f)) { topBarSearch() }
                            }
                        }
                    }
                },
                actions = {
                    if (topBarAction != null) {
                        Box(modifier = Modifier.padding(end = 8.dp)) { topBarAction() }
                    }
                },
                navigationIcon = {
                    if (back != null) {
                        IconButton(onClick = back) {
                            Icon(
                                painterResource(R.drawable.glyph_back),
                                contentDescription = tr("Back"),
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                ),
            )
            notice?.invoke()
            }
        },
        bottomBar = {
            if (wide) {
                // The rail below takes its place on a tablet in landscape.
            } else if (bottomBar != null) {
                bottomBar()
            } else if (back == null) {
                Box(
                    modifier =
                        Modifier.fillMaxWidth()
                            .navigationBarsPadding()
                            .padding(start = 16.dp, end = 16.dp, bottom = 16.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    MdmFloatingNavBar(
                        selected = tab,
                        onTab = onTab,
                        modifier = Modifier.widthIn(max = 480.dp).fillMaxWidth(),
                    )
                }
            }
        },
        floatingActionButton = {
            if (onAddLink != null) {
                val hasMenu = onAddClipboard != null || onImportFile != null || onBatch != null || onLinkGrabber != null || onAddTorrent != null
                Column(
                    modifier = Modifier.padding(bottom = 8.dp),
                    horizontalAlignment = Alignment.End,
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    if (addExpanded && hasMenu) {
                        MdmFabMenuAction(tr("Add link"), R.drawable.glyph_add) {
                            addExpanded = false
                            onAddLink()
                        }
                        if (onAddClipboard != null) {
                            MdmFabMenuAction(tr("From clipboard"), R.drawable.glyph_share) {
                                addExpanded = false
                                onAddClipboard()
                            }
                        }
                        if (onImportFile != null) {
                            MdmFabMenuAction(tr("Import text file"), R.drawable.glyph_folder) {
                                addExpanded = false
                                onImportFile()
                            }
                        }
                        if (onBatch != null) {
                            MdmFabMenuAction(tr("Batch download"), R.drawable.glyph_download) {
                                addExpanded = false
                                onBatch()
                            }
                        }
                        if (onLinkGrabber != null) {
                            MdmFabMenuAction(tr("Link grabber"), R.drawable.glyph_globe) {
                                addExpanded = false
                                onLinkGrabber()
                            }
                        }
                        if (onAddTorrent != null) {
                            MdmFabMenuAction(tr("Open .torrent file"), R.drawable.glyph_folder) {
                                addExpanded = false
                                onAddTorrent()
                            }
                        }
                    }
                    FloatingActionButton(
                        onClick = { if (hasMenu) addExpanded = !addExpanded else onAddLink() },
                        shape = CircleShape,
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                    ) {
                        Icon(
                            painterResource(if (addExpanded) R.drawable.glyph_close else R.drawable.glyph_add),
                            contentDescription = tr(if (addExpanded) "Close menu" else "Add link"),
                            modifier = Modifier.size(24.dp),
                        )
                    }
                }
            }
        },
        content = { inner ->
            if (wide) {
                Row(modifier = Modifier.fillMaxSize()) {
                    MdmNavRail(
                        selected = tab,
                        onTab = onTab,
                        modifier = Modifier.width(78.dp).fillMaxHeight(),
                    )
                    Box(modifier = Modifier.weight(1f)) { content(inner) }
                }
            } else {
                content(inner)
            }
        },
    )
}

@Composable
private fun MdmNavRail(
    selected: MdmTab,
    onTab: (MdmTab) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    Surface(
        modifier = modifier,
        color = colors.surfaceContainerLow,
        contentColor = colors.onSurface,
    ) {
        Column(
            modifier = Modifier.fillMaxHeight().padding(vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            for (item in MdmTab.entries) {
                val on = item == selected
                val label = tr(item.source)
                Column(
                    modifier = Modifier
                        .width(64.dp)
                        .selectable(selected = on, onClick = { onTab(item) }, role = Role.Tab)
                        .semantics { contentDescription = label }
                        .padding(vertical = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(3.dp),
                ) {
                    Surface(
                        shape = CircleShape,
                        color = if (on) colors.secondaryContainer else Color.Transparent,
                        contentColor = if (on) colors.onSecondaryContainer else colors.onSurfaceVariant,
                    ) {
                        Icon(
                            painterResource(item.icon),
                            contentDescription = null,
                            modifier = Modifier.padding(8.dp).size(22.dp),
                        )
                    }
                    Text(
                        label,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (on) colors.onSurface else colors.onSurfaceVariant,
                        maxLines = 1,
                    )
                }
            }
        }
    }
}

@Composable
private fun MdmFabMenuAction(label: String, icon: Int, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(percent = 50),
        color = MaterialTheme.colorScheme.secondaryContainer,
        contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Icon(painterResource(icon), contentDescription = null, modifier = Modifier.size(18.dp))
            Text(label, style = MaterialTheme.typography.labelLarge)
        }
    }
}

/** One shared caption style so every destination label is the same size. */
@Composable
private fun mdmNavLabelStyle(): TextStyle =
    MaterialTheme.typography.labelSmall.copy(
        fontSize = 10.sp,
        lineHeight = 12.sp,
        letterSpacing = 0.sp,
    )

/** The bottom bar lifted off the edge into its own pill, with five equal destinations. */
@Composable
fun MdmFloatingNavBar(
    selected: MdmTab,
    onTab: (MdmTab) -> Unit,
    modifier: Modifier = Modifier,
) {
    val compact = LocalConfiguration.current.screenWidthDp < 350
    val edgePadding = if (compact) 8.dp else 12.dp
    val labelStyle = mdmNavLabelStyle()
    val labels = MdmTab.entries.associateWith { tr(it.source) }
    val measurer = rememberTextMeasurer()
    val density = LocalDensity.current
    val barHeight = 64.dp
    val labelLineHeight = 16.dp
    BoxWithConstraints(modifier = modifier) {
        val innerWidth = (maxWidth - edgePadding * 2).coerceAtLeast(0.dp)
        val cellWidth = innerWidth / MdmTab.entries.size
        val labelWidths =
            labels.mapValues { (_, label) ->
                with(density) {
                    measurer
                        .measure(
                            text = label,
                            style = labelStyle,
                            maxLines = 1,
                            softWrap = false,
                        )
                        .size.width
                        .toDp()
                }
            }
        // Five equal-width cells always. If a full label cannot fit its fifth of the pill, only
        // the active label is drawn; the same fixed label line stays reserved in every cell so
        // icons keep identical positions across selection and font scale.
        val allLabelsFit = labelWidths.values.all { it <= (cellWidth - 6.dp).coerceAtLeast(0.dp) }
        Box(modifier = Modifier.fillMaxWidth()) {
            Surface(
                modifier = Modifier.matchParentSize(),
                shape = RoundedCornerShape(percent = 50),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                contentColor = MaterialTheme.colorScheme.onSurface,
                shadowElevation = 2.dp,
            ) {}
            Row(
                modifier =
                    Modifier.fillMaxWidth()
                        .height(barHeight)
                        .padding(horizontal = edgePadding),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                MdmTab.entries.forEach { item ->
                    Box(
                        modifier = Modifier.weight(1f).fillMaxHeight(),
                        contentAlignment = Alignment.Center,
                    ) {
                        MdmFloatingNavItem(
                            item = item,
                            label = labels.getValue(item),
                            labelStyle = labelStyle,
                            showLabel = allLabelsFit || item == selected,
                            labelLineHeight = labelLineHeight,
                            selected = item == selected,
                            onClick = { onTab(item) },
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun MdmFloatingNavItem(
    item: MdmTab,
    label: String,
    labelStyle: TextStyle,
    showLabel: Boolean,
    labelLineHeight: Dp,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val container by
        animateColorAsState(
            targetValue = if (selected) colors.secondaryContainer else Color.Transparent,
            animationSpec = MaterialTheme.motionScheme.defaultEffectsSpec(),
            label = "navItemContainer",
        )
    val content by
        animateColorAsState(
            targetValue = if (selected) colors.onSecondaryContainer else colors.onSurfaceVariant,
            animationSpec = MaterialTheme.motionScheme.defaultEffectsSpec(),
            label = "navItemContent",
        )
    Surface(
        modifier = Modifier.fillMaxSize().padding(vertical = 6.dp),
        shape = RoundedCornerShape(percent = 50),
        color = container,
        contentColor = content,
    ) {
        Column(
            modifier =
                Modifier.fillMaxSize()
                    .selectable(selected = selected, onClick = onClick, role = Role.Tab)
                    .semantics { contentDescription = label }
                    .padding(horizontal = 2.dp, vertical = 2.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Icon(
                painterResource(item.icon),
                contentDescription = null,
                modifier = Modifier.size(22.dp),
            )
            Spacer(modifier = Modifier.height(2.dp))
            Box(
                modifier = Modifier.fillMaxWidth().height(labelLineHeight),
                contentAlignment = Alignment.Center,
            ) {
                if (showLabel) {
                    Text(
                        label,
                        style = labelStyle,
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.fillMaxWidth().clearAndSetSemantics {},
                    )
                }
            }
        }
    }
}


/** A compact pill search field for the top app bar. */
@Composable
fun MdmSearchPill(
    query: String,
    onQueryChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    Surface(
        modifier = modifier.height(46.dp),
        shape = RoundedCornerShape(percent = 50),
        color = colors.surfaceContainerHigh,
        contentColor = colors.onSurface,
    ) {
        BasicTextField(
            value = query,
            onValueChange = onQueryChange,
            singleLine = true,
            textStyle = MaterialTheme.typography.bodyMedium.copy(color = colors.onSurface),
            cursorBrush = SolidColor(colors.primary),
            modifier = Modifier.fillMaxSize(),
            decorationBox = { inner ->
                Row(
                    modifier = Modifier.fillMaxSize().padding(horizontal = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(
                        painterResource(R.drawable.glyph_search),
                        contentDescription = null,
                        tint = colors.onSurfaceVariant,
                        modifier = Modifier.size(18.dp),
                    )
                    Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                        if (query.isEmpty()) {
                            Text(
                                placeholder,
                                style = MaterialTheme.typography.bodyMedium,
                                color = colors.onSurfaceVariant,
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        inner()
                    }
                }
            },
        )
    }
}

/** A slim notice under the top bar (offline, notifications off), with an optional action. */
@Composable
fun MdmNoticeBar(
    text: String,
    icon: Int? = null,
    action: String? = null,
    onAction: (() -> Unit)? = null,
    onDismiss: (() -> Unit)? = null,
) {
    val colors = MaterialTheme.colorScheme
    Surface(color = colors.tertiaryContainer, contentColor = colors.onTertiaryContainer) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            if (icon != null) Icon(painterResource(icon), contentDescription = null, modifier = Modifier.size(18.dp))
            Text(text, style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
            if (action != null && onAction != null) {
                TextButton(onClick = onAction) { Text(action, style = MaterialTheme.typography.labelLarge) }
            }
            if (onDismiss != null) {
                IconButton(onClick = onDismiss, modifier = Modifier.size(28.dp)) {
                    Icon(painterResource(R.drawable.glyph_close), contentDescription = tr("Dismiss"), modifier = Modifier.size(16.dp))
                }
            }
        }
    }
}
