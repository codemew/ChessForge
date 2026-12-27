package com.chessforge.remind

import android.app.job.JobParameters
import android.app.job.JobService
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancelChildren
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** Lets Android wake the app for a reminder. */
class ReminderJob : JobService() {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    override fun onStartJob(parameters: JobParameters): Boolean {
        val reminders = (application as? ReminderOwner)?.reminders ?: return false
        scope.launch {
            // To plan the next one ends this one, as far as Android is concerned. It has to be finished all the same.
            withContext(NonCancellable) { reminders.remind() }
            jobFinished(parameters, false)
        }
        return true
    }

    override fun onStopJob(parameters: JobParameters): Boolean {
        scope.coroutineContext.cancelChildren()
        return true
    }
}
