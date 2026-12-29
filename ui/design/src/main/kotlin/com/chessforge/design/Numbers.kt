package com.chessforge.design

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.platform.LocalConfiguration

/**
 * [number] in the digits of the app's language, as in all texts that Android fills in. Moves, squares and evaluations keep the
 * usual ones, as they do in every chess book.
 */
@Composable
@ReadOnlyComposable
fun digits(number: Int): String = "%d".format(LocalConfiguration.current.locales[0], number)
