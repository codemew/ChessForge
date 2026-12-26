package com.chessforge.board

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.lerp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.PointerType
import androidx.compose.ui.input.pointer.changedToUp
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.isTraversalGroup
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.semantics.testTag
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.coerceAtMost
import androidx.compose.ui.unit.dp
import com.chessforge.chess.Move
import com.chessforge.chess.Piece
import com.chessforge.chess.PieceType
import com.chessforge.chess.Position
import com.chessforge.chess.Side
import com.chessforge.chess.Square

private const val MOVE_MILLIS = 190

/**
 * A board that shows [position] and, while [interactive], lets the side to move play on it by tapping,
 * dragging, keyboard or accessibility service.
 *
 * The board holds no game state. [onMove] only ever receives moves that are legal in [position]; the board
 * then waits to be given the resulting position.
 *
 * @param lastMove highlighted with the move's two squares.
 * @param marks points things out on the board.
 * @param upsideDownSide draws this side's pieces rotated, for a player sitting on the far side.
 */
@Composable
fun Chessboard(
    position: Position,
    orientation: Side,
    modifier: Modifier = Modifier,
    style: BoardStyle = BoardStyle(),
    lastMove: Move? = null,
    marks: BoardMarks = BoardMarks.None,
    interactive: Boolean = false,
    upsideDownSide: Side? = null,
    onMove: (Move) -> Unit = {},
) {
    BoxWithConstraints(modifier, contentAlignment = Alignment.Center) {
        val geometry = BoardGeometry(minOf(constraints.maxWidth, constraints.maxHeight) / 8, orientation)
        if (geometry.squareSize == 0) return@BoxWithConstraints
        val boardSize = with(LocalDensity.current) { geometry.boardSize.toDp() }

        val input = remember(position, interactive) { BoardInput(position, interactive) }
        val haptics = LocalHapticFeedback.current
        // A piece the player has just dropped is already where it belongs and must not slide there again.
        val landed = remember { arrayOf<Square?>(null) }
        fun play(move: Move) {
            if (style.hapticFeedback) haptics.performHapticFeedback(HapticFeedbackType.Confirm)
            onMove(move)
        }
        fun touched() {
            if (style.hapticFeedback) haptics.performHapticFeedback(HapticFeedbackType.SegmentTick)
        }
        val currentInput = rememberUpdatedState(input)
        val currentPlay = rememberUpdatedState(::play)

        val motion = rememberMotion(position, style.animateMoves, landed)
        val artist = rememberBoardArtist(geometry, style)
        // A separate painter keeps the resting pieces' cached bitmaps from being redrawn at drag size.
        val liftedPainter = piecePainter(input.selected?.let(position::pieceAt) ?: Piece.WHITE_PAWN, style.pieces)
        var liftScale by remember { mutableFloatStateOf(1f) }

        var cursor by remember { mutableStateOf(Square.of(4, 3)) }
        var focused by remember { mutableStateOf(false) }

        Box(
            Modifier
                .size(boardSize)
                .testTag("board")
                .semantics { isTraversalGroup = true }
                .onFocusChanged { focused = it.isFocused }
                .onKeyEvent { event ->
                    if (event.type != KeyEventType.KeyDown) return@onKeyEvent false
                    val (columns, rows) = when (event.key) {
                        Key.DirectionLeft -> -1 to 0
                        Key.DirectionRight -> 1 to 0
                        Key.DirectionUp -> 0 to -1
                        Key.DirectionDown -> 0 to 1
                        Key.Enter, Key.NumPadEnter, Key.Spacebar -> {
                            input.tap(cursor)?.let(::play)
                            return@onKeyEvent true
                        }
                        Key.Escape -> {
                            val busy = input.selected != null
                            input.cancel()
                            return@onKeyEvent busy
                        }
                        else -> return@onKeyEvent false
                    }
                    geometry.squareAt(geometry.column(cursor) + columns, geometry.row(cursor) + rows)?.let { cursor = it }
                    true
                }
                .focusable()
                .pointerInput(geometry) {
                    awaitEachGesture {
                        val down = awaitFirstDown()
                        val square = geometry.squareAt(down.position) ?: return@awaitEachGesture
                        val active = currentInput.value
                        val picksUp = active.canPickUp(square)
                        val wasSelected = active.selected == square
                        if (picksUp) {
                            // Claimed at once so that a scrolling parent cannot steal the drag.
                            down.consume()
                            if (!wasSelected) touched()
                            active.pickUp(square)
                            liftScale = if (down.type == PointerType.Touch) 1.7f else 1.1f
                        }
                        try {
                            while (true) {
                                val change = awaitPointerEvent().changes.firstOrNull { it.id == down.id } ?: break
                                if (currentInput.value !== active || (!picksUp && change.isConsumed)) break
                                if (change.changedToUp()) {
                                    change.consume()
                                    if (active.dragPoint != null) {
                                        val target = geometry.squareAt(change.position)
                                        active.drop(target)?.let {
                                            landed[0] = target
                                            currentPlay.value(it)
                                        }
                                    } else if (!picksUp || wasSelected) {
                                        active.tap(square)?.let { currentPlay.value(it) }
                                    }
                                    break
                                }
                                val moved = (change.position - down.position).getDistance() > viewConfiguration.touchSlop
                                if (picksUp && (moved || active.dragPoint != null)) {
                                    active.dragPoint = change.position
                                    change.consume()
                                }
                            }
                        } finally {
                            active.dragPoint = null
                        }
                    }
                },
        ) {
            Canvas(Modifier.fillMaxSize().clip(RoundedCornerShape(4.dp))) {
                with(artist) {
                    squares()
                    lastMove?.let {
                        tint(it.from, style.palette.lastMove)
                        tint(it.to, style.palette.lastMove)
                    }
                    input.selected?.let { tint(it, style.palette.selected) }
                    if (position.isCheck) checkGlow(position.kingSquare(position.sideToMove))
                    coordinates()
                }
            }
            Canvas(Modifier.fillMaxSize()) {
                with(artist) {
                    val progress = motion.value.progress.value
                    val change = if (progress < 1f) motion.value.change else BoardChange.None
                    val promotion = input.promotion
                    val drag = input.dragPoint
                    val lifted = input.selected?.takeIf { drag != null }

                    for ((square, piece) in change.vanished) {
                        piece(piece, geometry.topLeft(square), 1f - progress, piece.side == upsideDownSide)
                    }
                    val absent = change.travels.mapTo(mutableSetOf()) { it.to }
                    lifted?.let(absent::add)
                    promotion?.let { absent += listOf(it.from, it.to) }
                    piecesAtRest(position, absent, upsideDownSide)
                    promotion?.let {
                        val pawn = Piece.of(position.sideToMove, PieceType.PAWN)
                        piece(pawn, geometry.topLeft(it.to), upsideDown = pawn.side == upsideDownSide)
                    }
                    for ((piece, from, to) in change.travels) {
                        val place = lerp(geometry.topLeft(from), geometry.topLeft(to), progress)
                        piece(piece, place, upsideDown = piece.side == upsideDownSide)
                    }
                    // Marks belong to the position at rest: not over a piece that is still sliding into place.
                    if (progress == 1f && lifted == null) marks(marks)
                    if (style.showLegalMoves && promotion == null) {
                        for (target in input.targets) {
                            target(target, occupied = position.pieceAt(target) != null)
                        }
                    }
                    if (focused) outline(cursor, Color(0xFF14181B))
                    if (lifted != null && drag != null) {
                        geometry.squareAt(drag)?.let { outline(it, Color.White.copy(alpha = 0.85f)) }
                        val side = geometry.squareSize * liftScale
                        // Held above a fingertip, which would otherwise hide it; centred under a mouse.
                        val lift = if (liftScale > 1.5f) 0.72f else 0.5f
                        val upsideDown = position.sideToMove == upsideDownSide
                        val raise = if (upsideDown) 1f - lift else lift
                        piece(
                            checkNotNull(position.pieceAt(lifted)),
                            drag - Offset(side / 2, side * raise),
                            upsideDown = upsideDown,
                            painter = liftedPainter,
                            scale = liftScale,
                        )
                    }
                }
            }
            SquareNodes(geometry, position, input, marks.rings.keys) { square -> input.tap(square)?.let(::play) }

            if (input.promotion != null) {
                PromotionPicker(
                    side = position.sideToMove,
                    pieces = style.pieces,
                    boardSize = boardSize,
                    onPick = { type ->
                        input.promotion?.let { landed[0] = it.to }
                        input.promote(type)?.let(::play)
                    },
                    onDismiss = input::cancel,
                )
            }
        }
    }
}

private class Motion(val change: BoardChange, val progress: Animatable<Float, *>)

/** Animates from whatever position was shown before to [position]. */
@Composable
private fun rememberMotion(position: Position, animate: Boolean, landed: Array<Square?>): State<Motion> {
    val shown = remember { arrayOf(position) }
    val motion = remember(position) {
        val change = if (animate) BoardChange.between(shown[0], position) else BoardChange.None
        val travels = change.travels.filter { it.to != landed[0] }
        Motion(change.copy(travels = travels), Animatable(if (travels.isEmpty()) 1f else 0f))
    }
    SideEffect {
        shown[0] = position
        landed[0] = null
    }
    LaunchedEffect(motion) { motion.progress.animateTo(1f, tween(MOVE_MILLIS, easing = FastOutSlowInEasing)) }
    return rememberUpdatedState(motion)
}

/** One accessible node per square, laid over the drawing. */
@Composable
private fun SquareNodes(geometry: BoardGeometry, position: Position, input: BoardInput, marked: Set<Square>, onClick: (Square) -> Unit) {
    val targets = input.targets
    Layout(content = {
        for (square in Square.all) {
            SquareNode(square, position.pieceAt(square), square == input.selected, square in targets, square in marked, input.enabled, onClick)
        }
    }) { measurables, _ ->
        val cell = Constraints.fixed(geometry.squareSize, geometry.squareSize)
        val placeables = measurables.map { it.measure(cell) }
        layout(geometry.boardSize, geometry.boardSize) {
            placeables.forEachIndexed { index, placeable ->
                val square = Square(index)
                placeable.place(geometry.column(square) * geometry.squareSize, geometry.row(square) * geometry.squareSize)
            }
        }
    }
}

@Composable
private fun SquareNode(
    square: Square,
    piece: Piece?,
    isSelected: Boolean,
    isTarget: Boolean,
    isMarked: Boolean,
    enabled: Boolean,
    onClick: (Square) -> Unit,
) {
    val description = stringResource(R.string.board_square, square.toString(), pieceName(piece))
    // Replaces what Compose would say about the selection, so it has to say that as well.
    val state = listOfNotNull(
        stringResource(R.string.board_square_selected).takeIf { isSelected },
        stringResource(R.string.board_square_reachable).takeIf { isTarget },
        stringResource(R.string.board_square_marked).takeIf { isMarked },
    ).joinToString()
    val currentOnClick by rememberUpdatedState(onClick)
    Box(
        Modifier.clearAndSetSemantics {
            testTag = "square:$square"
            contentDescription = description
            selected = isSelected
            if (state.isNotEmpty()) stateDescription = state
            if (enabled) {
                role = Role.Button
                onClick { currentOnClick(square); true }
            }
        },
    )
}

@Composable
private fun PromotionPicker(
    side: Side,
    pieces: PieceSet,
    boardSize: Dp,
    onPick: (PieceType) -> Unit,
    onDismiss: () -> Unit,
) {
    val dismiss = stringResource(R.string.board_promotion_cancel)
    Box(
        Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.5f))
            .clickable(remember { MutableInteractionSource() }, indication = null, onClickLabel = dismiss, onClick = onDismiss),
        contentAlignment = Alignment.Center,
    ) {
        Surface(shape = MaterialTheme.shapes.large, color = MaterialTheme.colorScheme.surfaceContainerHigh) {
            Row(Modifier.padding(6.dp)) {
                val choice = ((boardSize - 20.dp) / 4).coerceAtMost(88.dp)
                for (type in PieceType.promotions) {
                    val piece = Piece.of(side, type)
                    val name = pieceName(piece)
                    val painter = piecePainter(piece, pieces)
                    Box(
                        Modifier
                            .size(choice)
                            .clip(MaterialTheme.shapes.medium)
                            .clickable(onClickLabel = stringResource(R.string.board_promote), role = Role.Button) { onPick(type) }
                            .semantics { contentDescription = name }
                            .testTag("promote:${type.name}"),
                    ) {
                        Canvas(Modifier.fillMaxSize().padding(4.dp)) { with(painter) { draw(size) } }
                    }
                }
            }
        }
    }
}

@Composable
private fun pieceName(piece: Piece?): String = stringResource(
    when (piece) {
        null -> R.string.board_empty
        Piece.WHITE_PAWN -> R.string.board_white_pawn
        Piece.WHITE_KNIGHT -> R.string.board_white_knight
        Piece.WHITE_BISHOP -> R.string.board_white_bishop
        Piece.WHITE_ROOK -> R.string.board_white_rook
        Piece.WHITE_QUEEN -> R.string.board_white_queen
        Piece.WHITE_KING -> R.string.board_white_king
        Piece.BLACK_PAWN -> R.string.board_black_pawn
        Piece.BLACK_KNIGHT -> R.string.board_black_knight
        Piece.BLACK_BISHOP -> R.string.board_black_bishop
        Piece.BLACK_ROOK -> R.string.board_black_rook
        Piece.BLACK_QUEEN -> R.string.board_black_queen
        Piece.BLACK_KING -> R.string.board_black_king
    },
)

/** A still picture of a position, read out as a single [description]. */
@Composable
fun BoardDiagram(
    position: Position,
    orientation: Side,
    description: String?,
    modifier: Modifier = Modifier,
    style: BoardStyle = BoardStyle(),
    marks: BoardMarks = BoardMarks.None,
) {
    BoxWithConstraints(modifier, contentAlignment = Alignment.Center) {
        val geometry = BoardGeometry(minOf(constraints.maxWidth, constraints.maxHeight) / 8, orientation)
        if (geometry.squareSize == 0) return@BoxWithConstraints
        val artist = rememberBoardArtist(geometry, style)
        Canvas(
            Modifier
                .size(with(LocalDensity.current) { geometry.boardSize.toDp() })
                .clip(RoundedCornerShape(3.dp))
                .semantics { if (description != null) contentDescription = description },
        ) {
            with(artist) {
                squares()
                piecesAtRest(position)
                marks(marks)
            }
        }
    }
}
