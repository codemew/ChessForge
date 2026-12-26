package com.chessforge.app

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.lifecycleScope
import com.chessforge.board.LocalBoardStyle
import com.chessforge.board.LocalMoveNotation
import com.chessforge.coach.LocalCoachDetail
import com.chessforge.data.Settings
import com.chessforge.data.ThemeMode
import com.chessforge.design.ChessForgeTheme
import com.chessforge.settings.toBoardStyle
import com.chessforge.settings.toColorTheme
import com.chessforge.settings.toDetail
import com.chessforge.settings.toMoveNotation
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        val splash = installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val container = (application as ChessForgeApplication).container
        // After a rotation or a restart the intent is still there, but it has been dealt with.
        if (savedInstanceState == null) receive(intent)
        val settings = container.settings.settings.stateIn(lifecycleScope, SharingStarted.Eagerly, null)
        // Waiting for the settings avoids a flash of the wrong theme.
        splash.setKeepOnScreenCondition { settings.value == null }
        setContent {
            val current by settings.collectAsStateWithLifecycle()
            current?.let { ThemedApp(it, container) }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        receive(intent)
    }

    /** Games may come from other apps, as text or as a file. */
    private fun receive(intent: Intent) {
        if (intent.action == Intent.ACTION_SEND || intent.action == Intent.ACTION_VIEW) (application as ChessForgeApplication).container.received.value = intent
    }

    @Composable
    private fun ThemedApp(settings: Settings, container: AppContainer) {
        val dark = when (settings.themeMode) {
            ThemeMode.SYSTEM -> isSystemInDarkTheme()
            ThemeMode.LIGHT -> false
            ThemeMode.DARK -> true
        }
        LaunchedEffect(dark) {
            val bars = SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT) { dark }
            enableEdgeToEdge(bars, bars)
        }
        val strength by remember { container.reviews.player.map { it.level } }.collectAsStateWithLifecycle(null)
        CompositionLocalProvider(
            LocalBoardStyle provides remember(settings) { settings.toBoardStyle() },
            LocalMoveNotation provides settings.toMoveNotation(),
            LocalCoachDetail provides settings.coachDetail.toDetail(strength),
        ) {
            ChessForgeTheme(dark, settings.textScale, settings.appColors.toColorTheme()) { ChessForgeApp(container, this) }
        }
    }
}
