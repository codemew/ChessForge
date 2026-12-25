package com.chessforge.chess

/** The set of castling moves still permitted by king and rook history. */
@JvmInline
value class CastlingRights private constructor(private val bits: Int) {

    fun allows(side: Side, kingSide: Boolean): Boolean = bits and bit(side, kingSide) != 0

    fun without(side: Side, kingSide: Boolean): CastlingRights = CastlingRights(bits and bit(side, kingSide).inv())

    fun without(side: Side): CastlingRights = without(side, kingSide = true).without(side, kingSide = false)

    fun with(side: Side, kingSide: Boolean): CastlingRights = CastlingRights(bits or bit(side, kingSide))

    /** The FEN castling field. */
    override fun toString(): String {
        if (bits == 0) return "-"
        return buildString {
            if (allows(Side.WHITE, true)) append('K')
            if (allows(Side.WHITE, false)) append('Q')
            if (allows(Side.BLACK, true)) append('k')
            if (allows(Side.BLACK, false)) append('q')
        }
    }

    companion object {
        val NONE = CastlingRights(0)
        val ALL = CastlingRights(15)

        private fun bit(side: Side, kingSide: Boolean): Int = 1 shl (side.ordinal * 2 + if (kingSide) 0 else 1)
    }
}
