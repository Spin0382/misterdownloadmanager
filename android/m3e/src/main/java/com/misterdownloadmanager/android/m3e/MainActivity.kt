package com.misterdownloadmanager.android.m3e

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import com.misterdownloadmanager.android.m3e.theme.MdmTheme
import com.misterdownloadmanager.android.m3e.ui.MdmDownload
import com.misterdownloadmanager.android.m3e.ui.MdmDownloadStatus
import com.misterdownloadmanager.android.m3e.ui.MdmDownloadsScreen
import com.misterdownloadmanager.android.m3e.ui.MdmHomeScreen
import com.misterdownloadmanager.android.m3e.ui.MdmHomeState
import com.misterdownloadmanager.android.m3e.ui.MdmTab

/** The M3E prototype on a phone: the Home dashboard and the Downloads list with sample data. */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MdmTheme(dark = isSystemInDarkTheme()) {
                MdmApp()
            }
        }
    }
}

@Composable
private fun MdmApp() {
    var tab by rememberSaveable { mutableStateOf(MdmTab.Home) }
    when (tab) {
        MdmTab.Home -> MdmHomeScreen(state = MdmHomeState(), onTab = { tab = it })
        MdmTab.Downloads ->
            MdmDownloadsScreen(
                items = sampleDownloads(),
                onTab = { tab = it },
                onItemClick = {},
                onItemAction = {},
            )
        else ->
            MdmHomeScreen(
                state = MdmHomeState(allDone = true, downloading = 0, waitingInQueue = 0),
                onTab = { tab = it },
            )
    }
}

/** The prototype's sample rows: one of each state the list can show. */
fun sampleDownloads(): List<MdmDownload> =
    listOf(
        MdmDownload(
            id = 1,
            name = "sintel-4k.mp4",
            status = MdmDownloadStatus.Active,
            detail = "Video · 4.2 MB/s · 62% · 3 min left",
            progress = 0.62f,
            icon = R.drawable.glyph_video,
        ),
        MdmDownload(
            id = 2,
            name = "ubuntu-24.04.2-desktop-amd64.iso",
            status = MdmDownloadStatus.Queued,
            detail = "Disk image · waiting in Main queue",
        ),
        MdmDownload(
            id = 3,
            name = "debian-12.5.0-amd64-netinst.iso",
            status = MdmDownloadStatus.Done,
            detail = "Disk image · Finished · 642 MB",
        ),
        MdmDownload(
            id = 4,
            name = "project-archive.tar.gz",
            status = MdmDownloadStatus.Failed,
            detail = "Failed · not enough free space",
            icon = R.drawable.glyph_warn,
        ),
    )

/** The Home dashboard's sample figures. */
fun sampleHome(): MdmHomeState = MdmHomeState()
