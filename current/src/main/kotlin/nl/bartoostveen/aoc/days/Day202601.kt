package nl.bartoostveen.aoc.days

import nl.bartoostveen.aoc.util.*

val day202601 = puzzle {
    fun solve(partOne: Boolean) = lines.groupingBy { it }
        .eachCount()
        .entries
        .let { entry ->
            if (partOne) entry.sortedByDescending { it.value }
            else entry.sortedBy { it.value }
        }
        .take(3)
        .map { it.key.toInt() }
        .product()

    partOne = solve(true)
    partTwo = solve(false)
}
