package com.chessforge.app

import android.content.Context
import android.content.Intent
import android.net.ConnectivityManager
import android.os.Build
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.ProcessLifecycleOwner
import com.chessforge.data.Settings
import com.chessforge.update.AndroidInstaller
import com.chessforge.update.GitHubReleases
import com.chessforge.update.Installer
import com.chessforge.update.ReleaseFeed
import com.chessforge.update.Surroundings
import com.chessforge.update.UpdateJob
import com.chessforge.update.Updater
import com.chessforge.update.Version
import java.io.File
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.Flow

/** Where this copy of the app gets its updates, and how it installs them. */
class Updates(private val feed: ReleaseFeed, private val installer: Installer, private val installed: Version) {

    fun updater(context: Context, settings: Flow<Settings>, scope: CoroutineScope, clock: () -> Long) =
        Updater(feed, installer, File(context.noBackupFilesDir, "update"), installed, settings, Device(context), scope, clock)

    private class Device(private val context: Context) : Surroundings {
        override val isInUse get() = ProcessLifecycleOwner.get().lifecycle.currentState.isAtLeast(Lifecycle.State.STARTED)
        override val isMetered get() = context.getSystemService(ConnectivityManager::class.java).isActiveNetworkMetered
        override fun show(screen: Intent) = context.startActivity(screen.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        override fun installLater(isWanted: Boolean) = UpdateJob.installLater(context, isWanted)
    }

    companion object {
        private const val REPOSITORY = "codemew/ChessForge"

        /** Null for a build made on a developer's computer, which Android could not replace with a published one. */
        fun fromGitHub(context: Context): Updates? {
            val installed = Version.parse(BuildConfig.VERSION_NAME)
            if (BuildConfig.DEBUG || installed == null) return null
            return Updates(GitHubReleases(REPOSITORY, Build.SUPPORTED_ABIS.toList()), AndroidInstaller(context), installed)
        }
    }
}
