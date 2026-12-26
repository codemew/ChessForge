package com.chessforge.app

import android.app.Activity
import android.content.Intent
import android.view.DragEvent
import androidx.compose.foundation.border
import androidx.compose.foundation.draganddrop.dragAndDropTarget
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.BoxWithConstraintsScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draganddrop.DragAndDropEvent
import androidx.compose.ui.draganddrop.DragAndDropTarget
import androidx.compose.ui.draganddrop.mimeTypes
import androidx.compose.ui.draganddrop.toAndroidDragEvent
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.chessforge.design.ForgeCard
import com.chessforge.library.DRAGGED_GAME

/** The whole window takes games that are dragged into it from another one, as text or as files. */
@Composable
internal fun GameDrop(activity: Activity, onReceive: (Intent) -> Unit, content: @Composable BoxWithConstraintsScope.() -> Unit) {
    var isOver by remember { mutableStateOf(false) }
    val receive by rememberUpdatedState(onReceive)
    val target = remember(activity) {
        object : DragAndDropTarget {
            override fun onEntered(event: DragAndDropEvent) {
                isOver = true
            }

            override fun onExited(event: DragAndDropEvent) {
                isOver = false
            }

            override fun onEnded(event: DragAndDropEvent) {
                isOver = false
            }

            override fun onDrop(event: DragAndDropEvent): Boolean {
                val drag = event.toAndroidDragEvent()
                val intent = drag.toIntent() ?: return false
                // Without this the other app's file could be seen but not opened. It ends with the activity.
                if (intent.data != null) activity.requestDragAndDropPermissions(drag) ?: return false
                receive(intent)
                return true
            }
        }
    }
    BoxWithConstraints(Modifier.fillMaxSize().dragAndDropTarget({ event -> event.toAndroidDragEvent().localState != DRAGGED_GAME && event.mimeTypes().any(::mayBeGames) }, target)) {
        content()
        if (isOver) ForgeCard(Modifier.align(Alignment.Center).border(3.dp, MaterialTheme.colorScheme.primary, MaterialTheme.shapes.large)) {
            Text(stringResource(R.string.import_drop), Modifier.padding(24.dp), style = MaterialTheme.typography.titleLarge)
        }
    }
}

/** Hardly any app knows the type of a PGN file, so most call it something else. */
private fun mayBeGames(type: String): Boolean = type.startsWith("text/") || type in setOf("application/x-chess-pgn", "application/vnd.chess-pgn", "application/octet-stream")

/** The same as if the other app had sent it. */
internal fun DragEvent.toIntent(): Intent? {
    val item = clipData?.takeIf { it.itemCount > 0 }?.getItemAt(0) ?: return null
    return when {
        item.uri != null -> Intent(Intent.ACTION_VIEW).setData(item.uri)
        item.text != null -> Intent(Intent.ACTION_SEND).putExtra(Intent.EXTRA_TEXT, item.text.toString())
        else -> null
    }
}
