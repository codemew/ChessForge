package com.chessforge.lab

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Text
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.chessforge.chess.Piece
import com.chessforge.chess.Square
import com.chessforge.design.Art
import com.chessforge.design.ForgeBackground
import com.chessforge.design.Pill
import com.chessforge.design.PillButton
import com.chessforge.design.PrimaryButton
import com.chessforge.design.Quiet
import com.chessforge.design.SecondaryButton
import com.chessforge.vision.Spot
import kotlin.math.hypot
import kotlin.math.roundToInt

/** Asks for a photo, or says how far the app has got with one. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun PhotoCard(photo: PhotoUi, pieces: Int, unsure: Int, sources: PhotoSources, onTurn: () -> Unit, onCorners: (List<Spot>) -> Unit) = Column(
    Modifier.widthIn(max = 420.dp).fillMaxWidth().testTag("photo"), Arrangement.spacedBy(8.dp),
) {
    var showsCorners by remember { mutableStateOf(false) }
    val picture = (photo as? PhotoUi.Seen)?.picture ?: (photo as? PhotoUi.Working)?.picture
    if (photo != PhotoUi.None) Row(Modifier.fillMaxWidth(), Arrangement.spacedBy(12.dp), Alignment.CenterVertically) {
        if (picture != null) Image(
            picture, stringResource(R.string.lab_photo),
            Modifier.size(84.dp).clip(MaterialTheme.shapes.small).clickable(enabled = photo is PhotoUi.Seen) { showsCorners = true }.drawWithContent {
                drawContent()
                if (photo is PhotoUi.Seen && photo.found != null) outline(photo.corners.map { it.within(size.width, size.height) }, 2.dp.toPx())
            },
            // As a whole, or the outline would not fit it.
            contentScale = ContentScale.FillBounds,
        )
        Column(Modifier.weight(1f).semantics { liveRegion = LiveRegionMode.Polite }, Arrangement.spacedBy(4.dp)) {
            when (photo) {
                PhotoUi.None -> Unit
                is PhotoUi.Working -> {
                    Text(stringResource(R.string.lab_photo_working), style = MaterialTheme.typography.bodyMedium)
                    LinearProgressIndicator(Modifier.fillMaxWidth())
                }
                PhotoUi.Unreadable -> Text(stringResource(R.string.lab_photo_unreadable), style = MaterialTheme.typography.bodyMedium)
                is PhotoUi.Seen -> {
                    Text(if (photo.found == null) stringResource(R.string.lab_photo_no_board) else pluralStringResource(R.plurals.lab_photo_found, pieces, pieces), style = MaterialTheme.typography.titleSmall)
                    if (photo.found != null) Quiet(if (unsure == 0) stringResource(R.string.lab_photo_check) else pluralStringResource(R.plurals.lab_photo_unsure, unsure, unsure))
                }
            }
        }
    }
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally), modifier = Modifier.fillMaxWidth()) {
        if (photo is PhotoUi.Seen) {
            if (photo.found != null) PillButton(stringResource(R.string.lab_photo_turn), onTurn)
            PillButton(stringResource(R.string.lab_photo_corners), { showsCorners = true })
        }
        sources.take?.let { PillButton(stringResource(R.string.lab_photo_take), it) }
        PillButton(stringResource(R.string.lab_photo_choose), sources.choose)
    }
    if (showsCorners && photo is PhotoUi.Seen) CornersPage(photo, { showsCorners = false }) {
        showsCorners = false
        onCorners(it)
    }
}

private fun Spot.within(width: Float, height: Float) = Offset((x * width).toFloat(), (y * height).toFloat())

private fun DrawScope.outline(corners: List<Offset>, width: Float) {
    val path = Path().apply {
        moveTo(corners[0].x, corners[0].y)
        for (corner in corners.drop(1)) lineTo(corner.x, corner.y)
        close()
    }
    drawPath(path, Color.Black.copy(alpha = 0.6f), style = Stroke(width * 2))
    drawPath(path, Highlight, style = Stroke(width))
}

private val Highlight = Color(0xFFFFC83D)

/** What the photo shows on one square, beside everything that may stand there. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun SquareSheet(square: Square, piece: Piece?, cutOut: suspend (Square) -> ImageBitmap?, onChoose: (Piece?) -> Unit, onDone: () -> Unit) {
    val picture by produceState<ImageBitmap?>(null, square) { value = cutOut(square) }
    ModalBottomSheet(onDone, sheetState = rememberBottomSheetState(SheetValue.Hidden, enabledValues = setOf(SheetValue.Hidden, SheetValue.Expanded))) {
        Column(
            Modifier.fillMaxWidth().testTag("square sheet").padding(horizontal = 16.dp).verticalScroll(rememberScrollState()).navigationBarsPadding().padding(bottom = 16.dp),
            Arrangement.spacedBy(12.dp), Alignment.CenterHorizontally,
        ) {
            Text(stringResource(R.string.lab_photo_square, "$square"), Modifier.semantics { heading() }, style = MaterialTheme.typography.titleLarge)
            Box(Modifier.size(120.dp, 180.dp).clip(MaterialTheme.shapes.medium)) {
                picture?.let { Image(it, stringResource(R.string.lab_photo_of, "$square"), Modifier.fillMaxSize()) }
            }
            Palette(piece, onChoose) { Pill(stringResource(R.string.lab_photo_empty), piece == null, { onChoose(null) }) }
        }
    }
}

/** The photo as large as possible, with the four corners of the board to be dragged. */
@Composable
private fun CornersPage(photo: PhotoUi.Seen, onDone: () -> Unit, onCorners: (List<Spot>) -> Unit) = Dialog(onDone, DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false)) {
    var corners by remember { mutableStateOf(photo.corners) }
    var held by remember { mutableIntStateOf(-1) }
    ForgeBackground(Modifier.fillMaxSize().testTag("corners")) {
        Column(Modifier.fillMaxSize().safeDrawingPadding().padding(12.dp), Arrangement.spacedBy(10.dp), Alignment.CenterHorizontally) {
            Text(stringResource(R.string.lab_photo_corners), Modifier.semantics { heading() }, style = MaterialTheme.typography.titleLarge)
            Quiet(stringResource(R.string.lab_photo_corners_detail), Modifier.widthIn(max = 480.dp))
            BoxWithConstraints(Modifier.weight(1f).fillMaxWidth(), Alignment.Center) {
                val density = LocalDensity.current
                val shape = photo.picture.width.toFloat() / photo.picture.height
                val width = if (maxWidth / maxHeight > shape) maxHeight * shape else maxWidth
                val height = width / shape
                val (w, h) = with(density) { width.toPx() to height.toPx() }
                Box(Modifier.size(width, height)) {
                    Canvas(Modifier.fillMaxSize()) {
                        drawImage(photo.picture, dstSize = IntSize(size.width.roundToInt(), size.height.roundToInt()))
                        outline(corners.map { it.within(w, h) }, 2.dp.toPx())
                    }
                    for (i in corners.indices) Handle(corners[i].within(w, h), stringResource(R.string.lab_photo_corner, i + 1), { held = if (it) i else -1 }) { move ->
                        corners = corners.mapIndexed { k, at -> if (k == i) Spot((at.x + move.x / w).coerceIn(0.0, 1.0), (at.y + move.y / h).coerceIn(0.0, 1.0)) else at }
                    }
                    if (held >= 0) Loupe(photo.picture, corners[held], Modifier.align(if (corners[held].y < 0.5) Alignment.BottomCenter else Alignment.TopCenter))
                }
            }
            Row(Modifier.widthIn(max = 480.dp).fillMaxWidth(), Arrangement.spacedBy(10.dp)) {
                SecondaryButton(stringResource(R.string.lab_cancel), onDone, Modifier.weight(1f))
                // Crossed lines are no board.
                PrimaryButton(stringResource(R.string.lab_photo_corners_use), { onCorners(corners) }, Modifier.weight(1f), enabled = isConvex(corners), art = Art.PAWN)
            }
        }
    }
}

private fun isConvex(corners: List<Spot>): Boolean {
    val turns = corners.indices.map { i ->
        val (a, b, c) = Triple(corners[i], corners[(i + 1) % 4], corners[(i + 2) % 4])
        (b.x - a.x) * (c.y - b.y) - (b.y - a.y) * (c.x - b.x)
    }
    return turns.all { it > 1e-4 } || turns.all { it < -1e-4 }
}

/** A corner to hold on to, larger than it looks. With a screen reader it moves in small steps. */
@Composable
private fun Handle(at: Offset, name: String, onHold: (Boolean) -> Unit, onMove: (Offset) -> Unit) {
    val reach = 28.dp
    val moves = listOf(R.string.lab_photo_left to Offset(-1f, 0f), R.string.lab_photo_right to Offset(1f, 0f), R.string.lab_photo_up to Offset(0f, -1f), R.string.lab_photo_down to Offset(0f, 1f))
        .map { (label, way) -> stringResource(label) to way }
    val step = with(LocalDensity.current) { 6.dp.toPx() }
    Canvas(
        Modifier
            .offset { IntOffset((at.x - reach.toPx()).roundToInt(), (at.y - reach.toPx()).roundToInt()) }
            .size(reach * 2)
            .pointerInput(Unit) {
                detectDragGestures({ onHold(true) }, { onHold(false) }, { onHold(false) }) { change, move ->
                    change.consume()
                    onMove(move)
                }
            }
            .semantics {
                contentDescription = name
                customActions = moves.map { (label, way) -> CustomAccessibilityAction(label) { onMove(way * step); true } }
            },
    ) {
        drawCircle(Color.Black.copy(alpha = 0.6f), 13.dp.toPx(), style = Stroke(5.dp.toPx()))
        drawCircle(Highlight, 13.dp.toPx(), style = Stroke(3.dp.toPx()))
        drawCircle(Highlight, 2.dp.toPx())
    }
}

/** The place under the finger, which covers it. */
@Composable
private fun Loupe(picture: ImageBitmap, at: Spot, modifier: Modifier) = Canvas(modifier.padding(8.dp).size(112.dp).clip(MaterialTheme.shapes.medium)) {
    drawRect(Color.Black)
    val zoom = (size.width * 8 / hypot(picture.width.toFloat(), picture.height.toFloat())).coerceAtLeast(1f)
    translate(size.width / 2 - (at.x * picture.width).toFloat() * zoom, size.height / 2 - (at.y * picture.height).toFloat() * zoom) {
        drawImage(picture, dstSize = IntSize((picture.width * zoom).roundToInt(), (picture.height * zoom).roundToInt()))
    }
    drawLine(Highlight, Offset(size.width / 2, size.height * 0.35f), Offset(size.width / 2, size.height * 0.65f), 2.dp.toPx())
    drawLine(Highlight, Offset(size.width * 0.35f, size.height / 2), Offset(size.width * 0.65f, size.height / 2), 2.dp.toPx())
}
