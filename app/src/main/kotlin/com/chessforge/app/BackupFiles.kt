package com.chessforge.app

import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.text.format.DateUtils
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts.CreateDocument
import androidx.activity.result.contract.ActivityResultContracts.OpenDocument
import androidx.annotation.StringRes
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.stringResource
import com.chessforge.data.BackupContents
import com.chessforge.data.BackupException
import com.chessforge.data.Backups
import com.chessforge.data.MergeResult
import java.io.IOException
import java.time.LocalDate
import kotlinx.coroutines.launch

/** Asks where to put the file, then writes everything into it. */
@Composable
internal fun rememberSaveEverything(activity: Activity, container: AppContainer): () -> Unit {
    val launcher = rememberLauncherForActivityResult(CreateDocument("application/zip")) { destination ->
        // Outlives this screen, so that leaving it cannot cut the file short.
        if (destination != null) container.scope.launch {
            activity.say(
                try {
                    // "wt" also shortens a longer file that is being replaced.
                    val stream = activity.contentResolver.openOutputStream(destination, "wt") ?: throw IOException("$destination")
                    activity.getString(R.string.backup_done, stream.use { container.backups.save(it) }.inWords(activity))
                } catch (_: IOException) {
                    activity.getString(R.string.export_failed)
                } catch (_: SecurityException) {
                    activity.getString(R.string.export_failed)
                },
            )
        }
    }
    return { launch(activity, R.string.export_failed) { launcher.launch(activity.getString(R.string.backup_file_name, "${LocalDate.now()}")) } }
}

/** Asks for a file, says what is in it, and puts it in the place of everything there is once that has been confirmed. */
@Composable
internal fun rememberRestore(activity: Activity, container: AppContainer): () -> Unit {
    var opened by remember { mutableStateOf<Backups.Opened?>(null) }
    val launcher = rememberLauncherForActivityResult(OpenDocument()) { source ->
        if (source != null) container.scope.launch { open(activity, container, source)?.let { backup -> activity.runOnUiThread { opened = backup } } }
    }
    opened?.let { backup ->
        val keep = {
            opened = null
            backup.close()
        }
        AlertDialog(
            onDismissRequest = keep,
            title = { Text(stringResource(R.string.restore_title)) },
            text = {
                val made = DateUtils.formatDateTime(activity, backup.contents.madeAtMillis, DateUtils.FORMAT_SHOW_DATE or DateUtils.FORMAT_SHOW_YEAR)
                Text(stringResource(R.string.restore_detail, made, backup.contents.inWords(activity)))
            },
            confirmButton = {
                TextButton({
                    opened = null
                    container.scope.launch { add(activity, container, backup) }
                }) { Text(stringResource(R.string.restore_add)) }
            },
            dismissButton = {
                TextButton(keep) { Text(stringResource(R.string.restore_cancel)) }
                TextButton({
                    opened = null
                    container.scope.launch { restore(activity, container, backup) }
                }) { Text(stringResource(R.string.restore_confirm)) }
            },
        )
    }
    // Some file managers do not know what a ZIP is.
    return { launch(activity, R.string.import_failed) { launcher.launch(arrayOf("application/zip", "application/octet-stream", "*/*")) } }
}

private suspend fun open(activity: Activity, container: AppContainer, source: Uri): Backups.Opened? {
    val problem = try {
        val stream = activity.contentResolver.openInputStream(source) ?: throw IOException("$source")
        return stream.use { container.backups.open(it) }
    } catch (problem: BackupException) {
        if (problem.problem == BackupException.Problem.NEWER) R.string.restore_newer else R.string.restore_unreadable
    } catch (_: IOException) {
        R.string.restore_unreadable
    } catch (_: SecurityException) {
        R.string.restore_unreadable
    }
    activity.say(activity.getString(problem))
    return null
}

/** Adds what is in the backup to what is here. */
private suspend fun add(activity: Activity, container: AppContainer, backup: Backups.Opened) {
    val added = try {
        backup.use { it.merge() }
    } catch (_: IOException) {
        return activity.say(activity.getString(R.string.restore_failed))
    }
    container.reviews.refresh()
    activity.say(added.inWords(activity))
}

/** What is new on this device. */
internal fun MergeResult.inWords(activity: Activity): String = activity.resources.run {
    if (isNothing) return getString(R.string.restore_nothing)
    getString(
        R.string.restore_added,
        getQuantityString(R.plurals.backup_games, games, games), getQuantityString(R.plurals.restore_positions, positions, positions), getQuantityString(R.plurals.backup_entries, entries, entries),
    )
}

private suspend fun restore(activity: Activity, container: AppContainer, backup: Backups.Opened) {
    try {
        backup.use { it.restore() }
    } catch (_: IOException) {
        return activity.say(activity.getString(R.string.restore_failed))
    }
    // The backup may be from a version that read games differently.
    container.reviews.refresh()
    activity.say(activity.getString(R.string.restore_done))
    // Pages that are still open show games that are gone, and would write them back.
    activity.runOnUiThread {
        activity.startActivity(Intent(activity, activity.javaClass).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK))
        activity.finish()
    }
}

private fun BackupContents.inWords(activity: Activity): String = activity.resources.run {
    getString(
        R.string.backup_contents,
        getQuantityString(R.plurals.backup_games, games, games), getQuantityString(R.plurals.backup_lessons, lessons, lessons), getQuantityString(R.plurals.backup_entries, entries, entries),
    )
}

private fun Activity.say(message: String) = runOnUiThread { Toast.makeText(this, message, Toast.LENGTH_LONG).show() }

private fun launch(activity: Activity, @StringRes problem: Int, start: () -> Unit) = try {
    start()
} catch (_: ActivityNotFoundException) {
    activity.say(activity.getString(problem))
}
