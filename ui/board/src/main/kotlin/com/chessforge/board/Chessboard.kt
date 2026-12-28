package com.chessforge.board

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationVector1D
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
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
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.lerp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.PointerType
import androidx.compose.ui.input.pointer.changedToUp
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInWindow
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
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.coerceAtMost
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.roundToIntRect
import com.chessforge.chess.Move
import com.chessforge.chess.Piece
import com.chessforge.chess.PieceType
import com.chessforge.chess.Position
import com.chessforge.chess.Side
import com.chessforge.chess.Square
import com.chessforge.design.LocalGaze
import com.chessforge.sound.LocalSounds
import com.chessforge.sound.Sound
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.launch

private const val MOVE_MILLIS = 190

/** A piece that is lifted and put down needs a moment longer than one that slides. */
private const val LIFT_MILLIS = 330

/**
 * Lets the player point at squares instead of playing moves.
 *
 * @property meant the squares it may well be about. On a leaning board a piece stands in front of the square behind
 *   it, and this tells which of the two a finger there means.
 */
class BoardTouch(val meant: Set<Square>, val onTouch: (Square) -> Unit)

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
 * @param touch takes the place of moves, whether or not the board is [interactive].
 * @param seen the pieces to show, if they are not those of [position]. For playing without seeing the board: moves are
 *   made as usual, but nothing gives away where the pieces are.
 * @param showsLosses takes its time when the side at the far edge takes a piece, in the way of [BoardStyle.captures], so that it is seen by
 *   somebody who has just looked elsewhere.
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
    touch: BoardTouch? = null,
    seen: Map<Square, Piece>? = null,
    showsLosses: Boolean = false,
    onMove: (Move) -> Unit = {},
) {
    val isTilted = style.isTilted && upsideDownSide == null
    val tilt = LocalBoardTilt.current.takeIf { isTilted }
    val currentAngle = rememberUpdatedState(style.angle)
    // The place for the board stays as it is while it is being tilted, and with it the fingers.
    BoxWithConstraints(if (tilt == null) modifier else modifier.tiltedByTwoFingers(tilt) { tilt.trial ?: currentAngle.value }, contentAlignment = Alignment.Center) {
        val view = boardView(constraints, orientation, isTilted, tilt?.trial ?: style.angle)
        val geometry = view.flat
        if (geometry.squareSize == 0) return@BoxWithConstraints
        val boardSize = with(LocalDensity.current) { DpSize(view.size.width.toDp(), view.size.height.toDp()) }

        val pieces = seen ?: position.pieces
        val showLegalMoves = style.showLegalMoves && seen == null
        val isPlayable = interactive && touch == null
        val input = remember(position, isPlayable) { BoardInput(position, isPlayable) }
        val haptics = LocalHapticFeedback.current
        val sounds = LocalSounds.current
        // A piece the player has just dropped is already where it belongs and must not slide there again.
        val landed = remember { arrayOf<Square?>(null) }
        val motion = rememberMotion(
            position, style.animateMoves && seen == null, landed, if (view is TiltedView) LIFT_MILLIS else MOVE_MILLIS,
            captureFrom = { before, change -> if (showsLosses) lossIn(change, before, lastMove, orientation, style.captures, geometry) else null },
        ) { before -> soundOf(before, position, lastMove, orientation, isSeen = seen == null) }
        val scope = rememberCoroutineScope()
        // Whoever touches the board has seen enough.
        fun endScene() {
            val playing = motion.value
            if (playing.scene != null) scope.launch { playing.progress.snapTo(1f) }
        }
        val currentEndScene = rememberUpdatedState(::endScene)
        fun play(move: Move) {
            if (style.hapticFeedback) haptics.performHapticFeedback(HapticFeedbackType.Confirm)
            onMove(move)
        }
        fun touched() {
            if (style.hapticFeedback) haptics.performHapticFeedback(HapticFeedbackType.SegmentTick)
        }
        fun use(square: Square) {
            currentEndScene.value()
            if (touch == null) {
                val from = input.selected
                val move = input.tap(square)
                when {
                    move != null -> play(move)
                    input.selected != null && input.selected != from -> sounds.play(Sound.LIFT)
                    from != null && from != square && input.promotion == null -> sounds.play(Sound.IMPOSSIBLE)
                }
            } else {
                touched()
                sounds.play(Sound.CHOOSE)
                touch.onTouch(square)
            }
        }
        val currentInput = rememberUpdatedState(input)
        val currentPlay = rememberUpdatedState(::play)
        val currentTouch = rememberUpdatedState(touch)
        val currentPieces = rememberUpdatedState(pieces)
        // Lambdas and not references: two references to `use` count as equal, whatever position they were made for.
        val currentUse = rememberUpdatedState { square: Square -> use(square) }

        val artist = rememberBoardArtist(geometry, style)
        val table = (view as? TiltedView)?.let { rememberTableArtist(it, style.palette, artist) }
        // A separate painter keeps the resting pieces' cached bitmaps from being redrawn at drag size.
        val liftedPainter = piecePainter(input.selected?.let(position::pieceAt) ?: Piece.WHITE_PAWN, style.pieces)
        var liftScale by remember { mutableFloatStateOf(1f) }

        val own = remember(position) { OwnMarks() }
        // Where a mouse or a pen is held over the board, without touching it.
        var hover by remember { mutableStateOf<Offset?>(null) }
        val hovered by remember(view, input) { derivedStateOf { hover?.let { point -> view.pick(point, currentPieces.value, input::minds) } } }

        // Whoever looks on follows the piece in the player's hand, or the last one that moved.
        val gaze = LocalGaze.current
        if (gaze != null) {
            var corner by remember { mutableStateOf(Offset.Zero) }
            val own = remember { arrayOf<Offset?>(null) }
            val watched = Modifier.onGloballyPositioned { corner = it.positionInWindow() }
            Box(Modifier.size(boardSize).then(watched))
            LaunchedEffect(gaze, view, input, lastMove) {
                snapshotFlow { corner + (input.dragPoint ?: (input.selected ?: lastMove?.to)?.let(view::center) ?: return@snapshotFlow null) }.collect { gaze.point = it; own[0] = it }
            }
            // The board of the next page may have taken over already.
            DisposableEffect(gaze) { onDispose { if (gaze.point == own[0]) gaze.point = null } }
        }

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
                            use(cursor)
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
                .pointerHoverIcon(if (hovered?.let(input::minds) == true) PointerIcon.Hand else PointerIcon.Default)
                .pointerInput(view, own) { drawMarks(own, view::squareAt, onDrawn = { sounds.play(Sound.MARK) }) { hover = it } }
                .pointerInput(view) {
                    awaitEachGesture {
                        val down = awaitFirstDown()
                        currentEndScene.value()
                        currentTouch.value?.let { pointing ->
                            val square = view.pick(down.position, currentPieces.value) { it in pointing.meant }
                            if (waitForUpOrCancellation() != null && square != null) currentUse.value(square)
                            return@awaitEachGesture
                        }
                        val active = currentInput.value
                        val square = view.pick(down.position, currentPieces.value) { active.canPickUp(it) || it in active.targets }
                            ?: return@awaitEachGesture
                        val picksUp = active.canPickUp(square)
                        val wasSelected = active.selected == square
                        if (picksUp) {
                            // Claimed at once so that a scrolling parent cannot steal the drag.
                            down.consume()
                            if (!wasSelected) {
                                touched()
                                sounds.play(Sound.LIFT)
                            }
                            active.pickUp(square)
                            liftScale = if (down.type == PointerType.Touch) 1.7f else 1.1f
                        }
                        try {
                            while (true) {
                                val change = awaitPointerEvent().changes.firstOrNull { it.id == down.id } ?: break
                                if (currentInput.value !== active) break
                                if (change.isConsumed) {
                                    // Somebody else has use for the finger: whoever scrolls the page, or tilts the board.
                                    if (picksUp && !wasSelected) active.cancel()
                                    break
                                }
                                if (change.changedToUp()) {
                                    change.consume()
                                    if (active.dragPoint != null) {
                                        val target = view.squareAt(change.position)
                                        val move = active.drop(target)
                                        if (move != null) {
                                            landed[0] = target
                                            currentPlay.value(move)
                                        } else if (target != square && active.promotion == null) {
                                            sounds.play(Sound.IMPOSSIBLE)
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
            fun DrawScope.surface() = with(artist) {
                squares()
                lastMove?.let {
                    tint(it.from, style.palette.lastMove)
                    tint(it.to, style.palette.lastMove)
                }
                input.selected?.let { tint(it, style.palette.selected) }
                if (position.isCheck && seen == null) checkGlow(position.kingSquare(position.sideToMove))
                coordinates()
            }
            if (table != null) Canvas(Modifier.fillMaxSize()) { with(table) { shadowOnTable() } }
            // Kept as a picture of its own, so that moving pieces do not draw it again.
            Canvas(Modifier.fillMaxSize().graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }.then(if (table == null) Modifier.clip(FlatShape) else Modifier)) {
                if (table == null) {
                    surface()
                } else {
                    with(table) {
                        board()
                        onSurface { surface() }
                        sheen()
                    }
                }
            }
            if (table != null) {
                Canvas(Modifier.fillMaxSize()) {
                    val progress = motion.value.progress.value
                    val change = if (progress < 1f) motion.value.change else BoardChange.None
                    val promotion = input.promotion
                    val drag = input.dragPoint
                    val lifted = input.selected?.takeIf { drag != null }
                    val shown = marks + own.shown
                    val meant = hovered?.takeIf { lifted == null && promotion == null && progress == 1f }
                    val absent = change.travels.mapTo(mutableSetOf()) { it.to }
                    lifted?.let(absent::add)
                    promotion?.let { absent += listOf(it.from, it.to) }
                    motion.value.scene?.let { scene ->
                        with(table) { play(scene, pieces, change.travels.map { it.to }.toSet()) }
                        return@Canvas
                    }
                    val standing = table.atRest(pieces, absent) + table.travelling(change, progress) +
                        listOfNotNull(promotion?.let { TableArtist.Standing(Piece.of(position.sideToMove, PieceType.PAWN), geometry.center(it.to)) })
                    with(table) {
                        onSurface {
                            if (progress == 1f && lifted == null) rings(shown)
                            if (showLegalMoves && promotion == null) {
                                for (target in input.targetsFrom(meant)) target(target, occupied = target in pieces)
                            }
                            if (meant != null && input.minds(meant)) outline(meant, Color.White.copy(alpha = 0.6f))
                            if (focused) outline(cursor, Color(0xFF14181B))
                            if (lifted != null && drag != null) view.squareAt(drag)?.let { outline(it, Color.White.copy(alpha = 0.85f)) }
                        }
                        stand(standing)
                        // Arrows lie over the pieces, or those in front would hide where they lead.
                        if (progress == 1f && lifted == null) onSurface { arrows(shown) }
                        if (lifted != null && drag != null) {
                            pieces[lifted]?.let { stand(listOf(TableArtist.Standing(it, view.toBoard(drag), lift = 0.2f, scale = if (liftScale > 1.5f) 1.35f else 1.1f))) }
                        }
                    }
                }
            } else Canvas(Modifier.fillMaxSize()) {
                with(artist) {
                    val progress = motion.value.progress.value
                    val change = if (progress < 1f) motion.value.change else BoardChange.None
                    val promotion = input.promotion
                    val drag = input.dragPoint
                    val lifted = input.selected?.takeIf { drag != null }
                    val shown = marks + own.shown
                    val meant = hovered?.takeIf { lifted == null && promotion == null && progress == 1f }

                    motion.value.scene?.let { scene ->
                        play(scene, pieces, change.travels.map { it.to }.toSet())
                        return@Canvas
                    }
                    for ((square, piece) in change.vanished) {
                        piece(piece, geometry.topLeft(square), 1f - progress, piece.side == upsideDownSide)
                    }
                    val absent = change.travels.mapTo(mutableSetOf()) { it.to }
                    lifted?.let(absent::add)
                    promotion?.let { absent += listOf(it.from, it.to) }
                    piecesAtRest(pieces, absent, upsideDownSide)
                    promotion?.let {
                        val pawn = Piece.of(position.sideToMove, PieceType.PAWN)
                        piece(pawn, geometry.topLeft(it.to), upsideDown = pawn.side == upsideDownSide)
                    }
                    for ((piece, from, to) in change.travels) {
                        val place = lerp(geometry.topLeft(from), geometry.topLeft(to), progress)
                        piece(piece, place, upsideDown = piece.side == upsideDownSide)
                    }
                    // Marks belong to the position at rest: not over a piece that is still sliding into place.
                    if (progress == 1f && lifted == null) {
                        rings(shown)
                        arrows(shown)
                    }
                    if (showLegalMoves && promotion == null) {
                        for (target in input.targetsFrom(meant)) {
                            target(target, occupied = target in pieces)
                        }
                    }
                    if (meant != null && input.minds(meant)) outline(meant, Color.White.copy(alpha = 0.6f))
                    if (focused) outline(cursor, Color(0xFF14181B))
                    if (lifted != null && drag != null) {
                        geometry.squareAt(drag)?.let { outline(it, Color.White.copy(alpha = 0.85f)) }
                        val side = geometry.squareSize * liftScale
                        // Held above a fingertip, which would otherwise hide it; centred under a mouse.
                        val lift = if (liftScale > 1.5f) 0.72f else 0.5f
                        val upsideDown = position.sideToMove == upsideDownSide
                        val raise = if (upsideDown) 1f - lift else lift
                        if (lifted in pieces) piece(
                            pieces.getValue(lifted),
                            drag - Offset(side / 2, side * raise),
                            upsideDown = upsideDown,
                            painter = liftedPainter,
                            scale = liftScale,
                        )
                    }
                }
            }
            SquareNodes(view, pieces, input, seen == null, marks.rings.keys, input.enabled || touch != null) { use(it) }

            if (input.promotion != null) {
                PromotionPicker(
                    side = position.sideToMove,
                    pieces = style.pieces,
                    boardWidth = boardSize.width,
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

/** The scene to play if the side at the far edge has taken a piece with [move]. Null for everything else, such as the way back. */
private fun lossIn(change: BoardChange, before: Position, move: Move?, near: Side, style: CaptureStyle, geometry: BoardGeometry): Pair<CaptureShow, Capture>? {
    val travel = change.travels.singleOrNull() ?: return null
    val (at, victim) = change.vanished.entries.singleOrNull() ?: return null
    if (travel.piece.side == near || victim.side != near || move != Move(travel.from, travel.to) || !before.isLegal(move)) return null
    val show = style.showFor(travel.piece.type, travel.from, travel.to, victim.type) ?: return null
    return show to Capture(travel.piece, travel.from, travel.to, victim, at, geometry)
}

private class Motion(val change: BoardChange, val progress: Animatable<Float, AnimationVector1D>, val sound: Sound?, val capture: Pair<CaptureShow, Capture>?) {
    /** The scene that is being played, if the other side is taking a piece. */
    val scene: Scene? get() = if (progress.value < 1f) capture?.let { (show, capture) -> capture.at(progress.value * CAPTURE_SECONDS, show) } else null
}

private val FlatShape = RoundedCornerShape(10.dp)

private fun boardView(constraints: Constraints, orientation: Side, tilted: Boolean, angle: Float): BoardView =
    if (tilted) {
        TiltedView.fitting(constraints.maxWidth, constraints.maxHeight, orientation, angle)
    } else {
        FlatView(BoardGeometry(minOf(constraints.maxWidth, constraints.maxHeight) / 8, orientation))
    }

/** Animates from whatever position was shown before to [position], and lets it be heard when the pieces arrive. */
@Composable
private fun rememberMotion(
    position: Position,
    animate: Boolean,
    landed: Array<Square?>,
    millis: Int,
    captureFrom: (Position, BoardChange) -> Pair<CaptureShow, Capture>?,
    soundFrom: (Position) -> Sound?,
): State<Motion> {
    val sounds = LocalSounds.current
    val shown = remember { arrayOf(position) }
    val motion = remember(position) {
        val change = if (animate) BoardChange.between(shown[0], position) else BoardChange.None
        val travels = change.travels.filter { it.to != landed[0] }
        Motion(change.copy(travels = travels), Animatable(if (travels.isEmpty()) 1f else 0f), soundFrom(shown[0]), captureFrom(shown[0], change))
    }
    SideEffect {
        shown[0] = position
        landed[0] = null
    }
    LaunchedEffect(motion) {
        var due = motion.sound
        fun land() {
            due?.let(sounds::play)
            due = null
        }
        if (motion.progress.value == 1f) land()
        // At the end pieces hardly move any more: they are down before the animation is over.
        val show = motion.capture?.first
        if (show == null) {
            motion.progress.animateTo(1f, tween(millis, easing = FastOutSlowInEasing)) { if (value > 0.97f) land() }
        } else {
            val cues = show.cues.toMutableList()
            try {
                motion.progress.animateTo(1f, tween((CAPTURE_SECONDS * 1000).toInt(), easing = LinearEasing)) {
                    val seconds = value * CAPTURE_SECONDS
                    if (cues.isNotEmpty() && seconds >= cues.first().first) sounds.play(cues.removeAt(0).second)
                    if (seconds >= show.landsAt) land()
                }
            } catch (_: CancellationException) {
                // The scene has been ended, or everything has.
                currentCoroutineContext().ensureActive()
            }
        }
        land()
    }
    return rememberUpdatedState(motion)
}

/** One accessible node per square, laid over the drawing. */
@Composable
private fun SquareNodes(view: BoardView, pieces: Map<Square, Piece>, input: BoardInput, tellsTargets: Boolean, marked: Set<Square>, enabled: Boolean, onClick: (Square) -> Unit) {
    val targets = if (tellsTargets) input.targets else emptySet()
    Layout(content = {
        for (square in Square.all) {
            SquareNode(square, pieces[square], square == input.selected, square in targets, square in marked, enabled, onClick)
        }
    }) { measurables, _ ->
        val places = Square.all.map { view.bounds(it).roundToIntRect() }
        val placeables = measurables.mapIndexed { index, node -> node.measure(Constraints.fixed(places[index].width, places[index].height)) }
        layout(view.size.width, view.size.height) {
            placeables.forEachIndexed { index, placeable -> placeable.place(places[index].topLeft) }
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
    boardWidth: Dp,
    onPick: (PieceType) -> Unit,
    onDismiss: () -> Unit,
) {
    val dismiss = stringResource(R.string.board_promotion_cancel)
    Box(
        Modifier
            .fillMaxSize()
            .clip(MaterialTheme.shapes.large)
            .background(Color.Black.copy(alpha = 0.5f))
            .clickable(remember { MutableInteractionSource() }, indication = null, onClickLabel = dismiss, onClick = onDismiss),
        contentAlignment = Alignment.Center,
    ) {
        Surface(shape = MaterialTheme.shapes.large, color = MaterialTheme.colorScheme.surfaceContainerHigh) {
            Row(Modifier.padding(6.dp)) {
                val choice = ((boardWidth - 20.dp) / 4).coerceAtMost(88.dp)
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

/** "white knight", or what an empty square is called. */
@Composable
fun pieceName(piece: Piece?): String = stringResource(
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
        val view = boardView(constraints, orientation, style.isTilted, LocalBoardTilt.current?.trial ?: style.angle)
        if (view.flat.squareSize == 0) return@BoxWithConstraints
        val artist = rememberBoardArtist(view.flat, style)
        val table = (view as? TiltedView)?.let { rememberTableArtist(it, style.palette, artist) }
        Canvas(
            Modifier
                .size(with(LocalDensity.current) { DpSize(view.size.width.toDp(), view.size.height.toDp()) })
                .then(if (table == null) Modifier.clip(RoundedCornerShape(6.dp)) else Modifier)
                .semantics { if (description != null) contentDescription = description },
        ) {
            if (table == null) {
                with(artist) {
                    squares()
                    piecesAtRest(position.pieces)
                    rings(marks)
                    arrows(marks)
                }
            } else {
                with(table) {
                    shadowOnTable()
                    board()
                    onSurface {
                        squares()
                        rings(marks)
                    }
                    sheen()
                    stand(atRest(position.pieces))
                    onSurface { arrows(marks) }
                }
            }
        }
    }
}
