package com.misterdownloadmanager.android.m3e.ui

import androidx.annotation.DrawableRes
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MediumExtendedFloatingActionButton
import androidx.compose.material3.MediumFlexibleTopAppBar
import androidx.compose.material3.NavigationItemIconPosition
import androidx.compose.material3.Scaffold
import androidx.compose.material3.ShortNavigationBar
import androidx.compose.material3.ShortNavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.res.painterResource
import com.misterdownloadmanager.android.m3e.R
import com.misterdownloadmanager.android.m3e.theme.MdmTheme

/** MDM's five destinations, as the phone's bottom bar names them (crates/app/src/phone.rs). */
enum class MdmTab(val label: String, @DrawableRes val icon: Int) {
    Downloads("Downloads", R.drawable.glyph_download),
    Home("Home", R.drawable.glyph_home),
    Browser("Browser", R.drawable.glyph_globe),
    Queues("Queues", R.drawable.glyph_queues),
    Settings("Settings", R.drawable.glyph_sliders),
}

/**
 * The frame every M3E screen shares: a medium flexible app bar, the short navigation bar on the
 * bottom and the one constructive action (Add link, MDM's green) as an extended FAB above it.
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun MdmShell(
    tab: MdmTab,
    onTab: (MdmTab) -> Unit,
    title: String,
    subtitle: String,
    onAddLink: () -> Unit,
    content: @Composable (PaddingValues) -> Unit,
) {
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()
    val extra = MdmTheme.extraColors
    Scaffold(
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        containerColor = androidx.compose.material3.MaterialTheme.colorScheme.surface,
        topBar = {
            MediumFlexibleTopAppBar(
                title = { Text(title) },
                subtitle = { Text(subtitle) },
                actions = {
                    FilledTonalIconButton(
                        onClick = { onTab(MdmTab.Settings) },
                        shapes = IconButtonDefaults.shapes(),
                    ) {
                        Icon(
                            painterResource(R.drawable.glyph_sliders),
                            contentDescription = "Settings",
                        )
                    }
                },
                scrollBehavior = scrollBehavior,
            )
        },
        bottomBar = {
            ShortNavigationBar {
                MdmTab.entries.forEach { item ->
                    ShortNavigationBarItem(
                        selected = item == tab,
                        onClick = { onTab(item) },
                        icon = { Icon(painterResource(item.icon), contentDescription = null) },
                        label = { Text(item.label) },
                        iconPosition = NavigationItemIconPosition.Top,
                    )
                }
            }
        },
        floatingActionButton = {
            MediumExtendedFloatingActionButton(
                text = { Text("Add link") },
                icon = {
                    Icon(painterResource(R.drawable.glyph_add), contentDescription = null)
                },
                onClick = onAddLink,
                containerColor = extra.go,
                contentColor = extra.onGo,
            )
        },
        content = content,
    )
}
