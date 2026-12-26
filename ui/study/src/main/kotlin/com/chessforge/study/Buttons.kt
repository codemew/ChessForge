package com.chessforge.study

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.chessforge.board.LocalBoardStyle
import com.chessforge.design.Art
import com.chessforge.design.PrimaryButton
import com.chessforge.design.SecondaryButton
import com.chessforge.design.TileButton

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

/** One tap from the table to the flat board and back. Shows where it leads. */
@Composable
fun ViewButton(onChange: () -> Unit) {
    val isTilted = LocalBoardStyle.current.isTilted
    TileButton(stringResource(if (isTilted) R.string.study_view_flat else R.string.study_view_table), onChange) {
        Text(if (isTilted) "2D" else "3D", style = MaterialTheme.typography.titleSmall)
    }
}
