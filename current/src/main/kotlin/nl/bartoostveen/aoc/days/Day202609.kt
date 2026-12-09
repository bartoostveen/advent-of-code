package nl.bartoostveen.aoc.days

import nl.bartoostveen.aoc.util.*

val day202609 = puzzle {
    val grid = lines.toGrid()

    val connections = mapOf(
        '|' to setOf(Direction.UP, Direction.DOWN),
        '-' to setOf(Direction.LEFT, Direction.RIGHT),
        'F' to setOf(Direction.DOWN, Direction.RIGHT),
        '7' to setOf(Direction.DOWN, Direction.LEFT),
        'L' to setOf(Direction.UP, Direction.RIGHT),
        'J' to setOf(Direction.UP, Direction.LEFT),
    )

    val costs = mapOf(
        '|' to 2L,
        '-' to 3L,
        'F' to 5L,
        '7' to 7L,
        'L' to 11L,
        'J' to 13L,
    )

    val tiles = grid.points.filter { grid[it] != '#' }.toSet()

    fun possibilities(grid: Grid<Char>) = grid.points.associateWith { point ->
        when (val tile = grid[point]) {
            '#' -> setOf(emptySet())
            '.' -> connections.values.toSet()
            else -> setOf(connections.getValue(tile))
        }.toMutableSet()
    }.toMutableMap()

    fun propPossibilities(possible: MutableMap<Vec2i, MutableSet<Set<Direction>>>) {
        var changed = true
        while (changed) {
            changed = false

            possible.forEach { (point, options) ->
                Direction.sides.forEach { dir ->
                    val neighborOptions = possible[point + dir] ?: setOf(emptySet())
                    val valid =
                        options.filter { shape -> neighborOptions.any { s -> (dir in shape) == (dir.opposite in s) } }
                    if (valid.size != options.size) {
                        options.retainAll(valid.toSet())
                        changed = true
                    }
                }
            }
        }
    }

    fun solve(grid: Grid<Char>) = possibilities(grid).also { propPossibilities(it) }
        .entries.sumOf { (point, options) ->
            if (options.size != 1) return@sumOf 0L
            val tile = connections.entries.firstOrNull { it.value == options.single() }?.key
                ?: return@sumOf 0L
            val positionFactor = 1L + point.y + 1000L * point.x
            costs.getValue(tile) * positionFactor
        }

    fun search(
        possible: MutableMap<Vec2i, MutableSet<Set<Direction>>>
    ): MutableMap<Vec2i, MutableSet<Set<Direction>>>? {
        propPossibilities(possible)
        fun neighbors(point: Vec2i, forced: Boolean) = Direction.sides.mapNotNull { dir ->
            val other = point + dir
            val a = possible[point] ?: return@mapNotNull null
            val b = possible[other] ?: return@mapNotNull null
            val connected = if (forced) {
                a.all { dir in it } && b.all { dir.opposite in it }
            } else {
                a.any { dir in it } && b.any { dir.opposite in it }
            }
            other.takeIf { connected }
        }

        // every tile must still be reachable
        if (floodFill(tiles.first()) { neighbors(it, false) }.size != tiles.size) return null

        val visited = mutableSetOf<Vec2i>()
        for (point in tiles) {
            if (point in visited) continue
            val component = floodFill(point) { neighbors(it, true) }
            visited.addAll(component)
            if (
                component.size != tiles.size &&
                component.all { neighbors(it, true).size == 2 }
            ) return null
        }

        val next = possible.entries.filter { it.value.size > 1 }.minByOrNull { it.value.size }
            ?: return possible
        for (shape in next.value) {
            val copy = possible.mapValuesTo(mutableMapOf()) { it.value.toMutableSet() }
            copy.getValue(next.key).retainAll(setOf(shape))
            search(copy)?.let { return it }
        }
        return null
    }

    fun repair(grid: Grid<Char>): Grid<Char> {
        val repaired = grid.toMutableGrid()
        search(possibilities(grid))!!.forEach { (point, options) ->
            if (grid[point] == '#') return@forEach
            repaired[point] = connections.entries.first { it.value == options.single() }.key
        }
        return repaired
    }

    partOne = solve(grid)
    println("Part one was $partOne, part two may take around 30 seconds...")
    partTwo = solve(repair(grid))
}
