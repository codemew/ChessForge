package com.chessforge.update

import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageInfo
import android.content.pm.PackageInstaller
import android.content.pm.PackageInstaller.SessionParams
import android.content.pm.PackageManager
import android.content.pm.Signature
import android.os.Build
import androidx.core.content.IntentCompat
import androidx.core.content.pm.PackageInfoCompat
import java.io.File
import java.io.IOException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** How Android answered an installation. A success is never heard of, since it ends the app. */
sealed interface InstallAnswer {
    /** Android wants the player to confirm, on the screen that [screen] opens. */
    data class Confirm(val screen: Intent) : InstallAnswer

    data object Declined : InstallAnswer

    data object Failed : InstallAnswer
}

/** Replaces the app with a newer version of itself. */
interface Installer {
    /** Whether Android may allow an update without asking. Older versions always ask. */
    val isQuiet: Boolean

    /** Whether the player lets this app install anything at all. Without that, Android asks every time. */
    val isAllowed: Boolean

    /** What speaks against installing this file, or null. */
    suspend fun check(file: File, installed: Version): UpdateProblem?

    /** Hands the file to Android. If all goes well, the app is stopped and replaced. */
    @Throws(IOException::class)
    suspend fun install(file: File)
}

class AndroidInstaller(private val context: Context) : Installer {
    private val packages get() = context.packageManager

    override val isQuiet = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S

    override val isAllowed get() = packages.canRequestPackageInstalls()

    /** Android checks all of this again. Asking first makes it possible to say what is wrong. */
    override suspend fun check(file: File, installed: Version): UpdateProblem? = withContext(Dispatchers.IO) {
        val flag = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) PackageManager.GET_SIGNING_CERTIFICATES else signatures
        val offered = packages.getPackageArchiveInfo(file.path, flag)
        val present = packages.getPackageInfo(context.packageName, flag)
        val offeredKeys = offered?.keys().orEmpty()
        when {
            offered == null || offered.packageName != present.packageName -> UpdateProblem.DAMAGED
            PackageInfoCompat.getLongVersionCode(offered) <= PackageInfoCompat.getLongVersionCode(present) -> UpdateProblem.DAMAGED
            // Some devices do not read the keys of a file. Then Android's own check has to do.
            offeredKeys.isNotEmpty() && offeredKeys.none { it in present.keys() } -> UpdateProblem.OTHER_KEY
            else -> null
        }
    }

    @Suppress("DEPRECATION") // All there is before Android 9.
    private val signatures = PackageManager.GET_SIGNATURES

    @Suppress("DEPRECATION")
    private fun PackageInfo.keys(): Set<Signature> = when {
        Build.VERSION.SDK_INT < Build.VERSION_CODES.P -> signatures.orEmpty().toSet()
        else -> signingInfo?.run { if (hasMultipleSigners()) apkContentsSigners else signingCertificateHistory }.orEmpty().toSet()
    }

    override suspend fun install(file: File) = withContext(Dispatchers.IO) {
        val installer = packages.packageInstaller
        // Left over from an attempt that was cut off.
        for (session in installer.mySessions) runCatching { installer.abandonSession(session.sessionId) }
        val params = SessionParams(SessionParams.MODE_FULL_INSTALL).apply {
            setAppPackageName(context.packageName)
            setSize(file.length())
            if (isQuiet) setRequireUserAction(SessionParams.USER_ACTION_NOT_REQUIRED)
        }
        installer.openSession(installer.createSession(params)).use { session ->
            session.openWrite("app.apk", 0, file.length()).use { output ->
                file.inputStream().use { it.copyTo(output, 256 * 1024) }
                session.fsync(output)
            }
            val answer = Intent(context, InstallReceiver::class.java)
            // Android fills in its answer, which needs a changeable intent. It can only reach our own receiver.
            val flags = PendingIntent.FLAG_UPDATE_CURRENT or if (isQuiet) PendingIntent.FLAG_MUTABLE else 0
            session.commit(PendingIntent.getBroadcast(context, 0, answer, flags).intentSender)
        }
    }
}

/** Hears from Android how the installation goes. */
class InstallReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val updater = (context.applicationContext as? UpdaterOwner)?.updater ?: return
        when (intent.getIntExtra(PackageInstaller.EXTRA_STATUS, PackageInstaller.STATUS_FAILURE)) {
            PackageInstaller.STATUS_SUCCESS -> Unit
            PackageInstaller.STATUS_PENDING_USER_ACTION -> {
                val screen = IntentCompat.getParcelableExtra(intent, Intent.EXTRA_INTENT, Intent::class.java)
                updater.onAnswer(if (screen == null) InstallAnswer.Failed else InstallAnswer.Confirm(screen))
            }
            PackageInstaller.STATUS_FAILURE_ABORTED -> updater.onAnswer(InstallAnswer.Declined)
            else -> updater.onAnswer(InstallAnswer.Failed)
        }
    }
}

/** Implemented by the application, so that Android can reach its [updater]. Null where the app does not update itself. */
interface UpdaterOwner {
    val updater: Updater?
}
