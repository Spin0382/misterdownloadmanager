package com.misterdownloadmanager.android.m3e

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.android.tools.screenshot.PreviewTest
import com.misterdownloadmanager.android.m3e.theme.MdmTheme
import com.misterdownloadmanager.android.m3e.theme.MdmThemeMode
import com.misterdownloadmanager.android.m3e.ui.MdmDownload
import com.misterdownloadmanager.android.m3e.ui.MdmDownloadStatus
import com.misterdownloadmanager.android.m3e.ui.MdmDownloadsScreen
import com.misterdownloadmanager.android.m3e.ui.MdmHomeScreen
import com.misterdownloadmanager.android.m3e.ui.MdmHomeState
import com.misterdownloadmanager.android.m3e.ui.MdmQueue
import com.misterdownloadmanager.android.m3e.ui.MdmQueuesScreen
import com.misterdownloadmanager.android.m3e.ui.MdmSettingsScreen
import com.misterdownloadmanager.android.m3e.ui.MdmSettingsSection

private const val BREAKPOINT_MOBILE_WIDTH = 360
private const val BREAKPOINT_MOBILE_HEIGHT = 800

private fun sampleHome(): MdmHomeState = MdmHomeState()

private fun sampleDownloads(): List<MdmDownload> =
    listOf(
        MdmDownload(
            id = 1,
            name = "sintel-4k.mp4",
            status = MdmDownloadStatus.Active,
            detail = "4.2 MB/s, 3 min left",
            progress = 0.62f,
            kind = "video",
        ),
        MdmDownload(
            id = 2,
            name = "ubuntu-24.04.2-desktop-amd64.iso",
            status = MdmDownloadStatus.Queued,
            detail = "Waiting in queue",
        ),
        MdmDownload(
            id = 3,
            name = "debian-12.5.0-amd64-netinst.iso",
            status = MdmDownloadStatus.Done,
            detail = "642 MB",
        ),
        MdmDownload(
            id = 4,
            name = "project-archive.tar.gz",
            status = MdmDownloadStatus.Failed,
            detail = "Not enough free space",
        ),
    )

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
        MdmHomeScreen(state = MdmHomeState(allDone = true, waitingInQueue = 0))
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

@PreviewTest
@Preview(name = "Queues light", widthDp = BREAKPOINT_MOBILE_WIDTH, heightDp = BREAKPOINT_MOBILE_HEIGHT, showBackground = true)
@Composable
fun QueuesLightPreview() {
    MdmTheme(dark = false) {
        MdmQueuesScreen(
            queues =
                listOf(
                    MdmQueue("Main", running = true, count = 3),
                    MdmQueue("Music", running = false, count = 2),
                )
        )
    }
}

@PreviewTest
@Preview(name = "Downloads empty", widthDp = BREAKPOINT_MOBILE_WIDTH, heightDp = BREAKPOINT_MOBILE_HEIGHT, showBackground = true)
@Composable
fun DownloadsEmptyPreview() {
    MdmTheme(dark = false) { MdmDownloadsScreen(items = emptyList()) }
}

@PreviewTest
@Preview(name = "Queues empty", widthDp = BREAKPOINT_MOBILE_WIDTH, heightDp = BREAKPOINT_MOBILE_HEIGHT, showBackground = true)
@Composable
fun QueuesEmptyPreview() {
    MdmTheme(dark = false) { MdmQueuesScreen(queues = emptyList()) }
}

@PreviewTest
@Preview(name = "Settings appearance", widthDp = BREAKPOINT_MOBILE_WIDTH, heightDp = BREAKPOINT_MOBILE_HEIGHT, showBackground = true)
@Composable
fun SettingsAppearancePreview() {
    MdmTheme(dark = true, amoled = true) {
        MdmSettingsScreen(
            startSection = MdmSettingsSection.Appearance,
            amoled = true,
            themeMode = MdmThemeMode.Dark,
        )
    }
}

@PreviewTest
@Preview(name = "Settings light", widthDp = BREAKPOINT_MOBILE_WIDTH, heightDp = BREAKPOINT_MOBILE_HEIGHT, showBackground = true)
@Composable
fun SettingsLightPreview() {
    MdmTheme(dark = false) { MdmSettingsScreen() }
}

@PreviewTest
@Preview(name = "Settings dark", widthDp = BREAKPOINT_MOBILE_WIDTH, heightDp = BREAKPOINT_MOBILE_HEIGHT, showBackground = true)
@Composable
fun SettingsDarkPreview() {
    MdmTheme(dark = true) { MdmSettingsScreen() }
}

@PreviewTest
@Preview(name = "Settings downloads", widthDp = BREAKPOINT_MOBILE_WIDTH, heightDp = BREAKPOINT_MOBILE_HEIGHT, showBackground = true)
@Composable
fun SettingsDownloadsPreview() {
    MdmTheme(dark = false) {
        MdmSettingsScreen(startSection = MdmSettingsSection.Downloads)
    }
}
