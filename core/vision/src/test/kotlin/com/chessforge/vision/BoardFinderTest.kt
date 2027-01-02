package com.chessforge.vision

import com.google.common.truth.Truth.assertThat
import com.google.common.truth.Truth.assertWithMessage
import kotlin.math.hypot
import kotlin.random.Random
import org.junit.Test

class BoardFinderTest {

    private fun off(found: List<Spot>, wanted: List<Spot>): Double {
        val size = (0..3).sumOf { distance(wanted[it], wanted[(it + 1) % 4]) } / 32
        // a1, h1, h8, a8 go round the other way, and may begin anywhere.
        return (0..3).minOf { turn -> (0..3).maxOf { distance(found[(turn - it + 8) % 4], wanted[it]) } } / size
    }

    private fun distance(a: Spot, b: Spot) = hypot(a.x - b.x, a.y - b.y)

    @Test
    fun `a board is found from any side, whatever its colours, and a dark corner comes first`() {
        for (scene in Scene.all()) {
            val board = checkNotNull(BoardFinder.find(scene.photo)) { scene.name }
            assertWithMessage(scene.name).that(off(board.corners, scene.corners)).isLessThan(0.1)
            assertWithMessage("${scene.name} begins with a1 or h8").that(listOf(0, 2).minOf { distance(board.corners[0], scene.corners[it]) }).isLessThan(20.0)
        }
    }

    @Test
    fun `where there is no board, none is found`() {
        val random = Random(1)
        assertThat(BoardFinder.find(Photo(400, 300, IntArray(120_000) { 0x808080 }))).isNull()
        assertThat(BoardFinder.find(Photo(400, 300, IntArray(120_000) { random.nextInt() }))).isNull()
        assertThat(BoardFinder.find(Photo(20, 5, IntArray(100) { it * 1000 }))).isNull()
        // Tiles of one colour with joints between them, as on many floors.
        assertThat(BoardFinder.find(Photo(600, 600, IntArray(360_000) { p -> if (p % 600 % 60 < 3 || p / 600 % 60 < 3) 0x777777 else 0xdddddd }))).isNull()
    }

    @Test
    fun `corners that were only put roughly where they are go to the right place`() {
        for (scene in Scene.all()) {
            val size = distance(scene.corners[0], scene.corners[1]) / 8
            val random = Random(7)
            // Clockwise from a1: a1, a8, h8, h1.
            val rough = listOf(0, 3, 2, 1).map { scene.corners[it] }.map { Spot(it.x + random.nextDouble(-0.35, 0.35) * size, it.y + random.nextDouble(-0.35, 0.35) * size) }
            assertWithMessage(scene.name).that(off(BoardFinder.refined(scene.photo, rough), scene.corners)).isLessThan(0.1)
        }
        // Where nothing can be seen they stay.
        val corners = listOf(Spot(10.0, 90.0), Spot(10.0, 10.0), Spot(90.0, 10.0), Spot(90.0, 90.0))
        assertThat(BoardFinder.refined(Photo(100, 100, IntArray(10_000)), corners)).hasSize(4)
    }

    @Test
    fun `a projection is found again from places it has made`() {
        val made = Projection(doubleArrayOf(90.0, 12.0, 300.0, -8.0, 70.0, 200.0, 0.02, 0.01, 1.0))
        val from = (0..8).flatMap { x -> (0..8).map { y -> Spot(x.toDouble(), y.toDouble()) } }
        val found = checkNotNull(Projection.fit(from, from.map { made.map(it.x, it.y) }))
        for (spot in from) assertThat(distance(found.map(spot.x, spot.y), made.map(spot.x, spot.y))).isLessThan(1e-6)
        // All in one line is no plane.
        assertThat(Projection.fit(List(5) { Spot(it.toDouble(), 0.0) }, List(5) { Spot(it.toDouble(), 0.0) })).isNull()
    }
}
