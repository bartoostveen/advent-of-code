package nl.bartoostveen.aoc.days

import nl.bartoostveen.aoc.util.*

val day202604 = puzzle {
    fun String.minInstructions(): Int {
        (1..length).forEach { l ->
            var possible = true
            for (rem in 0..<l) {
                var found: Char? = null
                var i = rem
                while (i < length) {
                    val c = this[i]
                    if (c != '?') {
                        if (found != null && found != c) {
                            possible = false
                            break
                        }
                        found = c
                    }
                    i += l
                }
                if (!possible) break
            }
            if (possible) return l
        }
        return length
    }

    partOne = lines.sumOf { it.minInstructions() }
    partTwo = lines.joinToString("").minInstructions()
}
