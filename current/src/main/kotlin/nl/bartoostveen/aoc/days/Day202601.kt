package nl.bartoostveen.aoc.days

import nl.bartoostveen.aoc.util.*

val day202601 = puzzle {
    val sorted = numbers.grouping().eachCount().entries.sortedBy { it.value }.map { it.key }
    partOne = sorted.takeLast(3).product()
    partTwo = sorted.take(3).product()
}
