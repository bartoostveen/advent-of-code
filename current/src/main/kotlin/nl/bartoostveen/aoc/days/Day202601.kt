package nl.bartoostveen.aoc.days

import nl.bartoostveen.aoc.util.*

val day202601 = puzzle {
    fun solve(partOne: Boolean) = lines
        .groupingBy { it }
        .eachCount()
        .entries
        .sortedBy { it.value }
        .let { if (partOne) it.takeLast(3) else it.take(3) }
        .map { it.key.toLong() }
        .product()

    partOne = solve(true)
    partTwo = solve(false)
}
