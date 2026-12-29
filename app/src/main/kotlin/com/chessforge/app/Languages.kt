package com.chessforge.app

import android.app.Activity
import android.app.Application
import android.app.LocaleManager
import android.content.Context
import android.content.res.Configuration
import android.content.res.Resources
import android.os.Build
import android.os.LocaleList
import androidx.annotation.VisibleForTesting
import androidx.core.content.edit
import com.chessforge.data.AppLanguage
import java.util.Locale

/**
 * Which language the app speaks.
 *
 * From Android 13 on, Android keeps the choice, and offers it in its own settings as well. Before that the app keeps it, and gives
 * its application and its pages the texts of that language itself.
 */
internal object Languages {
    @VisibleForTesting
    var areKeptByAndroid = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU

    /** The language that the texts of [context] are in. */
    fun of(context: Context): String = context.resources.configuration.locales[0].language

    fun chosen(context: Context): AppLanguage {
        val tag = if (areKeptByAndroid && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            context.getSystemService(LocaleManager::class.java).applicationLocales.takeUnless { it.isEmpty }?.get(0)?.language
        } else {
            store(context).getString(CHOICE, null)
        }
        return AppLanguage.entries.firstOrNull { it.tag == tag } ?: AppLanguage.SYSTEM
    }

    /** Opens [activity] anew in the [language]. */
    fun choose(activity: Activity, language: AppLanguage) {
        if (language == chosen(activity)) return
        if (areKeptByAndroid && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val manager = activity.getSystemService(LocaleManager::class.java)
            manager.applicationLocales = language.tag?.let { LocaleList(locale(it, manager.systemLocales)) } ?: LocaleList.getEmptyLocaleList()
        } else {
            store(activity).edit { putString(CHOICE, language.tag) }
            apply(activity.application)
            activity.recreate()
        }
    }

    /** What a context needs so that its texts are in the chosen language, or null if Android sees to that. */
    fun wanted(context: Context): Configuration? {
        if (areKeptByAndroid) return null
        val locales = locales(chosen(context))
        LocaleList.setDefault(locales)
        // Only the language is meant. Everything else has to follow the device, such as the size when it is unfolded.
        return Configuration().apply {
            setLocales(locales)
            fontScale = 0f
        }
    }

    /** Gives the [application] itself, which writes the notifications, the chosen language. Android forgets it when the device changes. */
    fun apply(application: Application) {
        val wanted = wanted(application) ?: return
        val resources = application.resources
        val now = Configuration(resources.configuration).apply { setLocales(wanted.locales) }
        // There is no other way for an application that is already running.
        @Suppress("DEPRECATION")
        resources.updateConfiguration(now, resources.displayMetrics)
    }

    /** The chosen one before those of the device, as Android does it. */
    private fun locales(language: AppLanguage): LocaleList {
        val device = Resources.getSystem().configuration.locales
        val first = locale(language.tag ?: return device, device)
        return LocaleList(first, *List(device.size(), device::get).filter { it != first }.toTypedArray())
    }

    /** British dates stay British for somebody who has chosen English on a British phone. */
    private fun locale(tag: String, device: LocaleList): Locale =
        List(device.size(), device::get).firstOrNull { it.language == tag } ?: Locale.forLanguageTag(tag)

    private fun store(context: Context) = context.getSharedPreferences("language", Context.MODE_PRIVATE)

    private const val CHOICE = "chosen"
}
