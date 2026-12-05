package nl.bartoostveen.aoc.days

import nl.bartoostveen.aoc.util.*

val day202605 = puzzle {
    val buttons = raw.trim().split(" ").map { it.drop(1).dropLast(1) }

    val numbers = hashSetOf<Int>()
    fun Int.handleButton(button: String): Int = when {
        button.startsWith("/") -> this / (button.drop(1).toIntOrNull() ?: 0)
        button.startsWith("*") -> this * (button.drop(1).toIntOrNull() ?: 0)
        button == "oct" -> toString(8).toIntOrNull() ?: 0
        button == "bksp" -> toString().dropLast(1).toIntOrNull() ?: 0
        button.contains("->") -> {
            val (a, b) = button.split("->")
            toString().replace(a, b).toIntOrNull() ?: 0
        }

        else -> "${toString()}${button}".toIntOrNull() ?: 0
    }.coerceAtMost(9999)

    for (b1 in buttons) {
        for (b2 in buttons) {
            for (b3 in buttons) {
                var result = 0.handleButton(b1)
                result = result.handleButton(b2)
                result = result.handleButton(b3)
                numbers.add(result)
            }
        }
    }

    partOne = numbers.sum()
    partTwo =
        floodFill(0) { current -> buttons.map { current.handleButton(it) } }.sumOf { it.toLong() }
}
