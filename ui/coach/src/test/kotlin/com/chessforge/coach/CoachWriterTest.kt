package com.chessforge.coach

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.chessforge.analysis.Advice
import com.chessforge.analysis.Cause
import com.chessforge.analysis.Evaluated
import com.chessforge.analysis.Line
import com.chessforge.analysis.MoveReview
import com.chessforge.analysis.Threat
import com.chessforge.board.BoardMarks.Mark
import com.chessforge.board.MoveNotation
import com.chessforge.chess.Fen
import com.chessforge.chess.Move
import com.chessforge.chess.Position
import com.chessforge.chess.Square
import com.chessforge.engine.EngineLine
import com.chessforge.engine.Score
import com.google.common.truth.Truth.assertThat
import com.google.common.truth.Truth.assertWithMessage
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class CoachWriterTest {

    private val resources = ApplicationProvider.getApplicationContext<Context>().resources
    private fun writer(detail: Detail = Detail.STANDARD, notation: MoveNotation = MoveNotation.LETTERS) = CoachWriter(resources, notation, detail)

    private fun moves(text: String) = text.split(' ').map(Move::parseUci)
    private fun cp(value: Int, line: String, depth: Int = 18) = EngineLine(Score.Centipawns(value), depth, moves(line))
    private fun mate(count: Int, line: String) = EngineLine(Score.Mate(count), 20, moves(line))
    private fun square(name: String) = Square.parse(name)
    private fun evaluated(position: Position, vararg lines: EngineLine) = Evaluated.of(position, lines.toList())

    private fun review(fen: String, move: String, better: List<EngineLine>, answer: List<EngineLine>): MoveReview {
        val position = Fen.parse(fen)
        val played = Move.parseUci(move)
        return MoveReview.of(9, played, Evaluated.of(position, better), Evaluated.of(position.play(played), answer), null)
    }

    // White to move; Nc7+ forks king and rook.
    private val fork = Fen.parse("r3k3/ppp2ppp/8/3N4/8/8/PPP2PPP/4K3 w q - 0 1")
    private val forkAdvice = Advice(evaluated(fork, cp(500, "d5c7 e8d7 c7a8 h7h6"), cp(120, "e1e2 e8d7")), null, null)

    @Test
    fun `the first step of a hint gives nothing away`() {
        val hint = writer().hint(forkAdvice, 1)
        assertThat(hint.paragraphs).containsExactly("There is something here for you. Which checks and captures do you have?")
        assertThat(hint.marks.arrows).isEmpty()
        assertThat(hint.marks.rings).isEmpty()
    }

    @Test
    fun `the second step points without naming the move`() {
        val hint = writer().hint(forkAdvice, 2)
        assertThat(hint.paragraphs).containsExactly(
            "Look for one move that attacks two things at once.",
            "The move to find is made by the knight on d5.",
        )
        assertThat(hint.marks.arrows).isEmpty()
        assertThat(hint.marks.rings).containsExactly(square("d5"), Mark.FOCUS, square("e8"), Mark.FOCUS, square("a8"), Mark.FOCUS)
        assertThat(hint.toString()).doesNotContain("Nxc7")
    }

    @Test
    fun `the third step explains the move, the reply and the alternatives`() {
        val hint = writer().hint(forkAdvice, 3)
        assertThat(hint.title).isEqualTo("Best: Nxc7+")
        assertThat(hint.paragraphs).containsExactly(
            "It wins a rook and 1 pawn. The knight on c7 attacks the king on e8 and the rook on a8 at once.",
            "The strongest reply is Kd7. Play could go on 1. Nxc7+ Kd7 2. Nxa8 h6.",
            "Ke2 wins less.",
            "After that White is winning.",
        ).inOrder()
        assertThat(hint.marks.arrows).containsExactly(Move.parseUci("d5c7"), Mark.GOOD)
    }

    @Test
    fun `more detail means longer lines and numbers, less means fewer words`() {
        val simple = writer(Detail.SIMPLE).hint(forkAdvice, 3)
        val expert = writer(Detail.EXPERT).hint(forkAdvice, 3)
        assertThat(simple.paragraphs.joinToString(" ")).doesNotContain("reply")
        assertThat(expert.paragraphs).contains("The strongest reply is Kd7. Main line: 1. Nxc7+ Kd7 2. Nxa8 h6 (+5.0, depth 18).")
        assertThat(expert.paragraphs).contains("Ke2 wins less. 1. Ke2 Kd7 (+1.2).")
        assertThat(expert.paragraphs.last()).endsWith("After that White is winning (+5.0).")
    }

    @Test
    fun `figurines are used where the player asked for them`() {
        assertThat(writer(notation = MoveNotation.FIGURINES).hint(forkAdvice, 3).title).isEqualTo("Best: ♘xc7+")
    }

    @Test
    fun `a threat is named together with what it wins`() {
        // Black threatens to take the bishop on a4 with the pawn on b5.
        val position = Fen.parse("4k3/8/8/1p6/B7/8/7P/4K3 w - - 0 1")
        val passed = checkNotNull(position.passed())
        val threat = Threat(Line(passed, moves("b5a4 h2h4")), null)
        val advice = Advice(evaluated(position, cp(300, "a4b5 e8e7 b5c4 e7d6")), null, threat)
        val guide = writer().hint(Advice(evaluated(position, cp(20, "a4b3 e8e7 b3c2 e7d6")), null, threat), 2)
        assertThat(guide.paragraphs.first()).isEqualTo("The threat is bxa4, which would win a bishop.")
        assertThat(guide.marks.arrows).containsExactly(Move.parseUci("b5a4"), Mark.DANGER)
        assertThat(guide.marks.rings).containsEntry(square("a4"), Mark.DANGER)
        assertThat(writer().hint(advice, 3).paragraphs.first()).startsWith("It wins a pawn.")
        val saves = writer().hint(Advice(evaluated(position, cp(20, "a4b3 e8e7 b3c2 e7d6")), null, threat), 3)
        assertThat(saves.paragraphs.first())
            .isEqualTo("It deals with the threat of bxa4, which would win a bishop. It saves the bishop on a4.")
    }

    private val queenLost = review(
        "r1bqkbnr/pppp1ppp/2n5/4p3/4P3/2N2N2/PPPP1PPP/R1BQKB1R b KQkq - 3 3",
        "d8g5",
        better = listOf(cp(-20, "g8f6 f1b5 f8b4 e1g1")),
        answer = listOf(cp(900, "f3g5 g8f6 d2d3 d7d6")),
    )

    @Test
    fun `a warning asks first, then shows, then explains`() {
        assertThat(queenLost.cause).isEqualTo(Cause.LEFT_LOOSE)
        val look = writer().warning(queenLost, 1)
        assertThat(look.paragraphs).containsExactly("Qg5 may not be what you want.", "Is everything of yours still protected?").inOrder()
        assertThat(look.marks.arrows).isEmpty()

        val shown = writer().warning(queenLost, 2)
        assertThat(shown.paragraphs)
            .containsExactly("It puts the queen on g5, where Nxg5 takes it.", "The queen on g5 is not protected.").inOrder()
        assertThat(shown.marks.arrows).containsExactly(Move.parseUci("f3g5"), Mark.DANGER)
        assertThat(shown.toString()).doesNotContain("Nf6")

        val better = writer().warning(queenLost, 3)
        assertThat(better.title).isEqualTo("Better: Nf6")
        assertThat(better.paragraphs.first()).isEqualTo("It brings a knight into play.")
        assertThat(better.paragraphs[1]).isEqualTo("The strongest reply is Bb5. Play could go on 3… Nf6 4. Bb5 Bb4 5. O-O.")
    }

    @Test
    fun `a missed chance is not spelled out until the last step`() {
        val missed = review(
            fork.fen,
            "e1e2",
            better = listOf(cp(500, "d5c7 e8d7 c7a8 h7h6")),
            answer = listOf(cp(-100, "e8d7 a2a3")),
        )
        val shown = writer().warning(missed, 2)
        assertThat(shown.paragraphs).containsExactly(
            "Nothing is lost, but there was something to win.",
            "Look for one move that attacks two things at once.",
        ).inOrder()
        assertThat(shown.toString()).doesNotContain("Nxc7")
        assertThat(writer().warning(missed, 3).title).isEqualTo("Better: Nxc7+")
    }

    @Test
    fun `a review names the mistake, the punishment and the better move`() {
        val remark = writer().review(queenLost)
        assertThat(remark.title).isEqualTo("Qg5 is a serious mistake")
        assertThat(remark.paragraphs[0]).isEqualTo("It puts the queen on g5, where Nxg5 takes it. The queen on g5 is not protected.")
        assertThat(remark.paragraphs[1]).isEqualTo("Better was Nf6. It brings a knight into play.")
        assertThat(remark.marks.arrows).containsExactly(Move.parseUci("f3g5"), Mark.DANGER, Move.parseUci("g8f6"), Mark.GOOD)
    }

    @Test
    fun `mates are counted for whoever gives them`() {
        val scholar = "r1bqkbnr/pppp1ppp/2n5/4p2Q/2B1P3/8/PPPP1PPP/RNB1K1NR b KQkq - 3 3"
        val allowed = review(scholar, "g8f6", listOf(cp(0, "g7g6 h5f3 g8f6 g1e2")), listOf(mate(1, "h5f7")))
        assertThat(writer().review(allowed).paragraphs[0]).startsWith("It allows Qxf7#, checkmate.")
        val given = review(
            "r1bqkb1r/pppp1ppp/2n2n2/4p2Q/2B1P3/8/PPPP1PPP/RNB1K1NR w KQkq - 4 4",
            "h5f7",
            listOf(mate(1, "h5f7")),
            emptyList(),
        )
        val remark = writer().review(given)
        assertThat(remark.title).isEqualTo("Qxf7# is the best move")
        assertThat(remark.paragraphs).containsExactly("It is checkmate.")
        val missed = review(
            "r1bqkb1r/pppp1ppp/2n2n2/4p2Q/2B1P3/8/PPPP1PPP/RNB1K1NR w KQkq - 4 4",
            "b1c3",
            listOf(mate(1, "h5f7")),
            listOf(cp(300, "f6h5 c4f7 e8f7 g1f3")),
        )
        assertThat(writer().review(missed).paragraphs[0]).isEqualTo("It misses Qxf7#, checkmate.")
    }

    @Test
    fun `positional slips are described by how the balance changes`() {
        val slip = review(
            "rnbqkbnr/pppppppp/8/8/4P3/8/PPPP1PPP/RNBQKBNR b KQkq e3 0 1",
            "g7g5",
            listOf(cp(-30, "e7e5 g1f3 b8c6 f1b5")),
            listOf(cp(150, "d2d4 h7h6 b1c3 d7d6")),
        )
        assertThat(slip.cause).isEqualTo(Cause.OPENING_CHOICE)
        assertThat(writer().review(slip).paragraphs[0])
            .isEqualTo("No material is lost, but before the move the position is about even, and now White is clearly better. Afterwards the pieces see much less of the board.")
    }

    /** `Bd2`, after which the pawn on d4 loses both its neighbours. */
    @Test
    fun `a quiet mistake is explained by what can be seen on the board`() {
        val fen = "r1bq1rk1/pp2bppp/2n1pn2/2pp4/2PP4/2N1PN2/PP2BPPP/R1BQ1RK1 w - - 0 8"
        val slip = review(fen, "c1d2", listOf(cp(60, "d4c5 e7c5 c4d5 e6d5 h2h3 h7h6")), listOf(cp(40, "c5d4 e3d4 d5c4 e2c4 h7h6")))
        val remark = writer().review(slip)
        assertThat(remark.paragraphs.first()).endsWith("It leads to a lonely pawn on d4, with no neighbour to protect it.")
        assertThat(remark.marks.rings).containsExactly(square("d4"), Mark.DANGER)
    }

    @Test
    fun `the second step shows who attacks a piece and who protects it`() {
        // The bishop on c4 is attacked by the queen and protected by nobody.
        val start = Fen.parse("4k3/8/8/2q5/2B5/8/PPP2PPP/4K3 w - - 0 1")
        val marks = writer().hint(Advice(evaluated(start, cp(20, "c4b3"), cp(-300, "h2h3")), null, null), 2).marks
        assertThat(marks.arrows).containsExactly(Move.parseUci("c5c4"), Mark.DANGER)
        // A pawn takes a knight, whoever takes back.
        val guarded = Fen.parse("4k3/8/8/3p4/2N5/1P6/P1P2PPP/4K3 w - - 0 1")
        val both = writer().hint(Advice(evaluated(guarded, cp(20, "c4e5"), cp(-300, "h2h3")), null, null), 2).marks
        assertThat(both.arrows.filterValues { it == Mark.GOOD }.keys).containsExactly(Move.parseUci("b3c4"))
        assertThat(both.arrows.filterValues { it == Mark.DANGER }.keys).containsExactly(Move.parseUci("d5c4"))
    }

    @Test
    fun `every cause and question has its words at every depth`() {
        for (detail in Detail.entries) for (step in 1..3) for (review in listOf(queenLost)) {
            val texts = writer(detail).warning(review, step).run { paragraphs + title } + writer(detail).hint(forkAdvice, step).run { paragraphs + title }
            for (text in texts) {
                assertWithMessage("$detail $step").that(text).doesNotContain("%")
                assertThat(text).isNotEmpty()
            }
        }
    }
}
