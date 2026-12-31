package com.chessforge.sound

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.google.common.truth.Truth.assertWithMessage
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class AloudTest {

    private val aloud = Aloud(ApplicationProvider.getApplicationContext<Context>().resources)

    @Test
    fun `moves are said the way people say them`() {
        for ((written, said) in listOf(
            "Nf3" to "knight to F3", "Bxc6+" to "bishop takes C6, check", "exd5" to "E takes D5", "e4" to "E4",
            "Nbd2" to "knight B to D2", "R1e2" to "rook 1 to E2", "Qh4xe1#" to "queen H4 takes E1, checkmate",
            "O-O" to "castles kingside", "O-O-O+" to "castles queenside, check", "e8=Q+" to "E8, queen, check", "bxa1=N" to "B takes A1, knight",
            "♘f3" to "knight to F3", "♝xb2" to "bishop takes B2", "Nxe5?!" to "knight takes E5",
            "1. e4 e5 2. Nf3" to "E4 E5 knight to F3", "12…Qd7" to "queen to D7", "3...Bc5" to "bishop to C5",
        )) assertWithMessage(written).that(aloud.of(written)).isEqualTo(said)
    }

    @Test
    fun `evaluations and results are said in words`() {
        for ((written, said) in listOf("+0.8" to "plus 0.8", "−1.25" to "minus 1.25", "#3" to "mate in 3", "1-0" to "White wins", "½-½" to "a draw")) {
            assertWithMessage(written).that(aloud.of(written)).isEqualTo(said)
        }
    }

    @Test
    fun `sentences stay sentences`() {
        for ((written, said) in listOf(
            "The bishop looks at f7." to "The bishop looks at F7.",
            "Play Nf3, then O-O." to "Play knight to F3, then castles kingside.",
            "A pawn on e5 would fork both knights!" to "A pawn on E5 would fork both knights!",
            "Two pawns for a knight, 3 points for a bishop." to "Two pawns for a knight, 3 points for a bishop.",
            "Is a king worth a queen? I’m sure he is." to "Is a king worth a queen? I’m sure he is.",
            "Mate in 2. Be quick." to "Mate in 2. Be quick.",
        )) assertWithMessage(written).that(aloud.of(written)).isEqualTo(said)
    }
}
