package nl.bartoostveen.aoc.days

import nl.bartoostveen.aoc.util.*

val day202605 = puzzle {
    val buttons = raw.trim().split(" ").map { it.drop(1).dropLast(1) }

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
    }.let { if (it > 9999) this else it }

    val numbers = hashSetOf<Int>()
    for (b1 in buttons) {
        for (b2 in buttons) {
            for (b3 in buttons) {
                numbers.add(0.handleButton(b1).handleButton(b2).handleButton(b3))
            }
        }
    }

    partOne = numbers.sum()
    partTwo =
        floodFill(0) { current -> buttons.map { current.handleButton(it) } }.sumOf { it.toLong() }
}
