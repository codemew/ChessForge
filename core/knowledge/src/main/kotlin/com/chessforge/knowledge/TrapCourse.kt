package com.chessforge.knowledge

/**
 * Makes a lesson of every trap: meet it unprepared, see what happened, set it, and judge whether it is worth setting.
 * Later the same trap comes back among unknown positions of its kind.
 *
 * @param text the course and the phrases all of its lessons share.
 */
internal fun trapCourse(traps: List<Trap>, text: Sequence<String>): Course {
    val course = readBlocks(text, setOf("course")).single()
    return Course(course, traps.map { trapLesson(it, course) })
}

private fun trapLesson(trap: Trap, phrases: Block): Lesson {
    val id = "trap-${trap.id}"
    return Lesson(
        id, trap.name,
        goal = phrases["goal"],
        pun = trap.pun,
        makeSteps = { trapSteps(id, trap, phrases) },
        drills = trap.themes,
        rating = 500..1700,
        helps = listOf("ALLOWED_TACTIC", "OPENING_CHOICE"),
    )
}

private fun trapSteps(id: String, trap: Trap, phrases: Block): List<Step> {
    val after = trap.moves.drop(trap.slip + 1)
    val slip = trap.moves[trap.slip]
    val answers = listOf("sound", "surprise", "force").map { phrases[it] }
    val right = if (trap.risk == null) answers[0] else answers[1]
    return listOf(
        Step.Avoid("$id:1", trap.positions[trap.slip - 1], trap.moves[trap.slip - 1], phrases["meet"], slip, after, trap.tells, trap.avoid),
        Step.Show(
            trap.positions[trap.slip], trap.by.opposite, trap.tells, Pointers(),
            (listOf(slip) + after).mapIndexed { index, move -> Told(move, if (index == after.size) trap.avoid else null, isMistake = index == 0) },
            isWarning = true,
        ),
        Step.Find(
            // What follows once the point is made could be played in other ways too.
            Problem("$id:3", trap.positions[trap.slip + 1], null, after.take(if (endsInMate(trap)) after.size else SHOWN)),
            phrases["set"], hint = phrases["hint"], praise = trap.pun, other = phrases["other"], isGuided = false,
        ),
        Step.Ask("$id:4", trap.positions[trap.slip], trap.by, phrases["worth"], listOf(right) + (answers - right), trap.risk ?: phrases["free"]),
    )
}

private const val SHOWN = 3

private fun endsInMate(trap: Trap): Boolean = trap.positions.last().let { it.legalMoves.isEmpty() && it.isCheck } && trap.moves.size - trap.slip - 1 <= 5
