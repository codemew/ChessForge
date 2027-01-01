package com.chessforge.data

import android.content.ContentValues
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import java.security.MessageDigest

/** What came from another device that was not here before, or was older here. */
data class MergeResult(val games: Int, val positions: Int, val entries: Int, val lessons: Int) {
    val isNothing: Boolean get() = this == NOTHING

    companion object {
        val NOTHING = MergeResult(0, 0, 0, 0)
    }
}

private typealias Row = Map<String, Any?>

/**
 * Takes over from another device whatever it knows better, and loses nothing that is only here. Both devices end up with the same,
 * whichever of them begins: everything is decided by what is stored, and never by who asks.
 *
 * - Games, variations, entries of the journal: the later version counts. What was deleted stays deleted, unless it was changed after that.
 * - Exercises and lessons: whoever practised last knows when they come back. Every attempt is kept.
 * - Reviews: the one that fits the game.
 *
 * Settings belong to a device and are left alone. What can be worked out again is not carried over, apart from what came with a review.
 */
internal class Merge(private val mine: SupportSQLiteDatabase, private val theirs: SupportSQLiteDatabase) {

    private val results = mutableMapOf<String, Int>()

    /** Has to run inside a transaction. */
    fun run(): MergeResult {
        mine.execSQL("PRAGMA defer_foreign_keys = TRUE")
        val marks = marks()
        val forgets = player(marks)
        items("games", Kind.GAME, marks, { it.long("updated_at") }) { it.text("id") }
        items("notes", Kind.NOTE, marks, { it.long("updated_at") }) { it.text("id") }
        items("repertoire", Kind.LINE, marks, { it.long("added_at") }) { lineKey(it.text("side"), it.text("line")) }
        items("journal", Kind.ENTRY, marks, { maxOf(it.long("written_at"), it.long("changed_at")) }) { it.text("id") }
        items("ratings", Kind.RATING, marks, { it.long("at") }, without = "id") { ratingKey(it.text("source"), it.long("value"), it.long("at")) }
        mine.execSQL("DELETE FROM deletions")
        for ((key, mark) in marks) mine.execSQL("INSERT INTO deletions VALUES (?, ?, ?, ?)", arrayOf<Any?>(key.first.name, key.second, mark.at, if (mark.isGone) 1 else 0))
        if (!forgets) learned()
        return MergeResult(results["games"] ?: 0, results["notes"] ?: 0, results["journal"] ?: 0, results["lessons"] ?: 0)
    }

    private data class Mark(val at: Long, val isGone: Boolean)

    /** The latest word about everything that was ever deleted on either device. */
    private fun marks(): MutableMap<Pair<Kind, String>, Mark> {
        val all = mutableMapOf<Pair<Kind, String>, Mark>()
        for (row in mine.rows("deletions") + theirs.rows("deletions")) {
            val mark = Mark(row.long("at"), row.long("is_gone") == 1L)
            all.merge(Kind.valueOf(row.text("kind")) to row.text("id"), mark) { a, b -> maxOf(a, b, compareBy({ it.at }, { it.isGone })) }
        }
        return all
    }

    /** Somebody may have had everything about them forgotten. Returns whether that happened here, later than there: then nothing of it comes back. */
    private fun player(marks: Map<Pair<Kind, String>, Mark>): Boolean {
        fun at(database: SupportSQLiteDatabase) = database.rows("deletions").firstOrNull { it.text("kind") == Kind.PLAYER.name }?.long("at") ?: 0L
        val last = marks[Kind.PLAYER to ""]?.at ?: 0L
        if (at(mine) < last) for (table in LEARNED) mine.execSQL("DELETE FROM `$table`")
        return at(theirs) < last
    }

    private fun items(table: String, kind: Kind, marks: MutableMap<Pair<Kind, String>, Mark>, stamp: (Row) -> Long, without: String? = null, key: (Row) -> String) {
        val here = mine.rows(table).associateBy(key)
        val there = theirs.rows(table).associateBy(key)
        val latest = compareBy<Row>(stamp, { row -> row.filterKeys { it != without }.toSortedMap().values.joinToString("|") })
        for (id in here.keys + there.keys) {
            val own = here[id]
            val best = listOfNotNull(own, there[id]).maxWith(latest)
            val mark = marks[kind to id]
            when {
                mark?.isGone == true && stamp(best) <= mark.at -> own?.let { mine.delete("`$table`", where(table), keys(table, it)) }
                else -> {
                    if (mark?.isGone == true) marks[kind to id] = Mark(stamp(best), isGone = false)
                    if (best !== own) {
                        put(table, best - setOfNotNull(without), own)
                        results.merge(table, 1, Int::plus)
                    }
                }
            }
        }
    }

    /** What the player has practised and learned, and what the engine has found. */
    private fun learned() {
        val games = mine.rows("games").associate { it.text("id") to it.text("moves") }
        reviews(games)
        union("warnings", games)
        better("hints", games, compareBy { it.long("step") })
        union("attempts", games, natural = listOf("game_id", "ply", "at"), without = "id")
        union("looks", games)
        // By now every attempt of both is here.
        val own = mine.rows("attempts").groupBy(::place).mapValues { (_, all) -> all.maxOf { it.long("at") } }
        val before = theirs.rows("attempts").groupBy(::place).mapValues { (_, all) -> all.maxOf { it.long("at") } }
        practice(games, own, before)
        union("tries", natural = listOf("task", "topic", "at"), without = "id")
        better("topics", order = compareBy({ it.long("times") }, { it.long("last_at") }))
        lessons()
    }

    private fun place(row: Row) = row.text("game_id") to row.long("ply")

    private fun reviews(games: Map<String, String>) {
        val here = mine.rows("reviews").associateBy { it.text("game_id") }
        for (other in theirs.rows("reviews")) {
            val id = other.text("game_id")
            val moves = games[id] ?: continue
            val order = compareBy<Row>({ it.text("moves") == moves }, { it.long("read_as") }, { it.text("evaluations") })
            val own = here[id]
            if (own != null && order.compare(other, own) <= 0) continue
            put("reviews", other, own)
            // Worked out from the review, so they come with it.
            for (table in listOf("findings", "observations")) {
                mine.delete(table, "game_id = ?", arrayOf(id))
                for (row in theirs.rows(table, "game_id = ?", id)) put(table, row, null)
            }
        }
    }

    /** Whoever has tried it last knows when it comes back. Before the merge, that is: [all] has the attempts of both. */
    private fun practice(games: Map<String, String>, all: Map<Pair<String, Long>, Long>, there: Map<Pair<String, Long>, Long>) {
        val here = mine.rows("practice").associateBy(::place)
        for (other in theirs.rows("practice")) {
            val place = place(other)
            if (place.first !in games) continue
            val own = here[place]
            val isLater = there[place] != null && there[place] == all[place]
            val order = compareBy<Row>({ it.long("due_at") }, { it.long("stage") })
            val wasLastHere = own != null && place in triedHere && triedHere[place] == all[place]
            if (own == null || (if (isLater && wasLastHere || !isLater && !wasLastHere) order.compare(other, own) > 0 else isLater)) put("practice", other, own)
        }
    }

    /** The last attempt of each exercise on this device, before anything came from the other. */
    private val triedHere: Map<Pair<String, Long>, Long> = mine.rows("attempts").groupBy(::place).mapValues { (_, all) -> all.maxOf { it.long("at") } }

    private fun lessons() {
        fun Row.last() = maxOf(this["revised_at"] as Long? ?: 0, this["learned_at"] as Long? ?: 0)
        val order = compareBy<Row>({ it.last() }, { it["due_at"] as Long? ?: 0 }, { it["stage"] as Long? ?: -1 }, { it.long("step") }, { it["learned_at"] as Long? ?: 0 })
        val here = mine.rows("lessons").associateBy { it.text("lesson") }
        for (other in theirs.rows("lessons")) {
            val own = here[other.text("lesson")]
            val best = if (own == null || order.compare(other, own) > 0) other else own
            val first = listOfNotNull(own?.get("learned_at") as Long?, other["learned_at"] as Long?).minOrNull()
            val merged = best + ("learned_at" to first)
            if (merged == own) continue
            put("lessons", merged, own)
            if (own?.get("learned_at") == null && first != null) results.merge("lessons", 1, Int::plus)
        }
    }

    /** Everything that either of the two has. [natural] tells rows apart where the key was only counted up. */
    private fun union(table: String, games: Map<String, String>? = null, natural: List<String> = KEYS.getValue(table), without: String? = null) {
        val known = mine.rows(table).mapTo(HashSet()) { row -> natural.map { row[it] } }
        for (row in theirs.rows(table)) {
            if (games != null && row.text("game_id") !in games) continue
            if (known.add(natural.map { row[it] })) put(table, row - setOfNotNull(without), null)
        }
    }

    private fun better(table: String, games: Map<String, String>? = null, order: Comparator<Row>) {
        val keys = KEYS.getValue(table)
        val here = mine.rows(table).associateBy { row -> keys.map { row[it] } }
        for (row in theirs.rows(table)) {
            if (games != null && row.text("game_id") !in games) continue
            val own = here[keys.map { row[it] }]
            if (own == null || order.compare(row, own) > 0) put(table, row, own)
        }
    }

    /** Replacing a row would delete what refers to it, so an old one is changed instead. */
    private fun put(table: String, row: Row, old: Row?) {
        val values = ContentValues(row.size)
        for ((name, value) in row) when (value) {
            null -> values.putNull("`$name`")
            is Long -> values.put("`$name`", value)
            is Double -> values.put("`$name`", value)
            is ByteArray -> values.put("`$name`", value)
            else -> values.put("`$name`", value as String)
        }
        if (old == null) mine.insert(table, SQLiteDatabase.CONFLICT_ABORT, values) else mine.update(table, SQLiteDatabase.CONFLICT_ABORT, values, where(table), keys(table, old))
    }

    private fun where(table: String) = KEYS.getValue(table).joinToString(" AND ") { "`$it` = ?" }
    private fun keys(table: String, row: Row): Array<Any?> = KEYS.getValue(table).map { row[it] }.toTypedArray()

    companion object {
        private val KEYS = mapOf(
            "games" to listOf("id"), "notes" to listOf("id"), "repertoire" to listOf("side", "line"), "journal" to listOf("id"), "ratings" to listOf("id"),
            "reviews" to listOf("game_id"), "warnings" to listOf("game_id", "ply", "position"), "hints" to listOf("game_id", "ply"), "practice" to listOf("game_id", "ply"),
            "looks" to listOf("game_id"), "topics" to listOf("topic"), "lessons" to listOf("lesson"), "attempts" to listOf("id"), "tries" to listOf("id"),
        )

        /** What is known about the player, apart from the games themselves; see [ReviewRepository.forgetPlayer]. */
        private val LEARNED = listOf("practice", "attempts", "topics", "lessons", "tries", "looks", "twin", "reviews", "findings", "observations", "warnings", "hints")

        /** What both devices have in common after a merge, without numbers that each counts for itself and without what can be worked out. */
        private val SHARED = mapOf(
            "games" to null, "notes" to null, "repertoire" to null, "journal" to null, "ratings" to "id", "deletions" to null, "reviews" to null, "warnings" to null,
            "hints" to null, "practice" to null, "attempts" to "id", "topics" to null, "lessons" to null, "tries" to "id",
        )

        /** The same on two devices that have nothing to tell each other. */
        fun fingerprint(database: SupportSQLiteDatabase): String {
            val digest = MessageDigest.getInstance("SHA-256")
            for ((table, without) in SHARED) {
                digest.update("#$table\n".toByteArray())
                database.rows(table).map { row -> row.filterKeys { it != without }.toSortedMap().entries.joinToString("\u0000") }.sorted().forEach { digest.update("$it\n".toByteArray()) }
            }
            return digest.digest().joinToString("") { "%02x".format(it) }
        }

        fun lineKey(side: String, line: String) = "$side|$line"
        fun ratingKey(source: String, value: Long, at: Long) = "$at|$value|$source"
    }
}

private fun Row.text(name: String) = this[name] as String
private fun Row.long(name: String) = this[name] as Long

private fun SupportSQLiteDatabase.rows(table: String, where: String? = null, vararg values: Any?): List<Row> =
    query("SELECT * FROM `$table`" + if (where == null) "" else " WHERE $where", values).use { rows ->
        buildList(rows.count) {
            while (rows.moveToNext()) add(
                (0 until rows.columnCount).associate { column ->
                    rows.getColumnName(column) to when (rows.getType(column)) {
                        Cursor.FIELD_TYPE_NULL -> null
                        Cursor.FIELD_TYPE_INTEGER -> rows.getLong(column)
                        Cursor.FIELD_TYPE_FLOAT -> rows.getDouble(column)
                        Cursor.FIELD_TYPE_BLOB -> rows.getBlob(column)
                        else -> rows.getString(column)
                    }
                },
            )
        }
    }
