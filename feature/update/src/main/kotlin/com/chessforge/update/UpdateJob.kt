package com.chessforge.update

import android.app.job.JobInfo
import android.app.job.JobParameters
import android.app.job.JobScheduler
import android.app.job.JobService
import android.content.ComponentName
import android.content.Context
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.minutes
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancelChildren
import kotlinx.coroutines.launch

/** Lets Android wake the app for its updates while nobody is using it. */
class UpdateJob : JobService() {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    override fun onStartJob(parameters: JobParameters): Boolean {
        val updater = (application as? UpdaterOwner)?.updater ?: return false
        scope.launch {
            if (parameters.jobId == CHECK) updater.checkQuietly() else updater.installIfUnused()
            jobFinished(parameters, false)
        }
        return true
    }

    /** What was downloaded so far is kept for the next attempt. */
    override fun onStopJob(parameters: JobParameters): Boolean {
        scope.coroutineContext.cancelChildren()
        return true
    }

    companion object {
        private const val CHECK = 1
        private const val INSTALL = 2

        /** Looks once a day, or no longer. */
        fun checkDaily(context: Context, isWanted: Boolean, onMobileData: Boolean) {
            val scheduler = context.getSystemService(JobScheduler::class.java)
            if (!isWanted) return scheduler.cancel(CHECK)
            val job = JobInfo.Builder(CHECK, ComponentName(context, UpdateJob::class.java))
                .setPeriodic(24.hours.inWholeMilliseconds)
                .setRequiredNetworkType(if (onMobileData) JobInfo.NETWORK_TYPE_ANY else JobInfo.NETWORK_TYPE_UNMETERED)
                .setRequiresBatteryNotLow(true)
                .setPersisted(true)
                .build()
            // Scheduling the same again would start the day anew, each time the app is opened.
            @Suppress("DEPRECATION") // Its successor cannot say "unmetered".
            if (scheduler.getPendingJob(CHECK)?.networkType != job.networkType) scheduler.schedule(job)
        }

        /** Not at once: someone who only answers a message should find their game as they left it. */
        fun installLater(context: Context, isWanted: Boolean) {
            val scheduler = context.getSystemService(JobScheduler::class.java)
            if (!isWanted) return scheduler.cancel(INSTALL)
            val job = JobInfo.Builder(INSTALL, ComponentName(context, UpdateJob::class.java))
                .setMinimumLatency(10.minutes.inWholeMilliseconds)
                .build()
            scheduler.schedule(job)
        }
    }
}
