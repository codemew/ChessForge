package com.chessforge.vision

import kotlin.math.abs
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sqrt

/**
 * Where the 64 squares of a board are in a picture.
 *
 * @property corners clockwise as they are seen. The first is the corner of a dark square, as a1 and h8 are.
 * @property certainty from 0 to 1, where a board without pieces in good light has about 1.
 */
class FoundBoard(val corners: List<Spot>, val certainty: Double)

/**
 * Finds a chessboard by the 49 places where four of its squares meet.
 *
 * They are easy to recognise whatever the colours are, and need not all be seen: beginning with a clear one, a grid grows from
 * neighbour to neighbour, each time where the next has to be. How the grid lies on the board is decided by its colours, which
 * alternate up to the edge and not beyond.
 */
object BoardFinder {
    /** In so many pixels there is room for everything that matters, and the search stays quick. */
    private const val SIDE = 1_000.0
    private const val SEEDS = 60
    private const val FEWEST = 9
    private const val PLENTY = 40

    /** A picture made small enough to search. */
    private class View(photo: Photo) {
        val scale = min(1.0, SIDE / max(photo.width, photo.height))
        private val small = photo.planes.map { it.shrunk(scale) }
        val brightness = Plane(small[0].width, small[0].height, FloatArray(small[0].values.size) { 0.299f * small[0].values[it] + 0.587f * small[1].values[it] + 0.114f * small[2].values[it] })
        val colors = Colors(small.map { it.blurred(1.0) })

        /** Clockwise, beginning with a dark square, and as large as in the photo. */
        fun ordered(plan: Projection): List<Spot>? {
            var corners = CORNERS.map { (x, y) -> plan.map(x, y) }
            if (area(corners) < 0) corners = corners.reversed()
            val onBoard = Projection.fit(CORNERS, corners) ?: return null
            if (colors.fit(onBoard)?.second == true) corners = corners.drop(1) + corners.take(1)
            return corners.map { Spot(it.x / scale, it.y / scale) }
        }
    }

    fun find(photo: Photo): FoundBoard? {
        val view = View(photo)
        val colors = view.colors
        var best: Placed? = null
        for (sigma in doubleArrayOf(2.0, 1.3, 3.2)) {
            val grid = largestGrid(crossings(view.brightness, sigma)) ?: continue
            for (placed in placements(grid, colors)) if (best == null || placed.worth > best.worth) best = placed
            if (best != null && best.fit > 0.5 && best.grid.size >= 30) break
        }
        val found = best?.takeIf { it.fit > 0.12 } ?: return null
        val plan = precise(found) ?: return null
        return view.ordered(plan)?.let { FoundBoard(it, ((found.fit - 0.1) / 0.65).coerceIn(0.0, 1.0)) }
    }

    /** Somebody has put the corners roughly where they are. Takes them to where the squares really end, if that can be seen. */
    fun refined(photo: Photo, corners: List<Spot>): List<Spot> {
        require(corners.size == 4)
        val view = View(photo)
        var plan = Projection.fit(CORNERS, corners.map { Spot(it.x * view.scale, it.y * view.scale) }) ?: return corners
        val all = crossings(view.brightness, 2.0) + crossings(view.brightness, 1.3)
        // From the middle outwards: there the error is smallest, and each step makes it smaller further out.
        for (reach in doubleArrayOf(1.5, 2.5, 3.0, 3.0)) {
            val pairs = (1..7).flatMap { x -> (1..7).map { y -> Spot(x.toDouble(), y.toDouble()) } }.filter { max(abs(it.x - 4), abs(it.y - 4)) <= reach }.mapNotNull { at ->
                val place = plan.map(at.x, at.y)
                val size = distance(plan.map(at.x + 1, at.y), place)
                all.minByOrNull { hypot(it.x - place.x, it.y - place.y) }?.takeIf { hypot(it.x - place.x, it.y - place.y) < 0.4 * size }?.let { at to Spot(it.x, it.y) }
            }
            if (pairs.size < 7) return view.ordered(plan) ?: corners
            plan = Projection.fit(pairs.map { it.first }, pairs.map { it.second }) ?: return corners
        }
        return view.ordered(plan) ?: corners
    }

    private fun precise(found: Placed): Projection? {
        val first = Projection.fit(found.grid.map { it.first }, found.grid.map { it.second }) ?: return null
        // A cloth has folds and a lens bends lines, but a crossing that is far off is something else.
        val near = found.grid.filter { (on, seen) -> first.map(on.x, on.y).let { hypot(it.x - seen.x, it.y - seen.y) } < 2.5 }
        return if (near.size >= 12) Projection.fit(near.map { it.first }, near.map { it.second }) else first
    }

    private fun area(corners: List<Spot>) = corners.indices.sumOf { i -> corners[i].let { a -> corners[(i + 1) % 4].let { b -> a.x * b.y - b.x * a.y } } }

    /** One way in which a grid may lie on a board: its crossings by their place on the board, whether the colours agree, and both together. */
    private class Placed(val grid: List<Pair<Spot, Spot>>, val fit: Double, val worth: Double)

    private fun placements(grid: Map<Cell, Crossing>, colors: Colors): List<Placed> {
        val cells = grid.keys.toList()
        val plan = Projection.fit(cells.map { Spot(it.column.toDouble(), it.row.toDouble()) }, cells.map { grid.getValue(it).let { c -> Spot(c.x, c.y) } }) ?: return emptyList()
        val columns = cells.minOf { it.column } - 3..cells.maxOf { it.column } - 3
        val rows = cells.minOf { it.row } - 3..cells.maxOf { it.row } - 3
        return columns.flatMap { a -> rows.map { b -> a to b } }.mapNotNull { (a, b) ->
            // Crossing a of the grid is the first one inside the board, one square from its edge.
            val inside = cells.filter { it.column in a until a + 7 && it.row in b until b + 7 }
            if (inside.size < 8) return@mapNotNull null
            val fit = colors.fit(plan.movedBy(a - 1, b - 1))?.first ?: return@mapNotNull null
            Placed(inside.map { Spot(it.column - a + 1.0, it.row - b + 1.0) to grid.getValue(it).let { c -> Spot(c.x, c.y) } }, fit, fit + 0.3 * inside.size / 49)
        }
    }

    // --- The grid ---

    private data class Cell(val column: Int, val row: Int)

    private fun largestGrid(all: List<Crossing>): Map<Cell, Crossing>? {
        if (all.size < FEWEST) return null
        val tried = HashSet<Crossing>()
        var best: Map<Cell, Crossing> = emptyMap()
        for (seed in all.sortedByDescending { it.clarity }.take(SEEDS)) {
            if (seed in tried) continue
            val grid = gridFrom(seed, all)
            tried += if (grid.size >= 6) grid.values else listOf(seed)
            if (grid.size > best.size) best = grid
            if (best.size >= PLENTY) break
        }
        return best.takeIf { it.size >= FEWEST }
    }

    private fun gridFrom(seed: Crossing, all: List<Crossing>): Map<Cell, Crossing> {
        // At the next crossing light and dark have changed places.
        val near = all.filter { it !== seed }.sortedBy { hypot(it.x - seed.x, it.y - seed.y) }.take(13).filter { it.isOpposite(seed, 1.9) }.take(7)
        var best: Map<Cell, Crossing> = emptyMap()
        for ((i, one) in near.withIndex()) for (other in near.drop(i + 1)) {
            val cross = (one.x - seed.x) * (other.y - seed.y) - (one.y - seed.y) * (other.x - seed.x)
            val a = hypot(one.x - seed.x, one.y - seed.y)
            val b = hypot(other.x - seed.x, other.y - seed.y)
            if (abs(cross) < 0.35 * a * b || a / b !in 0.3..3.3) continue
            val grid = if (cross > 0) grown(seed, one, other, all) else grown(seed, other, one, all)
            if (grid.size > best.size) best = grid
        }
        return best
    }

    /** Lets a grid grow for as long as there is a crossing where the next one has to be. */
    private fun grown(seed: Crossing, right: Crossing, below: Crossing, all: List<Crossing>): Map<Cell, Crossing> {
        val grid = linkedMapOf(Cell(0, 0) to seed)
        val used = hashSetOf(seed)
        var plan = Projection(doubleArrayOf(right.x - seed.x, below.x - seed.x, seed.x, right.y - seed.y, below.y - seed.y, seed.y, 0.0, 0.0, 1.0))
        repeat(14) {
            val before = grid.size
            val next = grid.keys.flatMap { (c, r) -> listOf(Cell(c + 1, r), Cell(c - 1, r), Cell(c, r + 1), Cell(c, r - 1)) }.distinct().filter { it !in grid }
            val columns = grid.keys.minOf { it.column }..grid.keys.maxOf { it.column }
            val rows = grid.keys.minOf { it.row }..grid.keys.maxOf { it.row }
            val found = next.mapNotNull { cell ->
                // Nine lines: seven inside, and the two edges, where a border can look like another square.
                if (columns.last - cell.column > 8 || cell.column - columns.first > 8 || rows.last - cell.row > 8 || cell.row - rows.first > 8) return@mapNotNull null
                val place = plan.map(cell)
                val size = min(distance(plan.map(Cell(cell.column + 1, cell.row)), place), distance(plan.map(Cell(cell.column, cell.row + 1)), place))
                if (size !in 4.0..400.0) return@mapNotNull null
                val nearest = all.minBy { hypot(it.x - place.x, it.y - place.y) }
                val fits = hypot(nearest.x - place.x, nearest.y - place.y) < 0.22 * size && nearest.isOpposite(seed, 1.57) == ((cell.column + cell.row) % 2 != 0)
                if (fits && used.add(nearest)) cell to nearest else null
            }
            if (found.isEmpty()) return grid
            grid += found
            if (grid.size >= 6) {
                val cells = grid.keys.toList()
                plan = Projection.fit(cells.map { Spot(it.column.toDouble(), it.row.toDouble()) }, cells.map { grid.getValue(it).let { c -> Spot(c.x, c.y) } }) ?: return grid
                val size = cells.take(12).map { distance(plan.map(Cell(it.column + 1, it.row)), plan.map(it)) }.sorted().let { it[it.size / 2] }
                for (cell in cells) {
                    val seen = grid.getValue(cell)
                    val place = plan.map(cell)
                    if (cell != Cell(0, 0) && hypot(seen.x - place.x, seen.y - place.y) > 0.25 * size) used -= grid.remove(cell)!!
                }
            }
            if (grid.size == before) return grid
        }
        return grid
    }

    private fun Projection.map(cell: Cell) = map(cell.column.toDouble(), cell.row.toDouble())
    private fun distance(a: Spot, b: Spot) = hypot(a.x - b.x, a.y - b.y)

    // --- The colours ---

    /** Spots of a square at which its colour can be seen. Most are near the edge, as a piece mostly stands in the middle. */
    private val LOOKS = doubleArrayOf(0.12, 0.3, 0.5, 0.7, 0.88).let { at ->
        at.flatMap { x -> at.map { y -> Spot(x, y) } }.filter { max(abs(it.x - 0.5), abs(it.y - 0.5)) > 0.3 || it == Spot(0.5, 0.5) }
    }
    private val CORNERS = listOf(Spot(0.0, 0.0), Spot(8.0, 0.0), Spot(8.0, 8.0), Spot(0.0, 8.0))

    private class Colors(private val planes: List<Plane>) {
        private val width = planes[0].width
        private val height = planes[0].height

        /** What is seen at every [LOOKS] of a square, or null for those outside the picture. */
        private fun seen(plan: Projection, column: Int, row: Int): List<FloatArray?> = LOOKS.map { (x, y) ->
            val (px, py) = plan.map(column + x, row + y)
            if (px < 0 || py < 0 || px > width - 1 || py > height - 1) null else FloatArray(3) { planes[it].at(px, py) }
        }

        /** How well 64 squares in these places alternate, and the row at the edge that does so worst; and whether the first of them is light. Null if there are no two colours. */
        fun fit(plan: Projection): Pair<Double, Boolean>? {
            val squares = Array(8) { row -> Array(8) { column -> seen(plan, column, row) } }
            val (even, odd) = (0..1).map { parity ->
                val inner = (1..6).flatMap { r -> (1..6).filter { (it + r) % 2 == parity }.flatMap { squares[r][it] } }.filterNotNull()
                if (inner.size < 40) return null
                FloatArray(3) { color -> inner.map { it[color] }.sorted().let { it[it.size / 2] } }
            }
            val gap = distance(even, odd)
            if (gap < 0.06) return null
            val right = Array(8) { row ->
                DoubleArray(8) { column ->
                    val (own, other) = if ((row + column) % 2 == 0) even to odd else odd to even
                    squares[row][column].map { color ->
                        if (color == null) return@map -0.5
                        val a = distance(color, own)
                        val b = distance(color, other)
                        // What has neither of the two colours, such as a piece, says nothing.
                        ((b - a) / gap * 1.5).coerceIn(-1.0, 1.0) * (2 - 1.6 * min(a, b) / gap).coerceIn(0.0, 1.0)
                    }.average()
                }
            }
            val edges = listOf(right[0].average(), right[7].average(), right.map { it[0] }.average(), right.map { it[7] }.average())
            return 0.5 * right.map { it.average() }.average() + 0.5 * edges.min() to (even.sum() > odd.sum())
        }

        private fun distance(a: FloatArray, b: FloatArray): Double = sqrt((0..2).sumOf { ((a[it] - b[it]) * (a[it] - b[it])).toDouble() })
    }
}
