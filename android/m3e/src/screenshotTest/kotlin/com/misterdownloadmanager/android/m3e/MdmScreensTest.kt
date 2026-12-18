package com.misterdownloadmanager.android.m3e

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.android.tools.screenshot.PreviewTest
import com.misterdownloadmanager.android.m3e.theme.MdmTheme
import com.misterdownloadmanager.android.m3e.ui.MdmDownloadsScreen
import com.misterdownloadmanager.android.m3e.ui.MdmHomeScreen
import com.misterdownloadmanager.android.m3e.ui.MdmHomeState

private const val BREAKPOINT_MOBILE_WIDTH = 360
private const val BREAKPOINT_MOBILE_HEIGHT = 800

@PreviewTest
@Preview(name = "Home light", widthDp = BREAKPOINT_MOBILE_WIDTH, heightDp = BREAKPOINT_MOBILE_HEIGHT, showBackground = true)
@Composable
fun HomeLightPreview() {
    MdmTheme(dark = false) { MdmHomeScreen(state = sampleHome()) }
}

@PreviewTest
@Preview(name = "Home dark", widthDp = BREAKPOINT_MOBILE_WIDTH, heightDp = BREAKPOINT_MOBILE_HEIGHT, showBackground = true)
@Composable
fun HomeDarkPreview() {
    MdmTheme(dark = true) { MdmHomeScreen(state = sampleHome()) }
}

@PreviewTest
@Preview(
    name = "Home large font",
    widthDp = BREAKPOINT_MOBILE_WIDTH,
    heightDp = BREAKPOINT_MOBILE_HEIGHT,
    fontScale = 1.3f,
    showBackground = true,
)
@Composable
fun HomeLargeFontPreview() {
    MdmTheme(dark = false) { MdmHomeScreen(state = sampleHome()) }
}

@PreviewTest
@Preview(name = "Home idle", widthDp = BREAKPOINT_MOBILE_WIDTH, heightDp = BREAKPOINT_MOBILE_HEIGHT, showBackground = true)
@Composable
fun HomeIdlePreview() {
    MdmTheme(dark = false) {
        MdmHomeScreen(state = MdmHomeState(allDone = true, downloading = 0, waitingInQueue = 0))
    }
}

@PreviewTest
@Preview(
    name = "Home Arabic",
    widthDp = BREAKPOINT_MOBILE_WIDTH,
    heightDp = BREAKPOINT_MOBILE_HEIGHT,
    locale = "ar",
    showBackground = true,
)
@Composable
fun HomeArabicPreview() {
    MdmTheme(dark = false) { MdmHomeScreen(state = sampleHome()) }
}

@PreviewTest
@Preview(name = "Downloads light", widthDp = BREAKPOINT_MOBILE_WIDTH, heightDp = BREAKPOINT_MOBILE_HEIGHT, showBackground = true)
@Composable
fun DownloadsLightPreview() {
    MdmTheme(dark = false) { MdmDownloadsScreen(items = sampleDownloads()) }
}

@PreviewTest
@Preview(name = "Downloads dark", widthDp = BREAKPOINT_MOBILE_WIDTH, heightDp = BREAKPOINT_MOBILE_HEIGHT, showBackground = true)
@Composable
fun DownloadsDarkPreview() {
    MdmTheme(dark = true) { MdmDownloadsScreen(items = sampleDownloads()) }
}
