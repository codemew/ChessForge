package com.chessforge.engine

/** The parts of the Universal Chess Interface that ChessForge reads. */
internal sealed interface UciMessage {
    data class Name(val value: String) : UciMessage
    data object UciOk : UciMessage
    data object ReadyOk : UciMessage

    data class Info(val depth: Int, val rank: Int, val score: Score, val variation: List<String>) : UciMessage

    /** [move] is null when the engine has no legal move to offer. */
    data class BestMove(val move: String?) : UciMessage

    data object Other : UciMessage

    companion object {
        fun parse(line: String): UciMessage {
            val words = line.trim().split(Regex("\\s+"))
            return when (words[0]) {
                "id" -> if (words.getOrNull(1) == "name") Name(words.drop(2).joinToString(" ")) else Other
                "uciok" -> UciOk
                "readyok" -> ReadyOk
                "bestmove" -> BestMove(words.getOrNull(1)?.takeUnless { it == "(none)" || it == "0000" })
                "info" -> parseInfo(words) ?: Other
                else -> Other
            }
        }

        private fun parseInfo(words: List<String>): Info? {
            var depth: Int? = null
            var rank = 1
            var score: Score? = null
            var index = 1
            while (index < words.size) {
                when (words[index]) {
                    "string" -> return null
                    "depth" -> depth = words.getOrNull(++index)?.toIntOrNull()
                    "multipv" -> rank = words.getOrNull(++index)?.toIntOrNull() ?: return null
                    "score" -> {
                        val kind = words.getOrNull(++index)
                        val value = words.getOrNull(++index)?.toIntOrNull() ?: return null
                        // A bound only says "at least" or "at most"; the exact score follows separately.
                        if (words.getOrNull(index + 1) in setOf("lowerbound", "upperbound")) return null
                        score = when (kind) {
                            "cp" -> Score.Centipawns(value)
                            "mate" -> Score.Mate(value)
                            else -> return null
                        }
                    }
                    "pv" -> {
                        val variation = words.drop(index + 1)
                        if (depth == null || score == null || variation.isEmpty()) return null
                        return Info(depth, rank, score, variation)
                    }
                }
                index++
            }
            return null
        }
    }
}
