package com.chessforge.chess

/**
 * A position with everything that has been tried from it. Immutable: every change makes a new tree, so what is on the
 * screen and what is being saved cannot get mixed up.
 *
 * A place in the tree is named by the moves that lead there.
 */
data class MoveTree(val start: Position, val branches: List<Branch> = emptyList(), val introduction: String = "") {

    /** The moves that can follow at [path]; the first is the main line. Empty at the end, and where there is nothing. */
    fun next(path: List<Move>): List<Branch> = if (path.isEmpty()) branches else at(path)?.next.orEmpty()

    /** The last move of [path], or null if the tree does not go there. */
    fun at(path: List<Move>): Branch? {
        var level = branches
        var found: Branch? = null
        for (move in path) {
            found = level.firstOrNull { it.move == move } ?: return null
            level = found.next
        }
        return found
    }

    /** @throws IllegalMoveException if [path] cannot be played. */
    fun position(path: List<Move>): Position = path.fold(start, Position::play)

    /** The main line from [path] to its end. */
    fun mainLine(path: List<Move> = emptyList()): List<Move> = path + generateSequence(next(path).firstOrNull()) { it.next.firstOrNull() }.map { it.move }

    /**
     * Adds [move] after [path] unless it is there already.
     *
     * @param mark see [Branch.marks].
     * @throws IllegalMoveException if it is not legal there.
     */
    fun add(path: List<Move>, move: Move, mark: Int? = null): MoveTree {
        if (next(path).any { it.move == move }) return this
        val position = position(path)
        if (!position.isLegal(move)) throw IllegalMoveException(move, position)
        return change(path) { it + Branch(move, marks = listOfNotNull(mark)) }
    }

    /** Takes away the last move of [path] and everything after it. */
    fun remove(path: List<Move>): MoveTree = change(path.dropLast(1)) { next -> next.filterNot { it.move == path.last() } }

    /** Makes [path] the main line, all the way from the start. */
    fun promote(path: List<Move>): MoveTree = path.indices.fold(this) { tree, index ->
        tree.change(path.take(index)) { next -> next.sortedByDescending { it.move == path[index] } }
    }

    fun comment(path: List<Move>, words: String): MoveTree =
        if (path.isEmpty()) copy(introduction = words) else change(path.dropLast(1)) { next -> next.map { if (it.move == path.last()) it.copy(comment = words) else it } }

    private fun change(path: List<Move>, edit: (List<Branch>) -> List<Branch>): MoveTree {
        // From the changed place up to the start, without recursion: a long game is a deep tree.
        var level = edit(next(path))
        for (depth in path.indices.reversed()) {
            val parents = next(path.take(depth))
            level = parents.map { if (it.move == path[depth]) it.copy(next = level) else it }
        }
        return copy(branches = level)
    }

    companion object {
        /** A tree of a single line. */
        fun of(start: Position, moves: List<Move>): MoveTree =
            MoveTree(start, moves.foldRight(emptyList()) { move, next -> listOf(Branch(move, next)) })
    }
}

/** Marks a [Branch] as a suggestion of the engine. The standard leaves numbers like this to programs. */
const val ENGINE_MARK = 220
