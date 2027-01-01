package com.misterdownloadmanager.android

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.app.job.JobInfo
import android.app.job.JobParameters
import android.app.job.JobScheduler
import android.app.job.JobService
import android.content.BroadcastReceiver
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.os.SystemClock
import android.util.Log
import androidx.annotation.RequiresApi
import androidx.core.app.NotificationCompat
import androidx.core.app.ServiceCompat
import androidx.core.content.ContextCompat
import com.misterdownloadmanager.android.m3e.ui.MdmStrings
import org.json.JSONArray
import org.json.JSONObject

/**
 * What keeps the app running while downloads go on with it in the background, and its
 * notification ("2 downloading, 1.25 MB/sec", Stop All).
 *
 * Android 14 and later: a user-initiated data transfer job ([TransferJob]), what Android gives
 * a download the user started, with no time limit while it transfers (a data sync service gets 6
 * hours a day from Android 15). Older: a foreground service of the data sync type
 * ([TransferService]), which has no limit there.
 *
 * The app keeps this running from its first download to its last (crates/app `keep_awake`), and
 * the notifications' own thread in libmdm.so tells it how they go once a second, whether the
 * app draws or not (crates/app/src/android/notices.rs).
 */
object Transfers {
    const val CHANNEL = "downloads"

    /** Finished and failed downloads: heard (the default importance), unlike the progress. */
    const val CHANNEL_DONE = "finished"

    /** The ongoing notification's id; the downloads' own are above it ([Notices]). */
    const val ONGOING_ID = 1

    private const val JOB_ID = 1

    /** Whether the app wants it running (between its keepAwake(why) and keepAwake(null)). */
    @Volatile
    var wanted = false
        private set

    /** What the ongoing notification says, and its Stop All's label (in the app's language). */
    @Volatile
    private var line: String? = null

    @Volatile
    private var stopLabel: String? = null

    /** Whether [line] is the Scheduler's alarm's waiting line, which the app's own replaces. */
    @Volatile
    private var waits = false

    /** A running download as the notifications thread last saw it. */
    data class RunningInfo(val name: String, val percent: Int, val line: String)

    /** The persistent notification stays while the app's screen is alive. */
    @Volatile
    private var shown = false

    /** The running downloads as last told by the notifications thread. */
    @Volatile
    private var running: List<RunningInfo> = emptyList()

    private val main = Handler(Looper.getMainLooper())

    fun channels(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val manager = context.getSystemService(NotificationManager::class.java)
        manager.createNotificationChannel(
            NotificationChannel(CHANNEL, context.getString(R.string.app_name), NotificationManager.IMPORTANCE_LOW),
        )
        manager.createNotificationChannel(
            NotificationChannel(CHANNEL_DONE, context.getString(R.string.channel_done), NotificationManager.IMPORTANCE_DEFAULT),
        )
    }

    /** Shows the always-on notification (or refreshes it) while the app's screen is alive. */
    @Synchronized
    fun showPersistent(context: Context) {
        shown = true
        post(context)
        // The engine's language catalog loads just after the screen starts: refresh its words.
        for (delay in longArrayOf(1_500L, 4_000L)) main.postDelayed({ if (shown) post(context) }, delay)
    }

    /** Takes the persistent notification away: the user's Exit, or the app closing. */
    @Synchronized
    fun hide(context: Context) {
        shown = false
        running = emptyList()
        context.getSystemService(NotificationManager::class.java)?.cancel(ONGOING_ID)
    }

    /** The downloads running now, as the notifications thread tells them. */
    @Synchronized
    fun setRunning(context: Context, list: List<RunningInfo>) {
        running = list
        if (shown) post(context)
    }

    /** Downloads run: keep the app running (`why` is the app's reason, for the log). */
    @Synchronized
    fun start(context: Context, why: String) {
        if (line == null || waits) line = why
        waits = false
        wanted = true
        try {
            if (TransferService.foreground) {
                // The service the Scheduler's alarm started keeps them (#2515): Android lets no
                // transfer job start from the background, and two notifications would say one
                // thing. Its notification now says what runs, no longer what it waited for.
                post(context)
                return
            } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
                schedule(context)
            } else {
                ContextCompat.startForegroundService(context, Intent(context, TransferService::class.java))
            }
        } catch (e: Exception) {
            // Asked while Android doesn't allow it (the app not in front): the downloads go on
            // while the process does.
            Log.w("mdm", "downloads not kept running in the background", e)
        }
    }

    /** No download runs any more: the job or service ends, and its notification with it. */
    @Synchronized
    fun stop(context: Context) {
        wanted = false
        line = null
        waits = false
        stopLabel = null
        running = emptyList()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            TransferJob.finish()
            context.getSystemService(JobScheduler::class.java)?.cancel(JOB_ID)
        }
        // Android 13 and older's service, or the one the Scheduler's alarm started (any version).
        context.stopService(Intent(context, TransferService::class.java))
        if (shown) {
            post(context)
            // Stopping the service removes its foreground notification a moment later.
            main.postDelayed({ if (shown && !wanted) post(context) }, 600)
        } else {
            context.getSystemService(NotificationManager::class.java)?.cancel(ONGOING_ID)
        }
    }

    /** The Scheduler's alarm's service, before the queue starts: what it waits for. */
    @Synchronized
    fun waiting(context: Context) {
        if (wanted) return
        line = Alarms.waitingLine(context)
        waits = true
    }

    /** How the downloads go, in the ongoing notification while it shows. */
    @Synchronized
    fun status(context: Context, text: String, stop: String) {
        line = text
        waits = false
        stopLabel = stop
        if (!wanted && !shown) return
        post(context)
    }

    @RequiresApi(Build.VERSION_CODES.UPSIDE_DOWN_CAKE)
    private fun schedule(context: Context) {
        val jobs = context.getSystemService(JobScheduler::class.java) ?: return
        if (jobs.getPendingJob(JOB_ID) != null) return
        val job = JobInfo.Builder(JOB_ID, ComponentName(context, TransferJob::class.java))
            .setUserInitiated(true)
            // A transfer job must say what network it needs: any; MDM's downloads wait for one
            // themselves.
            .setRequiredNetworkType(JobInfo.NETWORK_TYPE_ANY)
            .build()
        jobs.schedule(job)
    }

    /** The ongoing notification: the persistent one while the screen is open, or the download
     * service's while downloads run. */
    @Synchronized
    fun ongoing(context: Context): Notification {
        val builder = NotificationCompat.Builder(context, CHANNEL)
            .setSmallIcon(R.drawable.ic_stat_download)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setSilent(true)
            // The downloads' own notifications are its group: one entry in the shade.
            .setGroup(Notices.GROUP)
            .setGroupSummary(true)
            .setContentIntent(Notices.openApp(context))
        val active = running
        val summary = line?.takeIf { it.isNotBlank() }
        val downloading = active.isNotEmpty() || (wanted && !waits)
        if (active.isNotEmpty()) {
            val title = notificationLabel(context, "Downloading", fallback = R.string.notif_downloading)
            builder.setContentTitle(title)
            val first = active.firstOrNull()
            val text = when {
                active.size == 1 && first != null ->
                    listOf(first.name, first.line).filter { it.isNotBlank() }.joinToString(" · ")
                first != null -> listOfNotNull(
                    summary,
                    first.name + if (first.percent >= 0) " ${first.percent}%" else "",
                ).joinToString(" · ")
                else -> summary ?: title
            }
            builder.setContentText(text)
            val big = StringBuilder()
            if (summary != null && active.size > 1) big.append(summary).append('\n')
            for (r in active.take(6)) {
                big.append(r.name)
                if (r.line.isNotBlank()) big.append(" · ").append(r.line)
                big.append('\n')
            }
            builder.setStyle(NotificationCompat.BigTextStyle().bigText(big.toString().trimEnd()))
            val known = active.map { it.percent }.filter { it >= 0 }
            if (known.size == active.size) {
                builder.setProgress(100, known.average().toInt().coerceIn(0, 100), false)
            } else {
                builder.setProgress(0, 0, true)
            }
        } else if (downloading) {
            if (shown) {
                builder.setContentTitle(notificationLabel(context, "Downloading", fallback = R.string.notif_downloading))
                builder.setProgress(0, 0, true)
            } else {
                builder.setContentTitle(context.getString(R.string.app_name))
                builder.setContentText(summary ?: context.getString(R.string.app_name))
            }
        } else if (waits && line != null) {
            builder.setContentTitle(context.getString(R.string.app_name))
            builder.setContentText(line)
        } else if (shown) {
            builder.setContentTitle(notificationLabel(context, "Inactive", fallback = R.string.notif_inactive))
        } else {
            builder.setContentTitle(context.getString(R.string.app_name))
            builder.setContentText(line ?: context.getString(R.string.app_name))
        }
        if (shown) {
            builder.addAction(0, notificationLabel(context, "Exit", fallback = R.string.notif_exit), StopReceiver.exit(context))
            builder.addAction(0, notificationLabel(context, "Start all", fallback = R.string.notif_start_all), StopReceiver.startAll(context))
            builder.addAction(0, notificationLabel(context, "Stop All", "Stop all", fallback = R.string.notif_stop_all), StopReceiver.stopAll(context))
        } else {
            stopLabel?.let { builder.addAction(0, it, StopReceiver.stopAll(context)) }
        }
        return builder.build()
    }

    @Synchronized
    private fun post(context: Context) {
        try {
            context.getSystemService(NotificationManager::class.java)?.notify(ONGOING_ID, ongoing(context))
        } catch (e: SecurityException) {
            // Notifications refused (Android 13 and later): nothing to show.
        }
    }
}

/** A notification's word in the app's language when the engine's catalog has it, else the
 * fallback resource (before the catalog loads, or outside the app's engine). */
private fun notificationLabel(context: Context, vararg sources: String, fallback: Int): String {
    val words = runCatching { MdmStrings.map }.getOrNull()
    for (source in sources) words?.get(source)?.takeIf { it.isNotBlank() }?.let { return it }
    return context.getString(fallback)
}

/**
 * Android 14 and later: the user-initiated data transfer job that keeps the app running while its
 * downloads go on ([Transfers]). It runs until the app says the downloads are over; stopped by
 * the system meanwhile (the network gone, the user stopping the app in its task manager), it asks
 * to run again while they aren't.
 */
@RequiresApi(Build.VERSION_CODES.UPSIDE_DOWN_CAKE)
class TransferJob : JobService() {
    override fun onStartJob(params: JobParameters): Boolean {
        if (!Transfers.wanted) return false
        setNotification(params, Transfers.ONGOING_ID, Transfers.ongoing(this), JOB_END_NOTIFICATION_POLICY_DETACH)
        running = this to params
        return true
    }

    override fun onStopJob(params: JobParameters): Boolean {
        running = null
        return Transfers.wanted
    }

    companion object {
        @Volatile
        private var running: Pair<TransferJob, JobParameters>? = null

        /** The downloads are over: the job ends. */
        fun finish() {
            running?.let { (job, params) -> job.jobFinished(params, false) }
            running = null
        }
    }
}

/**
 * The foreground service, of the data sync type, that keeps the app running while its downloads
 * go on ([Transfers]): on Android 13 and older for every download (Android 14 and later run
 * [TransferJob] instead), and on every version for a queue the Scheduler's alarm starts with MDM
 * closed or in the background ([Alarms], #2515): Android lets an app that may set exact alarms
 * start one from its alarm, and no transfer job. It then waits for the start, the queue's
 * downloads go on in it, and it ends with them. Android 15 and later give a data sync service 6
 * hours a day: past them it ends ([onTimeout]), and the downloads go on when MDM is opened.
 */
class TransferService : Service() {
    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val alarm = intent?.action == Alarms.ACTION_ALARM
        if (alarm) Transfers.waiting(this)
        try {
            ServiceCompat.startForeground(
                this, Transfers.ONGOING_ID, Transfers.ongoing(this),
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC else 0,
            )
            foreground = true
        } catch (e: Exception) {
            Log.w("mdm", "foreground refused", e)
            if (alarm) Alarms.dueNotice(this)
            stopSelf()
            return START_NOT_STICKY
        }
        if (alarm) Alarms.inService(this)
        return START_NOT_STICKY
    }

    /** Android 15 and later: the day's time for data sync is spent; the service must end. */
    override fun onTimeout(startId: Int, fgsType: Int) {
        Log.w("mdm", "Android ended the downloads' service (its daily time for data sync is spent)")
        foreground = false
        stopSelf()
    }

    override fun onDestroy() {
        foreground = false
        Alarms.letSleep()
        super.onDestroy()
    }

    companion object {
        /** In the foreground now: the downloads are kept by it ([Transfers.start]). */
        @Volatile
        var foreground = false
            private set
    }
}

/**
 * The notifications' Stop and Stop All, to libmdm.so, which stops the downloads at once, the app
 * in front or not (crates/app/src/android/notices.rs). Not exported: only the app's own
 * notifications reach it.
 */
class StopReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        try {
            when (intent.action) {
                ACTION_STOP_ALL -> nativeStopAll()
                ACTION_START_ALL -> nativeStartAll()
                ACTION_STOP -> intent.getLongExtra(EXTRA_ID, -1).takeIf { it >= 0 }?.let { nativeStop(it) }
                ACTION_RESUME -> intent.getLongExtra(EXTRA_ID, -1).takeIf { it >= 0 }?.let { nativeResume(it) }
                ACTION_CANCEL -> intent.getLongExtra(EXTRA_ID, -1).takeIf { it >= 0 }?.let { nativeCancel(it) }
                ACTION_EXIT -> {
                    Transfers.hide(context)
                    Platform.exitFromNotice()
                }
            }
        } catch (e: UnsatisfiedLinkError) {
            // A notification left from a process that has ended (libmdm.so isn't loaded in
            // this one): nothing runs any more, so it goes.
            context.getSystemService(NotificationManager::class.java)?.cancelAll()
        }
    }

    private external fun nativeStopAll()

    private external fun nativeStartAll()

    private external fun nativeStop(id: Long)

    private external fun nativeResume(id: Long)

    private external fun nativeCancel(id: Long)

    companion object {
        private const val ACTION_STOP_ALL = "com.misterdownloadmanager.android.STOP_ALL"
        private const val ACTION_START_ALL = "com.misterdownloadmanager.android.START_ALL"
        private const val ACTION_EXIT = "com.misterdownloadmanager.android.EXIT"
        private const val ACTION_STOP = "com.misterdownloadmanager.android.STOP"
        private const val ACTION_RESUME = "com.misterdownloadmanager.android.RESUME"
        private const val ACTION_CANCEL = "com.misterdownloadmanager.android.CANCEL"
        private const val EXTRA_ID = "id"

        fun stopAll(context: Context): PendingIntent = PendingIntent.getBroadcast(
            context, 0,
            Intent(context, StopReceiver::class.java).setAction(ACTION_STOP_ALL),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        fun startAll(context: Context): PendingIntent = PendingIntent.getBroadcast(
            context, 1,
            Intent(context, StopReceiver::class.java).setAction(ACTION_START_ALL),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        fun exit(context: Context): PendingIntent = PendingIntent.getBroadcast(
            context, 2,
            Intent(context, StopReceiver::class.java).setAction(ACTION_EXIT),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        fun stop(context: Context, id: Long, code: Int): PendingIntent = PendingIntent.getBroadcast(
            context, code,
            Intent(context, StopReceiver::class.java).setAction(ACTION_STOP).putExtra(EXTRA_ID, id),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        fun cancel(context: Context, id: Long, code: Int): PendingIntent = PendingIntent.getBroadcast(
            context, code + 500_000,
            Intent(context, StopReceiver::class.java).setAction(ACTION_CANCEL).putExtra(EXTRA_ID, id),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        fun resume(context: Context, id: Long, code: Int): PendingIntent = PendingIntent.getBroadcast(
            context, code,
            Intent(context, StopReceiver::class.java).setAction(ACTION_RESUME).putExtra(EXTRA_ID, id),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
    }
}

/**
 * Each download's own notification (`Platform.call("downloads")`, from libmdm.so's notifications
 * thread): one per running download (its name, a progress bar, its figures, Stop; a tap opens the
 * app), and a "Download complete" one with Open for each that completes. A download that stops
 * loses its notification.
 */
object Notices {
    /** Notification ids: the downloads' ids above the ongoing one's. */
    private const val BASE = 1000

    /**
     * A finished, failed or damaged download's own id, apart from its running one: Android drops
     * an app's notification *updates* past about five a second ("Shedding" in logcat), and with
     * several downloads running their progress alone reaches that, so a "Download complete" posted
     * as an update of the running notification could be lost (a queue's file finished with no
     * notice). A new notification isn't shed.
     */
    private const val END_BASE = 2_000_000

    /** A running download's progress is posted again at most this often (the same limit). */
    private const val PROGRESS_EVERY_MS = 1_500L

    private fun runId(download: Long) = BASE + (download % 1_000_000).toInt()

    private fun endId(download: Long) = END_BASE + (download % 1_000_000).toInt()

    const val GROUP = "com.misterdownloadmanager.android.DOWNLOADS"

    /**
     * Several downloads completed at once (a batch, a queue): their notifications are a group
     * under one that names how many, and only that one is heard (#2481). Android mutes an app
     * that sounds several times in a row, so they used to come silent.
     */
    private const val GROUP_DONE = "com.misterdownloadmanager.android.DONE"
    private const val DONE_SUMMARY_ID = END_BASE - 1

    /** The running downloads shown now, to take away those that stop. */
    private val shown = mutableSetOf<Int>()

    /** When each running download's notification was last posted. */
    private val posted = mutableMapOf<Int, Long>()

    fun openApp(context: Context): PendingIntent = PendingIntent.getActivity(
        context, 0,
        Intent(context, M3eActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP),
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
    )

    /**
     * The running downloads' notifications and the ongoing one taken away: as the app's process
     * ends, and at a start for those an ended process left (they are ongoing: on Android 13 and
     * older they can't be swiped away, and a new process knows nothing of them). The completed
     * downloads' notifications stay.
     */
    @Synchronized
    fun clearRunning(context: Context) {
        Transfers.hide(context)
        val manager = context.getSystemService(NotificationManager::class.java) ?: return
        try {
            for (n in manager.activeNotifications) {
                if (n.id >= BASE && (n.notification.flags and Notification.FLAG_ONGOING_EVENT) != 0) {
                    manager.cancel(n.id)
                }
            }
        } catch (e: Exception) {
            Log.w("mdm", "the downloads' notifications", e)
        }
        shown.clear()
        posted.clear()
    }

    @Synchronized
    fun update(context: Context, json: String) {
        val words = JSONObject(json)
        val manager = context.getSystemService(NotificationManager::class.java) ?: return
        val open = openApp(context)
        // Downloads taken off the list: their notifications go.
        words.optJSONArray("gone")?.let { gone ->
            for (i in 0 until gone.length()) {
                manager.cancel(runId(gone.getLong(i)))
                manager.cancel(endId(gone.getLong(i)))
            }
        }
        // A finished archive found damaged: its "complete" says so instead.
        words.optJSONArray("damaged")?.let { damaged ->
            for (i in 0 until damaged.length()) {
                val d = damaged.getJSONObject(i)
                val run = runId(d.getLong("id"))
                // No longer a running one: the next update mustn't take it away as one.
                shown.remove(run)
                posted.remove(run)
                manager.cancel(run)
                manager.notify(
                    endId(d.getLong("id")),
                    NotificationCompat.Builder(context, Transfers.CHANNEL_DONE)
                        .setSmallIcon(R.drawable.ic_stat_download)
                        .setContentTitle(words.getString("damaged_title"))
                        .setContentText(d.getString("name"))
                        .setAutoCancel(true)
                        .setContentIntent(open)
                        .build(),
                )
            }
        }
        val running = words.optJSONArray("running") ?: JSONArray()
        val now = mutableSetOf<Int>()
        val infos = ArrayList<Transfers.RunningInfo>()
        for (i in 0 until running.length()) {
            val d = running.getJSONObject(i)
            val download = d.getLong("id")
            val id = runId(download)
            now += id
            val percent = if (d.isNull("percent")) -1 else d.getInt("percent")
            val line = d.getString("line")
            infos += Transfers.RunningInfo(d.getString("name"), percent, line)
            val at = SystemClock.elapsedRealtime()
            val last = posted[id]
            if (id in shown && last != null && at - last < PROGRESS_EVERY_MS) continue
            posted[id] = at
            val pause = words.optString("stop").ifEmpty { notificationLabel(context, "Pause", fallback = R.string.notif_pause) }
            val stop = notificationLabel(context, "Stop download", "Stop", fallback = R.string.notif_stop)
            val builder = NotificationCompat.Builder(context, Transfers.CHANNEL)
                .setSmallIcon(R.drawable.ic_stat_download)
                .setContentTitle(d.getString("name"))
                .setContentText(line)
                .setOngoing(true)
                .setOnlyAlertOnce(true)
                .setSilent(true)
                .setGroup(GROUP)
                .setContentIntent(open)
                .setProgress(100, percent.coerceAtLeast(0), percent < 0)
                .addAction(0, pause, StopReceiver.stop(context, download, id))
                .addAction(0, stop, StopReceiver.cancel(context, download, id))
            manager.notify(id, builder.build())
        }
        Transfers.setRunning(context, infos)
        for (gone in shown - now) {
            manager.cancel(gone)
            posted.remove(gone)
        }
        shown.clear()
        shown += now
        val done = words.getJSONArray("done")
        val many = done.length() > 1
        for (i in 0 until done.length()) {
            val d = done.getJSONObject(i)
            val id = endId(d.getLong("id"))
            manager.cancel(runId(d.getLong("id")))
            val builder = NotificationCompat.Builder(context, Transfers.CHANNEL_DONE)
                .setSmallIcon(R.drawable.ic_stat_download)
                .setContentTitle(words.getString("complete"))
                .setContentText(d.getString("name"))
                .setSubText(d.getString("line"))
                .setAutoCancel(true)
                .setContentIntent(open)
            if (many) {
                builder.setGroup(GROUP_DONE).setGroupAlertBehavior(NotificationCompat.GROUP_ALERT_SUMMARY)
            }
            Opener.viewIntent(context, d.getString("path"))?.let { view ->
                builder.addAction(
                    0, words.getString("open"),
                    PendingIntent.getActivity(
                        context, id, view,
                        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
                    ),
                )
            }
            manager.notify(id, builder.build())
        }
        if (many) {
            val names = NotificationCompat.InboxStyle()
            for (i in 0 until done.length()) names.addLine(done.getJSONObject(i).getString("name"))
            manager.notify(
                DONE_SUMMARY_ID,
                NotificationCompat.Builder(context, Transfers.CHANNEL_DONE)
                    .setSmallIcon(R.drawable.ic_stat_download)
                    .setContentTitle(words.getString("complete_many"))
                    .setStyle(names)
                    .setGroup(GROUP_DONE)
                    .setGroupSummary(true)
                    .setGroupAlertBehavior(NotificationCompat.GROUP_ALERT_SUMMARY)
                    .setAutoCancel(true)
                    .setContentIntent(open)
                    .build(),
            )
        }
        // Failed: said, heard; a tap opens the app (Retry is on its row).
        words.optJSONArray("failed")?.let { failed ->
            for (i in 0 until failed.length()) {
                val d = failed.getJSONObject(i)
                val id = endId(d.getLong("id"))
                manager.cancel(runId(d.getLong("id")))
                manager.notify(
                    id,
                    NotificationCompat.Builder(context, Transfers.CHANNEL_DONE)
                        .setSmallIcon(R.drawable.ic_stat_download)
                        .setContentTitle(words.getString("failed_title"))
                        .setContentText(d.getString("name"))
                        .setSubText(words.getString("retry_hint"))
                        .setAutoCancel(true)
                        .setContentIntent(open)
                        .build(),
                )
            }
        }
        // Paused: the same notification stays, quiet, with Resume.
        words.optJSONArray("paused")?.let { paused ->
            for (i in 0 until paused.length()) {
                val d = paused.getJSONObject(i)
                val download = d.getLong("id")
                val id = runId(download)
                val percent = if (d.isNull("percent")) -1 else d.getInt("percent")
                val builder = NotificationCompat.Builder(context, Transfers.CHANNEL)
                    .setSmallIcon(R.drawable.ic_stat_download)
                    .setContentTitle(d.getString("name"))
                    .setContentText(listOf(words.getString("paused_title"), d.getString("line")).filter { it.isNotEmpty() }.joinToString("  ·  "))
                    .setSilent(true)
                    .setGroup(GROUP)
                    .setContentIntent(open)
                    .addAction(0, words.getString("resume"), StopReceiver.resume(context, download, id))
                if (percent >= 0) builder.setProgress(100, percent, false)
                manager.notify(id, builder.build())
            }
        }
    }
}
