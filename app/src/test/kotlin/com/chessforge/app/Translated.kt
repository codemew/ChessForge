package com.chessforge.app

import android.content.Context
import android.content.res.Configuration
import android.content.res.Resources
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasText
import com.chessforge.knowledge.Academy
import com.chessforge.knowledge.OpeningWords
import com.chessforge.knowledge.Openings
import com.chessforge.knowledge.Traps
import java.util.Locale

/**
 * Finds what the app says in the language it is in, by what it says in English. So one test can go through the app in every
 * language.
 */
internal class Translated(context: Context) {
    private val english: Resources = Configuration(context.resources.configuration).apply { setLocale(Locale.ENGLISH) }.let(context::createConfigurationContext).resources
    private val shown: Resources = context.resources
    private val isEnglish = shown.configuration.locales[0].language == "en"
    private val strings = ids("string")
    private val plurals = ids("plurals")

    /** What courses, lessons, openings and traps are called, by their names in English. */
    private val names: Map<String, String> by lazy {
        val (before, after) = listOf("en", shown.configuration.locales[0].language).map { language ->
            val academy = Academy.load(language)
            academy.courses.map { it.name } + academy.lessons.map { it.name } + Openings.load(language).guides.map { it.name } + Traps.load(language).all.map { it.name }
        }
        before.zip(after).toMap()
    }

    fun says(text: String, substring: Boolean = false): SemanticsMatcher = wordings(text).map { hasText(it, substring) }.reduce { one, other -> one or other }

    fun describes(text: String): SemanticsMatcher = wordings(text).map { hasContentDescription(it) }.reduce { one, other -> one or other }

    /** Several, as the same English words may stand for different things. The English ones are among them: names stay as they are. */
    private fun wordings(text: String): List<String> {
        if (isEnglish) return listOf(text)
        val whole = strings.filter { english.getString(it) == text }.map(shown::getString)
        val filled = strings.mapNotNull { fill(english.getString(it), shown.getString(it), text) }
        val counted = plurals.flatMap { id -> listOf(1, 2).mapNotNull { fill(english.getQuantityText(id, it).toString(), shown.getQuantityText(id, it).toString(), text) } }
        val name = names[text] ?: OpeningWords.of(shown.configuration.locales[0].language).say(text)
        return (whole + filled + counted + name + text).distinct()
    }

    /** [text] without its numbers and names, if it was made from the [pattern], put into the [translation]. */
    private fun fill(pattern: String, translation: String, text: String): String? {
        val places = PLACE.findAll(pattern).toList()
        if (places.isEmpty()) return translation.takeIf { pattern == text }
        val between = pattern.split(PLACE)
        // Two names side by side could be anything.
        if (between.all { it.isBlank() || it.length < 3 }) return null
        val values = Regex(between.joinToString("(.+)") { Regex.escape(it) }).matchEntire(text)?.groupValues?.drop(1) ?: return null
        val known = places.mapIndexed { index, place -> (place.groupValues[1].toIntOrNull() ?: (index + 1)) to values[index] }.toMap()
        var next = 0
        return PLACE.replace(translation) { place ->
            next++
            val value = known.getValue(place.groupValues[1].toIntOrNull() ?: next)
            value.toIntOrNull()?.let { "%d".format(shown.configuration.locales[0], it) } ?: value
        }
    }

    private fun ids(kind: String): List<Int> = MODULES.flatMap { module ->
        val all = runCatching { Class.forName("com.chessforge.$module.R\$$kind") }.getOrNull() ?: return@flatMap emptyList()
        all.fields.map { it.getInt(null) }
    }

    private companion object {
        val MODULES = listOf("app", "board", "coach", "design", "lab", "learn", "library", "play", "progress", "remind", "settings", "study", "train", "update")
        val PLACE = Regex("""%(?:(\d+)\$)?[sd]""")
    }
}
