package nl.bartoostveen.aoc.days

import nl.bartoostveen.aoc.util.*

private const val waypoints = "roygbv"

val day202602 = puzzle {
    val insns = raw.trim().mapNotNull { ch -> waypoints.indexOf(ch).takeIf { it != -1 } }

    fun solve(partTwo: Boolean): Long {
        var cur = 0
        var total = 0L

        if (partTwo) {
            val counts = IntArray(waypoints.length).apply { insns.forEach { this[it]++ } }
            repeat(waypoints.length) {
                val dist = (waypoints.length downTo 1)
                    .firstOrNull { counts[(cur + it) % waypoints.length] > 0 } ?: return total
                val target = (cur + dist) % waypoints.length
                total += dist + (counts[target] - 1) * waypoints.length
                counts[target] = 0
                cur = target
            }
        } else insns.forEach { i ->
            total += if (i > cur) i - cur else waypoints.length - cur + i
            cur = i
        }

        return total
    }

    partOne = solve(false)
    partTwo = solve(true)
}
