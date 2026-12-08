package nl.bartoostveen.aoc.days

import nl.bartoostveen.aoc.util.puzzle

val day202608 = puzzle {
    val params = lines.map { it.split(": ")[1] }
    val (seed, startS, lengthS) = params
    val start = startS.toLong()
    val length = lengthS.toInt()

    fun len(n: Long) = seed.length + n * (n + 1) / 2

    fun charAt(position: Long): Char {
        var index = position
        while (index > seed.length) {
            var low = 1L
            var high = 1L
            while (len(high) < index) {
                high *= 2
            }
            while (low < high) {
                val mid = (low + high) / 2
                if (len(mid) >= index) high = mid else low = mid + 1
            }
            index = 2 * low - (index - (seed.length + low * (low - 1) / 2))
        }
        return seed[index.toInt() - 1]
    }

    fun password(start: Long) = (0..<length).map { charAt(start + it) }.joinToString("")

    partOne = password(start)
    partTwo = password(start + 100_000_000_000_000L)
}
