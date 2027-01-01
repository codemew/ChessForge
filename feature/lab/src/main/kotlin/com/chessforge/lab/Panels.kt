package com.chessforge.lab

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.chessforge.board.LocalMoveNotation
import com.chessforge.board.MoveNotation
import com.chessforge.board.write
import com.chessforge.chess.Branch
import com.chessforge.chess.ENGINE_MARK
import com.chessforge.chess.Move
import com.chessforge.chess.Position
import com.chessforge.chess.San
import com.chessforge.chess.Side
import com.chessforge.coach.rememberCoachWriter
import com.chessforge.coach.spokenOpening
import com.chessforge.design.Art
import com.chessforge.design.ArtImage
import com.chessforge.design.ForgeCard
import com.chessforge.design.ListRow
import com.chessforge.design.Overline
import com.chessforge.design.PillButton
import com.chessforge.design.Quiet
import com.chessforge.design.forge
import com.chessforge.engine.EngineLine
import com.chessforge.player.Tally
import com.chessforge.sound.Switching
import kotlin.math.roundToInt

@Composable
private fun Panel(modifier: Modifier, tag: String, content: @Composable ColumnScope.() -> Unit) = ForgeCard(modifier.testTag(tag)) {
    Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal = 14.dp, vertical = 12.dp), Arrangement.spacedBy(8.dp), content = content)
}

// --- Moves ---

/** Whose idea a move is. */
private enum class Origin { GAME, OWN, ENGINE }

/** A move in the list, with its number where one is needed. */
private class Token(val path: List<Move>, val words: String, val origin: Origin, val comment: String)

/** Moves that follow each other, [depth] variations deep. */
private class Passage(val depth: Int, val tokens: MutableList<Token> = mutableListOf())

/** The main line with its variations set in below the move they replace, the way chess books print them. */
private fun passages(ui: LabUi, notation: MoveNotation): List<Passage> {
    val passages = mutableListOf(Passage(0))
    fun token(position: Position, path: List<Move>, branch: Branch, isFirst: Boolean): Token {
        val number = if (position.sideToMove == Side.WHITE) "${position.fullmoveNumber}.\u00a0" else if (isFirst) "${position.fullmoveNumber}…\u00a0" else ""
        val origin = when {
            path.size <= ui.game.size && path == ui.game.take(path.size) -> Origin.GAME
            ENGINE_MARK in branch.marks -> Origin.ENGINE
            else -> Origin.OWN
        }
        val glyph = branch.marks.firstNotNullOfOrNull(GLYPHS::get).orEmpty()
        return Token(path, number + notation.write(San.format(position, branch.move)) + glyph, origin, branch.comment)
    }
    fun walk(start: Position, before: List<Move>, first: List<Branch>, depth: Int) {
        var position = start
        var path = before
        var level = first
        while (level.isNotEmpty()) {
            val main = level.first()
            val passage = passages.last()
            passage.tokens += token(position, path + main.move, main, passage.tokens.isEmpty() || passage.tokens.last().comment.isNotEmpty())
            for (other in level.drop(1)) {
                passages += Passage(depth + 1)
                passages.last().tokens += token(position, path + other.move, other, isFirst = true)
                walk(position.play(other.move), path + other.move, other.next, depth + 1)
            }
            if (level.size > 1) passages += Passage(depth)
            position = position.play(main.move)
            path = path + main.move
            level = main.next
        }
    }
    walk(ui.tree.start, emptyList(), ui.tree.branches, 0)
    return passages.filter { it.tokens.isNotEmpty() }
}

private val GLYPHS = mapOf(1 to "!", 2 to "?", 3 to "!!", 4 to "??", 5 to "!?", 6 to "?!")

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun MovesPanel(ui: LabUi, actions: LabActions, modifier: Modifier) = Panel(modifier, "moves") {
    val notation = LocalMoveNotation.current
    val passages = remember(ui.tree, ui.game, notation) { passages(ui, notation) }
    if (passages.isEmpty()) {
        Text(stringResource(R.string.lab_empty), style = MaterialTheme.typography.bodyMedium)
        return@Panel
    }
    val origins = passages.flatMap { it.tokens }.map { it.origin }.distinct()
    if (ui.departure > 0 && ui.game.isNotEmpty()) PillButton(stringResource(R.string.lab_to_game), actions::returnToGame)
    if (ui.tree.introduction.isNotEmpty()) Quiet(ui.tree.introduction)
    for (passage in passages) Row(Modifier.height(IntrinsicSize.Min)) {
        repeat(passage.depth) { Box(Modifier.padding(start = 4.dp, end = 8.dp).width(2.dp).fillMaxHeight().background(MaterialTheme.colorScheme.outlineVariant)) }
        FlowRow(Modifier.weight(1f)) { for (token in passage.tokens) MoveToken(token, token.path == ui.path) { actions.goTo(token.path) } }
    }
    if (origins.size > 1) FlowRow(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
        for (origin in origins.sorted()) Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Box(Modifier.size(10.dp).background(origin.color(), CircleShape))
            Quiet(stringResource(origin.label), style = MaterialTheme.typography.labelMedium)
        }
    }
}

private val Origin.label: Int
    get() = when (this) {
        Origin.GAME -> R.string.lab_origin_game
        Origin.OWN -> R.string.lab_origin_own
        Origin.ENGINE -> R.string.lab_origin_engine
    }

@Composable
private fun Origin.color(): Color = when (this) {
    Origin.GAME -> MaterialTheme.colorScheme.onSurface
    Origin.OWN -> MaterialTheme.colorScheme.primary
    Origin.ENGINE -> MaterialTheme.forge.good.strong
}

@Composable
private fun MoveToken(token: Token, isCurrent: Boolean, onClick: () -> Unit) {
    val view = remember { BringIntoViewRequester() }
    if (isCurrent) LaunchedEffect(token.path) { view.bringIntoView() }
    Box(
        Modifier
            .bringIntoViewRequester(view)
            .clip(MaterialTheme.shapes.small)
            .clickable(role = Role.Button, onClick = onClick)
            .semantics { selected = isCurrent }
            .defaultMinSize(48.dp, 48.dp),
        Alignment.Center,
    ) {
        Text(
            token.words,
            Modifier
                .background(if (isCurrent) MaterialTheme.colorScheme.primaryContainer else Color.Transparent, MaterialTheme.shapes.small)
                .padding(horizontal = 7.dp, vertical = 5.dp),
            color = if (isCurrent) MaterialTheme.colorScheme.onPrimaryContainer else token.origin.color(),
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = if (token.origin == Origin.GAME) FontWeight.Medium else FontWeight.SemiBold,
        )
    }
    if (token.comment.isNotEmpty()) Quiet(token.comment, Modifier.padding(horizontal = 4.dp, vertical = 13.dp), MaterialTheme.typography.bodyMedium.copy(fontStyle = FontStyle.Italic))
}

// --- Stockfish ---

@Composable
internal fun EnginePanel(ui: LabUi, actions: LabActions, modifier: Modifier) = Panel(modifier, "engine") {
    val engine = ui.engine
    Switching(engine.isOn) {
        Row(
            Modifier.fillMaxWidth().toggleable(engine.isOn, role = Role.Switch, onValueChange = actions::ask).defaultMinSize(minHeight = 48.dp),
            Arrangement.spacedBy(12.dp),
            Alignment.CenterVertically,
        ) {
            ArtImage(Art.FISH, 32.dp)
            Text(stringResource(R.string.lab_ask), Modifier.weight(1f), style = MaterialTheme.typography.titleSmall)
            Switch(engine.isOn, onCheckedChange = null)
        }
    }
    if (!engine.isOn) {
        Quiet(stringResource(R.string.lab_ask_detail))
        return@Panel
    }
    val writer = rememberCoachWriter()
    val side = ui.position.sideToMove
    if (engine.hasFailed) Text(stringResource(R.string.lab_failed), color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyMedium)
    if (ui.position.terminalState != null) Text(stringResource(R.string.lab_over), style = MaterialTheme.typography.bodyMedium)
    // What was just tried comes first, and then how to go on from it.
    engine.last?.let { SideBySide(listOf(it), ui, actions) }
    engine.best?.let { best ->
        val (words, number) = remember(writer, best) { writer.evaluation(best.best.score, side) }
        val remark = remember(writer, best) { writer.hint(best, step = 3) }
        Overline(stringResource(if (side == Side.WHITE) R.string.lab_white_moves else R.string.lab_black_moves))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(number, style = MaterialTheme.typography.headlineSmall)
            Text(words, Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium)
        }
        Text(remark.title, Modifier.semantics { heading() }.testTag("best"), color = MaterialTheme.forge.good.strong, style = MaterialTheme.typography.titleLarge)
        Text(remark.short, style = MaterialTheme.typography.bodyMedium)
    }
    if (engine.isWorking) LinearProgressIndicator(Modifier.fillMaxWidth())
    if (engine.ideas.isNotEmpty()) {
        Text(stringResource(R.string.lab_side_by_side), Modifier.padding(top = 4.dp).semantics { heading() }, style = MaterialTheme.typography.titleSmall)
        SideBySide(engine.ideas, ui, actions)
    } else if (engine.last == null && engine.lines.isNotEmpty()) {
        Quiet(stringResource(R.string.lab_ideas_none))
    }
    if (engine.lines.isNotEmpty()) Text(stringResource(R.string.lab_lines_title), Modifier.padding(top = 4.dp).semantics { heading() }, style = MaterialTheme.typography.titleSmall)
    val notation = LocalMoveNotation.current
    for (line in engine.lines) if (ui.position.isLegal(line.move)) EngineRow(line, remember(line, notation) { notation.line(ui.position, line.moves.take(PLIES)) }, writer.evaluation(line.score, side).second) { actions.follow(line) }
}

/** Moves shown of a line. What comes later is seldom what will be played. */
internal const val PLIES = 8

@Composable
private fun EngineRow(line: EngineLine, words: String, number: String, onClick: () -> Unit) = Row(
    Modifier.fillMaxWidth().clip(MaterialTheme.shapes.small).clickable(role = Role.Button, onClick = onClick).defaultMinSize(minHeight = 48.dp).padding(vertical = 6.dp).testTag("line:${line.move}"),
    Arrangement.spacedBy(12.dp),
    Alignment.CenterVertically,
) {
    Text(number, Modifier.width(48.dp), color = MaterialTheme.forge.good.strong, style = MaterialTheme.typography.titleSmall)
    Text(words, Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium)
}

/** "12. Nf3 Nc6 13. d4" */
internal fun MoveNotation.line(start: Position, moves: List<Move>): String {
    var position = start
    return moves.withIndex().joinToString(" ") { (index, move) ->
        val number = if (position.sideToMove == Side.WHITE) "${position.fullmoveNumber}.\u00a0" else if (index == 0) "${position.fullmoveNumber}…\u00a0" else ""
        (number + write(San.format(position, move))).also { position = position.play(move) }
    }
}

// --- Opening ---

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun OpeningPanel(ui: LabUi, actions: LabActions, modifier: Modifier) = Panel(modifier, "opening") {
    val opening = ui.opening
    if (ui.tree.start != Position.START) {
        Quiet(stringResource(R.string.lab_no_opening))
        return@Panel
    }
    if (opening == null) {
        LinearProgressIndicator(Modifier.fillMaxWidth())
        return@Panel
    }
    var showsMore by rememberSaveable(opening.name?.name) { mutableStateOf(false) }
    opening.name?.let { name ->
        Text(spokenOpening(name.name), Modifier.semantics { heading() }, style = MaterialTheme.typography.titleMedium)
        Quiet(name.eco + if (opening.isNamed) "" else " · " + stringResource(R.string.lab_left_book), style = MaterialTheme.typography.labelMedium)
    }
    opening.why?.let { Text(it, style = MaterialTheme.typography.bodyMedium) }
    opening.guide?.let { guide ->
        if (opening.why == null || showsMore) Text(guide.idea, style = MaterialTheme.typography.bodyMedium)
        if (showsMore) {
            Text(stringResource(R.string.lab_plan_white, guide.plan(Side.WHITE)), style = MaterialTheme.typography.bodyMedium)
            Text(stringResource(R.string.lab_plan_black, guide.plan(Side.BLACK)), style = MaterialTheme.typography.bodyMedium)
            Text(guide.watch, style = MaterialTheme.typography.bodyMedium)
            Quiet(guide.pun, style = MaterialTheme.typography.bodySmall.copy(fontStyle = FontStyle.Italic))
        }
    }
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        if (opening.guide != null && !showsMore) PillButton(stringResource(R.string.lab_plans), { showsMore = true })
        if (ui.path.isNotEmpty() && opening.name != null) for (side in Side.entries) {
            val isKept = opening.kept.any { it.side == side }
            val label = if (side == Side.WHITE) (if (isKept) R.string.lab_drop_white else R.string.lab_keep_white) else if (isKept) R.string.lab_drop_black else R.string.lab_keep_black
            PillButton(stringResource(label), { actions.keep(side) })
        }
    }
    for (trap in opening.traps) ListRow(Art.WARNING, trap.name, trap.tells, stringResource(R.string.lab_trap), onClick = { actions.learn(trap) })
    val notation = LocalMoveNotation.current
    val known = opening.continuations.map { it.move }.toSet()
    if (opening.continuations.isNotEmpty() || opening.own.isNotEmpty()) {
        Text(stringResource(R.string.lab_continuations), Modifier.semantics { heading() }, style = MaterialTheme.typography.titleSmall)
    } else {
        Quiet(stringResource(R.string.lab_out_of_book))
    }
    for (each in opening.continuations.take(MOST)) ContinuationRow(
        notation.line(ui.position, listOf(each.move)),
        each.opening?.name?.takeIf { it != opening.name?.name }?.let { spokenOpening(it) },
        pluralStringResource(R.plurals.lab_lines, each.lines, each.lines),
        opening.own[each.move],
    ) { actions.play(each.move) }
    // What the player does although no book knows it.
    for ((move, tally) in opening.own.filterKeys { it !in known }.entries.sortedByDescending { it.value.games }) {
        if (ui.position.isLegal(move)) ContinuationRow(notation.line(ui.position, listOf(move)), null, stringResource(R.string.lab_not_in_book), tally) { actions.play(move) }
    }
}

private const val MOST = 12

@Composable
private fun ContinuationRow(move: String, name: String?, count: String, own: Tally?, onClick: () -> Unit) = Row(
    Modifier.fillMaxWidth().clip(MaterialTheme.shapes.small).clickable(role = Role.Button, onClick = onClick).defaultMinSize(minHeight = 48.dp).padding(vertical = 5.dp),
    Arrangement.spacedBy(12.dp),
    Alignment.CenterVertically,
) {
    Text(move, Modifier.width(76.dp), style = MaterialTheme.typography.titleSmall)
    Column(Modifier.weight(1f)) {
        if (name != null) Text(name, style = MaterialTheme.typography.bodyMedium)
        Quiet(count, style = MaterialTheme.typography.bodySmall)
        if (own != null) Text(
            pluralStringResource(R.plurals.lab_own, own.games, own.games, (own.share * 100).roundToInt()),
            color = MaterialTheme.colorScheme.primary,
            style = MaterialTheme.typography.labelMedium,
        )
    }
}
