package com.chessforge.app

import android.content.Context
import android.content.Intent
import android.content.res.Configuration
import android.graphics.Color
import android.media.AudioManager
import android.os.Bundle
import android.view.KeyEvent
import android.view.KeyboardShortcutGroup
import android.view.KeyboardShortcutInfo
import android.view.Menu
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
import com.chessforge.board.BoardTilt
import com.chessforge.board.LocalBoardStyle
import com.chessforge.board.LocalBoardTilt
import com.chessforge.board.LocalMoveNotation
import com.chessforge.coach.LocalCoachDetail
import com.chessforge.data.CaptureAnimation
import com.chessforge.data.Settings
import com.chessforge.data.SoundMode
import com.chessforge.data.ThemeMode
import com.chessforge.design.ChessForgeTheme
import com.chessforge.design.Gaze
import com.chessforge.design.LocalGaze
import com.chessforge.design.LocalSaving
import com.chessforge.settings.toBoardStyle
import com.chessforge.settings.toColorTheme
import com.chessforge.settings.toDetail
import com.chessforge.settings.toMoveNotation
import com.chessforge.sound.LocalTalking
import com.chessforge.sound.Talking
import com.chessforge.sound.WithSounds
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

class MainActivity : ComponentActivity() {

    /** Whether the app is shown in dark colours, which the phone need not be. */
    private var isDark = false

    /** The first style that it is given is the one that Android's library comes back to whenever the device is folded or turned. So it has to ask. */
    private val bars = SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT) { isDark }

    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(newBase)
        Languages.wanted()?.let(::applyOverrideConfiguration)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        val splash = installSplashScreen()
        super.onCreate(savedInstanceState)
        isDark = resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK == Configuration.UI_MODE_NIGHT_YES
        enableEdgeToEdge(bars, bars)
        // What the keys at the side change, also while nothing can be heard.
        volumeControlStream = AudioManager.STREAM_MUSIC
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

    /** What Android shows when somebody asks which keys do something, with Meta and "/". */
    override fun onProvideKeyboardShortcuts(data: MutableList<KeyboardShortcutGroup>, menu: Menu?, deviceId: Int) {
        super.onProvideKeyboardShortcuts(data, menu, deviceId)
        fun key(label: Int, code: Int, modifiers: Int = 0) = KeyboardShortcutInfo(getString(label), code, modifiers)
        data += KeyboardShortcutGroup(
            getString(R.string.keys_game),
            listOf(
                key(R.string.keys_square, KeyEvent.KEYCODE_DPAD_UP),
                key(R.string.keys_choose, KeyEvent.KEYCODE_ENTER),
                key(R.string.keys_cancel, KeyEvent.KEYCODE_ESCAPE),
                key(R.string.keys_undo, KeyEvent.KEYCODE_Z, KeyEvent.META_CTRL_ON),
                key(R.string.keys_redo, KeyEvent.KEYCODE_Y, KeyEvent.META_CTRL_ON),
                key(R.string.keys_earlier, KeyEvent.KEYCODE_PAGE_UP),
                key(R.string.keys_later, KeyEvent.KEYCODE_PAGE_DOWN),
                key(R.string.keys_first, KeyEvent.KEYCODE_MOVE_HOME),
                key(R.string.keys_last, KeyEvent.KEYCODE_MOVE_END),
                key(R.string.keys_hint, KeyEvent.KEYCODE_H),
                key(R.string.keys_flip, KeyEvent.KEYCODE_F),
            ),
        )
    }

    /** Games may come from other apps, as text or as a file. */
    private fun receive(intent: Intent) {
        if (intent.action == Intent.ACTION_SEND || intent.action == Intent.ACTION_VIEW) (application as ChessForgeApplication).container.received.value = intent
    }

    @Composable
    private fun ThemedApp(settings: Settings, container: AppContainer) {
        val isSaving by container.saving.isOn.collectAsStateWithLifecycle()
        LaunchedEffect(isSaving) {
            // A board does not need 120 pictures a second.
            window.attributes = window.attributes.apply { preferredRefreshRate = if (isSaving) 60f else 0f }
        }
        val dark = when (settings.themeMode) {
            // Most phones spend less on dark points than on light ones.
            ThemeMode.SYSTEM -> isSystemInDarkTheme() || isSaving
            ThemeMode.LIGHT -> false
            ThemeMode.DARK -> true
        }
        LaunchedEffect(dark) {
            isDark = dark
            enableEdgeToEdge(bars, bars)
        }
        val strength by remember { container.reviews.player.map { it.level } }.collectAsStateWithLifecycle(null)
        val tilt = remember { BoardTilt { angle -> container.change { it.copy(boardAngle = angle) } } }
        LaunchedEffect(settings.boardAngle) { tilt.keeps(settings.boardAngle) }
        CompositionLocalProvider(
            LocalBoardTilt provides tilt,
            LocalSaving provides isSaving,
            LocalBoardStyle provides remember(settings, isSaving) { (if (isSaving) settings.copy(captures = CaptureAnimation.QUICK) else settings).toBoardStyle() },
            LocalMoveNotation provides settings.toMoveNotation(),
            LocalCoachDetail provides settings.coachDetail.toDetail(strength),
            LocalGaze provides remember { Gaze() },
            LocalTalking provides remember(settings.sounds, settings.hootsVoice, settings.hootTalks) {
                if (settings.sounds != SoundMode.ALL || !settings.hootsVoice) null else Talking(settings.hootTalks) { talks -> container.change { it.copy(hootTalks = talks) } }
            },
        ) {
            ChessForgeTheme(dark, settings.textScale, settings.appColors.toColorTheme()) { WithSounds(container.sounds) { ChessForgeApp(container, this) } }
        }
    }
}
