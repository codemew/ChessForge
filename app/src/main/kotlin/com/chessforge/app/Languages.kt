package com.chessforge.app

import android.app.Application
import android.app.LocaleManager
import android.content.res.Configuration
import android.content.res.Resources
import android.os.Build
import android.os.LocaleList
import androidx.annotation.RequiresApi
import java.util.Locale

/**
 * The app speaks English for now, on every phone. Without this a phone in another language would put its own digits and dates into
 * English sentences. Bengali, and what it takes to choose a language, waits in `paused/bengali`.
 *
 * From Android 13 on Android sees to it once it has been told. Before that the application and its pages do so themselves.
 */
internal object Languages {
    private const val ENGLISH = "en"

    /** Tells Android, which then opens the pages anew. Also for those who had chosen Bengali, as Android still knows that. */
    fun tell(application: Application) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return
        val manager = application.getSystemService(LocaleManager::class.java)
        tell(manager, manager.systemLocales)
    }

    @RequiresApi(Build.VERSION_CODES.TIRAMISU)
    internal fun tell(manager: LocaleManager, device: LocaleList) {
        val wanted = english(device) ?: LocaleList.getEmptyLocaleList()
        if (manager.applicationLocales != wanted) manager.applicationLocales = wanted
    }

    /** What a context needs so that all of it is in English, or null if Android or the device sees to that. */
    fun wanted(): Configuration? {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) return null
        val locales = english(Resources.getSystem().configuration.locales) ?: return null
        LocaleList.setDefault(locales)
        // Only the language is meant. Everything else has to follow the device, such as the size when it is unfolded.
        return Configuration().apply {
            setLocales(locales)
            fontScale = 0f
        }
    }

    /** Gives the [application] itself, which writes the notifications, the same language. Android forgets it when the device changes. */
    fun apply(application: Application) {
        val wanted = wanted() ?: return
        val resources = application.resources
        val now = Configuration(resources.configuration).apply { setLocales(wanted.locales) }
        // There is no other way for an application that is already running.
        @Suppress("DEPRECATION")
        resources.updateConfiguration(now, resources.displayMetrics)
    }

    /** The English that is second or third on the [device], or British English. Null if the device speaks English anyway. */
    internal fun english(device: LocaleList): LocaleList? {
        if (device.isEmpty || device[0].language == ENGLISH) return null
        return LocaleList(List(device.size(), device::get).firstOrNull { it.language == ENGLISH } ?: Locale.UK)
    }
}
