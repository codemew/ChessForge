package com.chessforge.study

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.chessforge.board.AngleSlider
import com.chessforge.board.LocalBoardStyle
import com.chessforge.board.LocalBoardTilt
import com.chessforge.board.R as BoardR
import com.chessforge.design.Art
import com.chessforge.design.PrimaryButton
import com.chessforge.design.SecondaryButton
import com.chessforge.design.SlideSwitch

/** One of the few large buttons within reach of the thumb. */
class GameButton(val label: String, val art: Art?, val isMain: Boolean = false, val isEnabled: Boolean = true, val onClick: () -> Unit)

@Composable
fun ButtonRow(buttons: List<GameButton>, modifier: Modifier = Modifier) {
    BoxWithConstraints(modifier.height(GameMetrics.Buttons).widthIn(max = 640.dp).fillMaxWidth().padding(horizontal = 12.dp, vertical = 6.dp)) {
        // In a narrow panel the words need all the room.
        val showArt = maxWidth / buttons.size >= 146.dp * LocalDensity.current.fontScale
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
            for (button in buttons) {
                val place = Modifier.weight(1f).height(54.dp)
                val art = button.art.takeIf { showArt }
                if (button.isMain) {
                    PrimaryButton(button.label, button.onClick, place, button.isEnabled, art)
                } else {
                    SecondaryButton(button.label, button.onClick, place, art = art, enabled = button.isEnabled)
                }
            }
        }
    }
}

/** Slides between the flat board and the one on a table, and shows which of them is on. */
@Composable
fun ViewSwitch(onChange: () -> Unit) {
    val isTilted = LocalBoardStyle.current.isTilted
    SlideSwitch(
        "2D", "3D", isTilted, { onChange() },
        label = stringResource(R.string.study_view),
        state = stringResource(if (isTilted) R.string.study_view_table else R.string.study_view_flat),
    )
}

/** Whether the board on the screen can be tilted. */
@Composable
fun canTiltBoard(): Boolean = LocalBoardStyle.current.isTilted && LocalBoardTilt.current != null

/** Tilts the board, which stays in sight. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AngleSheet(onDismiss: () -> Unit) {
    ModalBottomSheet(onDismiss, scrimColor = Color.Transparent) {
        Column(Modifier.padding(horizontal = 20.dp).navigationBarsPadding().padding(bottom = 16.dp)) {
            Text(stringResource(BoardR.string.board_angle), Modifier.semantics { heading() }, style = MaterialTheme.typography.titleLarge)
            AngleSlider(Modifier.padding(vertical = 8.dp))
            Text(stringResource(BoardR.string.board_angle_fingers), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
