package com.misterdownloadmanager.android.m3e.ui

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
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
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.navigationevent.NavigationEventInfo
import androidx.navigationevent.compose.NavigationBackHandler
import androidx.navigationevent.compose.rememberNavigationEventState
import com.misterdownloadmanager.android.m3e.R
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.abs

/** The height the floating navigation bar takes at the bottom of the screen (0 when there is none). */
val LocalMdmFloatingNavInset = compositionLocalOf { 0.dp }

/**
 * True while the activity hosts the single persistent navigation bar outside the tab content, so
 * each screen's shell reserves its space without drawing a second one.
 */
val LocalMdmPersistentNav = compositionLocalOf { false }

/**
 * Counts what is open inside the Compose UI so the activity only sends back to the background when
 * there is nothing left to close (a subpage, a selection or an open search).
 */
object MdmBackGuard {
    var depth by mutableStateOf(0)
    var subpages by mutableStateOf(0)
}

/** Strong ease-out for the shell's quick transitions. */
private val MdmEaseOut = CubicBezierEasing(0.23f, 1f, 0.32f, 1f)

/** MDM's five destinations, all equal in the floating navigation bar. */
enum class MdmTab(@StringRes val label: Int, @DrawableRes val icon: Int, val source: String) {
    Home(R.string.nav_home, R.drawable.glyph_home, "Home"),
    Downloads(R.string.nav_downloads, R.drawable.glyph_download, "Downloads"),
    Browser(R.string.nav_browser, R.drawable.glyph_globe, "Browser"),
    Queues(R.string.nav_queues, R.drawable.glyph_queues, "Queues"),
    Settings(R.string.nav_settings, R.drawable.glyph_settings, "Settings"),
}

/**
 * The frame every M3E screen shares: a big bold page title in the top bar, the floating pill
 * navigation bar with five equal destinations, and the one constructive action (Add link) as a
 * round floating button above it when the screen has one.
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun MdmShell(
    tab: MdmTab,
    onTab: (MdmTab) -> Unit,
    modifier: Modifier = Modifier,
    onAddLink: (() -> Unit)? = null,
    onAddClipboard: (() -> Unit)? = null,
    onImportFile: (() -> Unit)? = null,
    onAddTorrent: (() -> Unit)? = null,
    back: (() -> Unit)? = null,
    screenTitle: String? = null,
    topBarSearch: (@Composable () -> Unit)? = null,
    topBarAction: (@Composable () -> Unit)? = null,
    bottomBar: (@Composable () -> Unit)? = null,
    notice: (@Composable () -> Unit)? = null,
    showNavBar: Boolean = true,
    handleBack: Boolean = false,
    searchOpen: Boolean = false,
    onSearchOpenChange: ((Boolean) -> Unit)? = null,
    searchQuery: String = "",
    onSearchQueryChange: ((String) -> Unit)? = null,
    searchPlaceholder: String = "",
    searchLabel: String = "",
    searchMenu: (@Composable () -> Unit)? = null,
    content: @Composable (PaddingValues) -> Unit,
) {
    var addExpanded by remember { mutableStateOf(false) }
    val haptics = LocalHapticFeedback.current
    val configuration = LocalConfiguration.current
    val persistentNav = LocalMdmPersistentNav.current
    val wide = back == null && configuration.screenWidthDp >= 720 && configuration.screenWidthDp > configuration.screenHeightDp
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    val focusManager = LocalFocusManager.current
    val keyboard = LocalSoftwareKeyboardController.current
    val searchAvailable = back == null && onSearchOpenChange != null && onSearchQueryChange != null
    val searchActive = searchAvailable && searchOpen
    val closeSearch: () -> Unit = {
        onSearchQueryChange?.invoke("")
        onSearchOpenChange?.invoke(false)
        focusManager.clearFocus()
        keyboard?.hide()
    }
    val searchBack = rememberNavigationEventState(NavigationEventInfo.None)
    NavigationBackHandler(
        state = searchBack,
        isBackEnabled = searchActive,
        onBackCompleted = closeSearch,
    )
    val pageBack = rememberNavigationEventState(NavigationEventInfo.None)
    NavigationBackHandler(
        state = pageBack,
        isBackEnabled = handleBack && back != null,
        onBackCompleted = { back?.invoke() },
    )
    val hasBack = back != null
    val blocksExit = hasBack || searchActive
    DisposableEffect(blocksExit) {
        if (blocksExit) MdmBackGuard.depth++
        onDispose { if (blocksExit) MdmBackGuard.depth-- }
    }
    DisposableEffect(hasBack) {
        if (hasBack) MdmBackGuard.subpages++
        onDispose { if (hasBack) MdmBackGuard.subpages-- }
    }
    Scaffold(
        modifier = modifier,
        containerColor = MaterialTheme.colorScheme.surface,
        topBar = {
            Column {
                val searchDesc = searchLabel.ifEmpty { tr("Search") }
                TopAppBar(
                    title = {
                        AnimatedContent(
                            targetState = searchActive,
                            transitionSpec = {
                                val dir = if (rtl) -1 else 1
                                if (targetState) {
                                    (fadeIn(tween(170, easing = MdmEaseOut)) +
                                        slideInHorizontally(tween(210, easing = MdmEaseOut)) { (it * 0.10f * dir).toInt() } +
                                        scaleIn(tween(210, easing = MdmEaseOut), initialScale = 0.94f)) togetherWith
                                        (fadeOut(tween(90)) +
                                            slideOutHorizontally(tween(130, easing = MdmEaseOut)) { (-it * 0.06f * dir).toInt() })
                                } else {
                                    (fadeIn(tween(170, easing = MdmEaseOut)) +
                                        slideInHorizontally(tween(200, easing = MdmEaseOut)) { (-it * 0.06f * dir).toInt() }) togetherWith
                                        (fadeOut(tween(90)) +
                                            slideOutHorizontally(tween(130, easing = MdmEaseOut)) { (it * 0.10f * dir).toInt() })
                                }
                            },
                            label = "topBarSearch",
                        ) { searching ->
                            if (searching) {
                                MdmTopBarSearchField(
                                    query = searchQuery,
                                    onQueryChange = { onSearchQueryChange?.invoke(it) },
                                    placeholder = searchPlaceholder.ifEmpty { tr("Search") },
                                    menu = searchMenu,
                                    onClose = closeSearch,
                                )
                            } else {
                                MdmTopBarTitle(
                                    tab = tab,
                                    back = back,
                                    screenTitle = screenTitle,
                                    topBarSearch = topBarSearch,
                                )
                            }
                        }
                    },
                    actions = {
                        AnimatedVisibility(
                            visible = !searchActive,
                            enter = fadeIn(tween(140)),
                            exit =
                                fadeOut(tween(80)) +
                                    shrinkHorizontally(
                                        tween(140, easing = MdmEaseOut),
                                        shrinkTowards = Alignment.End,
                                    ),
                        ) {
                            Row(
                                modifier = Modifier.padding(end = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                if (searchAvailable) {
                                    MdmTopBarCircleButton(
                                        icon = R.drawable.glyph_search,
                                        contentDescription = searchDesc,
                                        onClick = { onSearchOpenChange?.invoke(true) },
                                    )
                                }
                                if (topBarAction != null) {
                                    topBarAction()
                                }
                            }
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
            } else if (back == null && (showNavBar || persistentNav)) {
                if (showNavBar && !persistentNav) {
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
                } else {
                    // The activity draws the single persistent bar over the content; keep its slot.
                    Spacer(
                        modifier = Modifier.fillMaxWidth().navigationBarsPadding().height(80.dp),
                    )
                }
            }
        },
        floatingActionButton = {
            if (onAddLink != null) {
                val actions =
                    buildList {
                        if (onImportFile != null) {
                            add(Triple(tr("Import from a text file"), R.drawable.glyph_file_doc, onImportFile))
                        }
                        if (onAddClipboard != null) {
                            add(Triple(tr("From clipboard"), R.drawable.glyph_paste, onAddClipboard))
                        }
                        if (onAddTorrent != null) {
                            add(Triple(tr("Add .torrent"), R.drawable.glyph_file_torrent, onAddTorrent))
                        }
                        add(Triple(tr("Add link"), R.drawable.glyph_link, onAddLink))
                    }
                val hasMenu = actions.size > 1
                val menuMounted = remember { mutableStateOf(false) }
                val progress = remember(actions.size) { List(actions.size) { Animatable(0f) } }
                LaunchedEffect(addExpanded, hasMenu, actions.size) {
                    if (addExpanded && hasMenu) {
                        menuMounted.value = true
                        coroutineScope {
                            actions.forEachIndexed { index, _ ->
                                val order = actions.lastIndex - index
                                launch {
                                    if (order > 0) delay(order * 32L)
                                    progress[index].animateTo(
                                        targetValue = 1f,
                                        animationSpec =
                                            spring(
                                                dampingRatio = 0.66f,
                                                stiffness = 560f,
                                                visibilityThreshold = 0.001f,
                                            ),
                                    )
                                }
                            }
                        }
                    } else if (hasMenu) {
                        if (menuMounted.value) {
                            coroutineScope {
                                actions.forEachIndexed { index, _ ->
                                    launch {
                                        if (index > 0) delay(index * 15L)
                                        progress[index].animateTo(
                                            targetValue = 0f,
                                            animationSpec =
                                                tween(
                                                    durationMillis = 110,
                                                    easing = CubicBezierEasing(0.4f, 0f, 1f, 1f),
                                                ),
                                        )
                                    }
                                }
                            }
                        }
                        menuMounted.value = false
                    } else {
                        menuMounted.value = false
                        progress.forEach { it.snapTo(0f) }
                    }
                }
                val fabRotation by
                    animateFloatAsState(
                        targetValue = if (addExpanded && hasMenu) 45f else 0f,
                        animationSpec = spring(dampingRatio = 0.62f, stiffness = 520f, visibilityThreshold = 0.1f),
                        label = "fabIcon",
                    )
                val originX = if (rtl) 0f else 1f
                Column(
                    modifier = Modifier.padding(bottom = 8.dp),
                    horizontalAlignment = Alignment.End,
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    if (hasMenu && menuMounted.value) {
                        actions.forEachIndexed { index, (label, icon, action) ->
                            val p = progress[index]
                            Box(
                                modifier =
                                    Modifier.graphicsLayer {
                                        val v = p.value
                                        alpha = v.coerceIn(0f, 1f)
                                        translationY = (1f - v) * 26.dp.toPx()
                                        val s = 0.6f + 0.4f * v
                                        scaleX = s
                                        scaleY = s
                                        transformOrigin = TransformOrigin(originX, 1f)
                                    }
                            ) {
                                MdmFabMenuAction(label, icon, enabled = addExpanded) {
                                    addExpanded = false
                                    action()
                                }
                            }
                        }
                    }
                    FloatingActionButton(
                        onClick = {
                            haptics.performHapticFeedback(HapticFeedbackType.SegmentTick)
                            if (hasMenu) addExpanded = !addExpanded else onAddLink()
                        },
                        shape = CircleShape,
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                        elevation =
                            FloatingActionButtonDefaults.elevation(
                                defaultElevation = 0.dp,
                                pressedElevation = 0.dp,
                                focusedElevation = 0.dp,
                                hoveredElevation = 0.dp,
                            ),
                    ) {
                        Icon(
                            painterResource(R.drawable.glyph_add),
                            contentDescription = tr(if (addExpanded) "Close menu" else "Add link"),
                            modifier = Modifier.size(24.dp).graphicsLayer { rotationZ = fabRotation },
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
                val floatingNav = bottomBar == null && back == null
                val contentPadding =
                    if (floatingNav) {
                        val layoutDirection = LocalLayoutDirection.current
                        PaddingValues(
                            start = inner.calculateStartPadding(layoutDirection),
                            top = inner.calculateTopPadding(),
                            end = inner.calculateEndPadding(layoutDirection),
                            bottom = 0.dp,
                        )
                    } else {
                        inner
                    }
                CompositionLocalProvider(
                    LocalMdmFloatingNavInset provides if (floatingNav) inner.calculateBottomPadding() else 0.dp
                ) {
                    content(contentPadding)
                }
            }
        },
    )
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun MdmTopBarTitle(
    tab: MdmTab,
    back: (() -> Unit)?,
    screenTitle: String?,
    topBarSearch: (@Composable () -> Unit)?,
) {
    val colors = MaterialTheme.colorScheme
    if (back != null) {
        Text(
            screenTitle.orEmpty(),
            style = MaterialTheme.typography.titleLargeEmphasized,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    } else if (tab == MdmTab.Home) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Image(
                painterResource(R.drawable.mdm_logo),
                contentDescription = null,
                modifier = Modifier.size(32.dp).clip(CircleShape),
            )
            Text(
                tr("MDM"),
                style = MaterialTheme.typography.headlineMediumEmphasized,
                color = colors.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    } else {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                tr(tab.source),
                style = MaterialTheme.typography.headlineMediumEmphasized,
                color = colors.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (topBarSearch != null) {
                Box(modifier = Modifier.weight(1f)) { topBarSearch() }
            }
        }
    }
}

@Composable
private fun MdmTopBarCircleButton(
    @DrawableRes icon: Int,
    contentDescription: String,
    onClick: () -> Unit,
) {
    Surface(
        onClick = onClick,
        modifier = Modifier.size(48.dp),
        shape = CircleShape,
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
    ) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Icon(
                painterResource(icon),
                contentDescription = contentDescription,
                modifier = Modifier.size(24.dp),
            )
        }
    }
}

@Composable
private fun MdmTopBarSearchField(
    query: String,
    onQueryChange: (String) -> Unit,
    placeholder: String,
    menu: (@Composable () -> Unit)?,
    onClose: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val focusRequester = remember { FocusRequester() }
    val keyboard = LocalSoftwareKeyboardController.current
    val focusManager = LocalFocusManager.current
    val closeDescription = tr("Close search")
    LaunchedEffect(Unit) {
        runCatching { focusRequester.requestFocus() }
        keyboard?.show()
    }
    Surface(
        modifier = Modifier.fillMaxWidth().height(48.dp),
        shape = RoundedCornerShape(percent = 50),
        color = colors.surfaceContainerHigh,
        contentColor = colors.onSurface,
    ) {
        Row(
            modifier = Modifier.fillMaxSize().padding(start = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Icon(
                painterResource(R.drawable.glyph_search),
                contentDescription = null,
                tint = colors.onSurfaceVariant,
                modifier = Modifier.size(20.dp),
            )
            BasicTextField(
                value = query,
                onValueChange = onQueryChange,
                singleLine = true,
                textStyle = MaterialTheme.typography.bodyLarge.copy(color = colors.onSurface),
                cursorBrush = SolidColor(colors.primary),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions =
                    KeyboardActions(
                        onSearch = {
                            focusManager.clearFocus()
                            keyboard?.hide()
                        },
                    ),
                modifier = Modifier.weight(1f).focusRequester(focusRequester),
                decorationBox = { inner ->
                    Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.CenterStart) {
                        if (query.isEmpty()) {
                            Text(
                                placeholder,
                                style = MaterialTheme.typography.bodyLarge,
                                color = colors.onSurfaceVariant,
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        inner()
                    }
                },
            )
            if (menu != null) menu()
            IconButton(onClick = onClose) {
                Icon(
                    painterResource(R.drawable.glyph_close),
                    contentDescription = closeDescription,
                    tint = colors.onSurfaceVariant,
                    modifier = Modifier.size(20.dp),
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun MdmNavRail(
    selected: MdmTab,
    onTab: (MdmTab) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    val haptics = LocalHapticFeedback.current
    Surface(
        modifier = modifier,
        color = colors.surfaceContainerLow,
        contentColor = colors.onSurface,
        border = BorderStroke(1.dp, colors.outlineVariant),
    ) {
        Column(
            modifier = Modifier.fillMaxHeight().padding(vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            for (item in MdmTab.entries) {
                val on = item == selected
                val label = tr(item.source)
                val interaction = remember { MutableInteractionSource() }
                val container by
                    animateColorAsState(
                        targetValue = if (on) colors.primary else Color.Transparent,
                        animationSpec = MaterialTheme.motionScheme.fastEffectsSpec(),
                        label = "railItemContainer",
                    )
                val content by
                    animateColorAsState(
                        targetValue = if (on) colors.onPrimary else colors.onSurfaceVariant,
                        animationSpec =
                            tween(
                                durationMillis = 160,
                                delayMillis = if (on) 60 else 0,
                                easing = MdmEaseOut,
                            ),
                        label = "railItemContent",
                    )
                val iconScale by
                    animateFloatAsState(
                        targetValue = if (on) 1.12f else 1f,
                        animationSpec = spring(dampingRatio = 0.66f, stiffness = 500f, visibilityThreshold = 0.01f),
                        label = "railItemIconScale",
                    )
                Column(
                    modifier = Modifier
                        .width(64.dp)
                        .selectable(
                            selected = on,
                            interactionSource = interaction,
                            indication = null,
                            onClick = {
                                if (!on) {
                                    haptics.performHapticFeedback(HapticFeedbackType.SegmentTick)
                                    onTab(item)
                                }
                            },
                            role = Role.Tab,
                        )
                        .semantics { contentDescription = label }
                        .padding(vertical = 6.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Surface(
                        shape = RoundedCornerShape(percent = 50),
                        color = container,
                        contentColor = content,
                    ) {
                        Icon(
                            painterResource(item.icon),
                            contentDescription = null,
                            modifier = Modifier
                                .padding(8.dp)
                                .size(22.dp)
                                .graphicsLayer {
                                    scaleX = iconScale
                                    scaleY = iconScale
                                },
                        )
                    }
                    Text(
                        label,
                        style = MaterialTheme.typography.labelMedium,
                        color = if (on) colors.onSurface else colors.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun MdmFabMenuAction(
    label: String,
    icon: Int,
    enabled: Boolean = true,
    onClick: () -> Unit,
) {
    val haptics = LocalHapticFeedback.current
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by
        animateFloatAsState(
            targetValue = if (pressed) 0.95f else 1f,
            animationSpec = spring(dampingRatio = 0.65f, stiffness = 520f, visibilityThreshold = 0.001f),
            label = "fabActionScale",
        )
    Surface(
        onClick = {
            haptics.performHapticFeedback(HapticFeedbackType.SegmentTick)
            onClick()
        },
        enabled = enabled,
        modifier = Modifier.graphicsLayer {
            scaleX = scale
            scaleY = scale
        },
        shape = RoundedCornerShape(percent = 50),
        color = MaterialTheme.colorScheme.secondaryContainer,
        contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
        interactionSource = interaction,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Icon(painterResource(icon), contentDescription = null, modifier = Modifier.size(20.dp))
            Text(label, style = MaterialTheme.typography.labelLargeEmphasized)
        }
    }
}

/**
 * The bottom dock lifted off the edge into a tactile capsule: a tonal surface step and a bright
 * selected pill that slides between destinations while the other icons stay quiet.
 */
@Composable
fun MdmFloatingNavBar(
    selected: MdmTab,
    onTab: (MdmTab) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    val haptics = LocalHapticFeedback.current
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    val pill = remember { Animatable(selected.ordinal.toFloat()) }
    LaunchedEffect(selected) {
        pill.animateTo(
            targetValue = selected.ordinal.toFloat(),
            animationSpec = spring(dampingRatio = 0.76f, stiffness = 340f, visibilityThreshold = 0.001f),
        )
    }
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(percent = 50),
        color = colors.surfaceContainer,
        contentColor = colors.onSurface,
        shadowElevation = 0.dp,
    ) {
        BoxWithConstraints(
            modifier = Modifier.fillMaxWidth().height(64.dp).padding(horizontal = 6.dp, vertical = 8.dp),
        ) {
            val itemWidth = maxWidth / MdmTab.entries.size
            val lastIndex = MdmTab.entries.lastIndex
            Box(
                modifier =
                    Modifier
                        .align(Alignment.TopLeft)
                        .width(itemWidth)
                        .fillMaxHeight()
                        .padding(horizontal = 4.dp)
                        .graphicsLayer {
                            val w = itemWidth.toPx()
                            translationX = if (rtl) (lastIndex - pill.value) * w else pill.value * w
                            val stretch = (abs(pill.velocity) * 0.012f).coerceIn(0f, 0.18f)
                            scaleX = 1f + stretch
                            scaleY = 1f - stretch * 0.5f
                        }
                        .background(colors.primary, RoundedCornerShape(percent = 50)),
            )
            Row(
                modifier = Modifier.fillMaxSize(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                MdmTab.entries.forEach { item ->
                    MdmFloatingNavItem(
                        item = item,
                        label = tr(item.source),
                        selected = item == selected,
                        onClick = {
                            if (item != selected) {
                                haptics.performHapticFeedback(HapticFeedbackType.SegmentTick)
                                onTab(item)
                            }
                        },
                        modifier = Modifier.weight(1f).fillMaxHeight(),
                    )
                }
            }
        }
    }
}

@Composable
private fun MdmFloatingNavItem(
    item: MdmTab,
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val content by
        animateColorAsState(
            targetValue = if (selected) colors.onPrimary else colors.onSurfaceVariant,
            animationSpec =
                tween(
                    durationMillis = 160,
                    delayMillis = if (selected) 70 else 0,
                    easing = MdmEaseOut,
                ),
            label = "navItemContent",
        )
    val iconScale by
        animateFloatAsState(
            targetValue = if (selected) 1.1f else 1f,
            animationSpec = spring(dampingRatio = 0.68f, stiffness = 480f, visibilityThreshold = 0.01f),
            label = "navItemIconScale",
        )
    val pressScale by
        animateFloatAsState(
            targetValue = if (pressed) 0.9f else 1f,
            animationSpec = spring(dampingRatio = 0.65f, stiffness = 520f, visibilityThreshold = 0.001f),
            label = "navItemPressScale",
        )
    Box(
        modifier =
            modifier
                .graphicsLayer {
                    scaleX = pressScale
                    scaleY = pressScale
                }
                .selectable(
                    selected = selected,
                    interactionSource = interaction,
                    indication = null,
                    onClick = onClick,
                    role = Role.Tab,
                )
                .semantics { contentDescription = label },
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            painterResource(item.icon),
            contentDescription = null,
            tint = content,
            modifier = Modifier
                .size(24.dp)
                .graphicsLayer {
                    scaleX = iconScale
                    scaleY = iconScale
                },
        )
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
        modifier = modifier.height(48.dp),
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
                        modifier = Modifier.size(20.dp),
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
