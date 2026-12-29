package com.chessforge.coach

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalConfiguration
import com.chessforge.knowledge.OpeningWords

/** The [name] of an opening as the books have it, the way it is said in the app's language. */
@Composable
fun spokenOpening(name: String): String {
    val language = LocalConfiguration.current.locales[0].language
    return remember(name, language) { OpeningWords.of(language).say(name) }
}
