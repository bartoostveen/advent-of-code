package nl.bartoostveen.aoc.days

import nl.bartoostveen.aoc.util.*

val day202603 = puzzle {
    val grid = lines.toGrid { it == '#' }
    partOne = grid.countCornerSquares()
    partTwo = grid.countCornerSquares(true)
}
