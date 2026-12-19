package com.misterdownloadmanager.android.m3e.ui

import androidx.annotation.DrawableRes
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.selection.selectable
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
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.misterdownloadmanager.android.m3e.R
import com.misterdownloadmanager.android.m3e.theme.MdmTheme
import com.misterdownloadmanager.android.m3e.theme.mdmNarrow
import kotlin.math.min

/** MDM's five destinations, Home first and the browser button in the middle of the bar. */
enum class MdmTab(val label: String, @DrawableRes val icon: Int) {
    Home("Home", R.drawable.glyph_home),
    Downloads("Downloads", R.drawable.glyph_download),
    Browser("Browser", R.drawable.glyph_globe),
    Queues("Queues", R.drawable.glyph_queues),
    Settings("Settings", R.drawable.glyph_sliders),
}

/**
 * The frame every M3E screen shares: a compact top bar with MDM's logo and name, the floating
 * pill navigation bar with the browser button raised in the middle, and the one constructive
 * action (Add link, MDM's green) as a round floating button above it when the screen has one.
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun MdmShell(
    tab: MdmTab,
    onTab: (MdmTab) -> Unit,
    onAddLink: (() -> Unit)? = null,
    back: (() -> Unit)? = null,
    screenTitle: String? = null,
    content: @Composable (PaddingValues) -> Unit,
) {
    val extra = MdmTheme.extraColors
    Scaffold(
        containerColor = MaterialTheme.colorScheme.surface,
        topBar = {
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
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Image(
                                painterResource(R.drawable.mdm_logo),
                                contentDescription = null,
                                modifier = Modifier.size(30.dp).clip(CircleShape),
                            )
                            Text(
                                "Mister Download Manager",
                                style = MaterialTheme.typography.titleMediumEmphasized,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                },
                navigationIcon =
                    if (back != null) {
                        {
                            IconButton(onClick = back) {
                                Icon(
                                    painterResource(R.drawable.glyph_back),
                                    contentDescription = "Back",
                                )
                            }
                        }
                    } else {
                        null
                    },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                ),
            )
        },
        bottomBar = {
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
        },
        floatingActionButton = {
            if (onAddLink != null) {
                FloatingActionButton(
                    onClick = onAddLink,
                    modifier = Modifier.padding(bottom = 8.dp),
                    shape = CircleShape,
                    containerColor = extra.go,
                    contentColor = extra.onGo,
                ) {
                    Icon(
                        painterResource(R.drawable.glyph_add),
                        contentDescription = "Add link",
                        modifier = Modifier.size(24.dp),
                    )
                }
            }
        },
        content = content,
    )
}

/** The bottom bar lifted off the edge into its own pill; the browser sits proud in the middle. */
@Composable
private fun MdmFloatingNavBar(
    selected: MdmTab,
    onTab: (MdmTab) -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(modifier = modifier) {
        Surface(
            modifier = Modifier.fillMaxWidth().height(60.dp),
            shape = RoundedCornerShape(percent = 50),
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            contentColor = MaterialTheme.colorScheme.onSurface,
            shadowElevation = 2.dp,
        ) {}
        Row(
            modifier = Modifier.fillMaxWidth().height(60.dp).padding(horizontal = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            val before = MdmTab.entries.takeWhile { it != MdmTab.Browser }
            val after = MdmTab.entries.dropWhile { it != MdmTab.Browser }.drop(1)
            Row(
                modifier = Modifier.weight(1f),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                before.forEach { item ->
                    MdmFloatingNavItem(
                        item = item,
                        selected = item == selected,
                        onClick = { onTab(item) },
                    )
                }
            }
            MdmBrowserButton(item = MdmTab.Browser, onClick = { onTab(MdmTab.Browser) })
            Row(
                modifier = Modifier.weight(1f),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                after.forEach { item ->
                    MdmFloatingNavItem(
                        item = item,
                        selected = item == selected,
                        onClick = { onTab(item) },
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun MdmFloatingNavItem(
    item: MdmTab,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    // A capped scale keeps the five labels inside the pill at large system font sizes; they
    // still grow up to 1.15x and ellipsize past it.
    val fontScale = LocalDensity.current.fontScale
    val labelScale = min(fontScale, 1.15f)
    val labelStyle =
        MaterialTheme.typography.labelSmall.mdmNarrow().let {
            it.copy(
                fontSize = (it.fontSize.value * labelScale / fontScale).sp,
                lineHeight = (it.lineHeight.value * labelScale / fontScale).sp,
            )
        }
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
        shape = RoundedCornerShape(percent = 50),
        color = container,
        contentColor = content,
    ) {
        Column(
            modifier =
                Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                    .selectable(selected = selected, onClick = onClick, role = Role.Tab)
                    .padding(horizontal = 4.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Icon(
                painterResource(item.icon),
                contentDescription = null,
                modifier = Modifier.size(22.dp),
            )
            Text(
                item.label,
                style = labelStyle,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

/** The browser stands proud of the bar in the brand blue, a size larger than its neighbours. */
@Composable
private fun MdmBrowserButton(item: MdmTab, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        modifier = Modifier.size(64.dp).offset(y = (-6).dp),
        shape = CircleShape,
        color = MaterialTheme.colorScheme.primary,
        contentColor = MaterialTheme.colorScheme.onPrimary,
        shadowElevation = 6.dp,
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Icon(
                painterResource(item.icon),
                contentDescription = null,
                modifier = Modifier.size(24.dp),
            )
            Text(
                item.label,
                style =
                    MaterialTheme.typography.labelSmall.mdmNarrow().copy(
                        fontSize = 10.sp,
                        lineHeight = 12.sp,
                    ),
                maxLines = 1,
            )
        }
    }
}
