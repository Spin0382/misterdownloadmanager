package com.misterdownloadmanager.android.m3e.ui

import androidx.annotation.DrawableRes
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MediumExtendedFloatingActionButton
import androidx.compose.material3.MediumFlexibleTopAppBar
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.min
import com.misterdownloadmanager.android.m3e.R
import com.misterdownloadmanager.android.m3e.theme.MdmTheme
import com.misterdownloadmanager.android.m3e.theme.mdmNarrow

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
internal val MdmBadgeShape: Shape
    @Composable get() = MaterialShapes.Cookie12Sided.toShape()

/** MDM's five destinations, as the phone's bottom bar names them (crates/app/src/phone.rs). */
enum class MdmTab(val label: String, @DrawableRes val icon: Int) {
    Downloads("Downloads", R.drawable.glyph_download),
    Home("Home", R.drawable.glyph_home),
    Browser("Browser", R.drawable.glyph_globe),
    Queues("Queues", R.drawable.glyph_queues),
    Settings("Settings", R.drawable.glyph_sliders),
}

/**
 * The frame every M3E screen shares: a large flexible app bar that collapses on scroll, a
 * floating pill navigation bar at the bottom, and the one constructive action (Add link, MDM's
 * green) as an extended FAB above it when the screen has one.
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun MdmShell(
    tab: MdmTab,
    onTab: (MdmTab) -> Unit,
    title: String,
    onAddLink: (() -> Unit)? = null,
    content: @Composable (PaddingValues) -> Unit,
) {
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()
    val extra = MdmTheme.extraColors
    Scaffold(
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        containerColor = MaterialTheme.colorScheme.surface,
        topBar = {
            MediumFlexibleTopAppBar(
                title = { Text(title) },
                scrollBehavior = scrollBehavior,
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
                Column(
                    modifier = Modifier.widthIn(max = 480.dp).fillMaxWidth(),
                    horizontalAlignment = Alignment.End,
                ) {
                    if (onAddLink != null) {
                        Spacer(Modifier.height(8.dp))
                        MediumExtendedFloatingActionButton(
                            text = { Text("Add link") },
                            icon = {
                                Icon(
                                    painterResource(R.drawable.glyph_add),
                                    contentDescription = null,
                                )
                            },
                            onClick = onAddLink,
                            containerColor = extra.go,
                            contentColor = extra.onGo,
                        )
                        Spacer(Modifier.height(12.dp))
                    }
                    MdmFloatingNavBar(
                        selected = tab,
                        onTab = onTab,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        },
        content = content,
    )
}

/** The bottom bar lifted off the edge into its own pill, the chosen destination a tonal pill. */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun MdmFloatingNavBar(
    selected: MdmTab,
    onTab: (MdmTab) -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(percent = 50),
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        contentColor = MaterialTheme.colorScheme.onSurface,
        shadowElevation = 2.dp,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            MdmTab.entries.forEach { item ->
                MdmFloatingNavItem(
                    item = item,
                    selected = item == selected,
                    onClick = { onTab(item) },
                )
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
    modifier: Modifier = Modifier,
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
        modifier = modifier,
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
