package com.chessforge.vision

import com.chessforge.chess.Square
import com.google.common.truth.Truth.assertThat
import com.google.common.truth.Truth.assertWithMessage
import javax.imageio.ImageIO
import kotlinx.coroutines.runBlocking
import org.junit.Test

/** Rendered pictures of boards that were kept back when the network was trained. Made with tools/scenes.py, so they may be passed on. */
internal class Scene(val name: String, val photo: Photo, val field: String, val corners: List<Spot>) {
    companion object {
        fun all(): List<Scene> = checkNotNull(Scene::class.java.getResourceAsStream("/scenes/scenes.tsv")).bufferedReader().readLines().map { line ->
            val (name, field, corners) = line.split('\t')
            Scene(
                name, photo(ImageIO.read(Scene::class.java.getResourceAsStream("/scenes/$name"))), field,
                corners.split(' ').map { spot -> spot.split(',').let { Spot(it[0].toDouble(), it[1].toDouble()) } },
            )
        }
    }
}

class PhotoReaderTest {
    private val reader = PhotoReader.load()

    @Test
    fun `boards it has never seen are read from a picture, with few mistakes and those mostly marked`() = runBlocking {
        var wrong = 0
        var unmarked = 0
        for (scene in Scene.all()) {
            val reading = checkNotNull(reader.read(scene.photo, checkNotNull(BoardFinder.find(scene.photo)).corners))
            val arranged = (0..3).map(reading::arranged).minBy { found -> differences(found, scene).size }
            val differences = differences(arranged, scene)
            assertWithMessage("${scene.name}: $differences").that(differences.size).isAtMost(4)
            wrong += differences.size
            unmarked += differences.count { it !in arranged.unsure }
        }
        assertThat(wrong).isAtMost(2 * Scene.all().size)
        assertThat(unmarked).isAtMost(Scene.all().size)
    }

    private fun differences(found: Arrangement, scene: Scene): List<Square> = placed(scene.field).let { wanted -> Square.all.filter { found.pieces[it] != wanted[it] } }

    @Test
    fun `a square can be seen by itself, upright`() = runBlocking {
        val scene = Scene.all().first()
        val reading = checkNotNull(reader.read(scene.photo, checkNotNull(BoardFinder.find(scene.photo)).corners))
        val cut = reading.cutOut(Square.parse("e4"), reading.likelyTurn, 60)
        assertThat(cut.width to cut.height).isEqualTo(60 to 90)
        assertThat(cut.pixels.distinct().size).isAtLeast(20)
    }

    @Test
    fun `corners that are no board are refused`() = runBlocking {
        assertThat(reader.read(Photo(10, 10, IntArray(100)), List(4) { Spot(5.0, 5.0) })).isNull()
    }
}
