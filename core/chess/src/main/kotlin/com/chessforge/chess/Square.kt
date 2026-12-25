package com.chessforge.chess

/** A board square. Index 0 is a1, 7 is h1, 63 is h8. */
@JvmInline
value class Square(val index: Int) : Comparable<Square> {
    init {
        require(index in 0..63) { "Square index out of range: $index" }
    }

    /** 0 for the a-file, 7 for the h-file. */
    val file: Int get() = index and 7

    /** 0 for the first rank, 7 for the eighth. */
    val rank: Int get() = index shr 3

    val fileLetter: Char get() = 'a' + file
    val rankDigit: Char get() = '1' + rank

    /** a1 is a dark square. */
    val isLight: Boolean get() = (file + rank) % 2 == 1

    override fun compareTo(other: Square): Int = index.compareTo(other.index)

    override fun toString(): String = "$fileLetter$rankDigit"

    companion object {
        val all: List<Square> = List(64) { Square(it) }

        fun of(file: Int, rank: Int): Square {
            require(file in 0..7 && rank in 0..7) { "No square at file=$file rank=$rank" }
            return Square(rank * 8 + file)
        }

        fun parse(name: String): Square =
            parseOrNull(name) ?: throw IllegalArgumentException("Not a square: '$name'")

        fun parseOrNull(name: String): Square? {
            if (name.length != 2) return null
            val file = name[0] - 'a'
            val rank = name[1] - '1'
            return if (file in 0..7 && rank in 0..7) of(file, rank) else null
        }
    }
}
