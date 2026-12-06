package nl.bartoostveen.aoc.util

import java.util.PriorityQueue

data class BFSResult<T>(val end: T?, val seen: Set<T>)

inline fun <T> bfs(
    initial: T,
    isEnd: (T) -> Boolean,
    neighbors: (T) -> Iterable<T>
): BFSResult<T> {
    val seen = hashSetOf(initial)
    val queue = queueOf(initial)

    queue.drain { next ->
        if (isEnd(next)) return BFSResult(next, seen)
        else neighbors(next).forEach { if (seen.add(it)) queue.add(it) }
    }

    return BFSResult(null, seen)
}

inline fun <T> floodFill(initial: T, neighbors: (T) -> Iterable<T>) =
    bfs(initial, { false }, neighbors).seen

data class BFSDistanceResult<T>(val original: BFSResult<T>, val dist: Int)

inline fun <T> bfsDistance(
    initial: T,
    isEnd: (T) -> Boolean,
    neighbors: (T) -> Iterable<T>
): BFSDistanceResult<T> {
    val queue = queueOf(initial to 0)
    val seen = hashSetOf(initial)

    queue.drain { [p, dist] ->
        if (isEnd(p)) return BFSDistanceResult(BFSResult(p, seen), dist)
        neighbors(p).forEach { if (seen.add(it)) queue.add(it to dist + 1) }
    }

    return BFSDistanceResult(BFSResult(null, seen), -1)
}

fun <T> Graph<T>.bfsDistance(start: T, end: T): BFSDistanceResult<T> =
    bfsDistance(start, { it == end }, { this[it] ?: emptyList() })

// https://en.wikipedia.org/wiki/Cramer%27s_rule#Explicit_formulas_for_small_systems
fun solve2x2(a: Long, b: Long, e: Long, c: Long, d: Long, f: Long): Pair<Long, Long>? {
    val det = a * d - b * c
    if (det == 0L) return null

    val detX = e * d - b * f
    val detY = a * f - e * c

    return Pair(detX / det, detY / det)
}

fun <T> Grid<T>.bfs(start: Vec2i, end: Vec2i, diagonals: Boolean = false) =
    bfs(start, { it == end }, diagonals)

fun <T> Grid<T>.bfsDistance(start: Vec2i, end: Vec2i, diagonals: Boolean = false) =
    bfsDistance(start, { it == end }, diagonals)

inline fun <T> Grid<T>.bfs(start: Vec2i, isEnd: (Vec2i) -> Boolean, diagonals: Boolean = false) =
    bfs(start, isEnd) { if (diagonals) it.adjacent() else it.adjacentSides() }

inline fun <T> Grid<T>.bfsDistance(
    start: Vec2i,
    isEnd: (Vec2i) -> Boolean,
    diagonals: Boolean = false
) =
    bfsDistance(start, isEnd) { if (diagonals) it.adjacent() else it.adjacentSides() }

inline fun <T> Grid<T>.floodFill(
    start: Vec2i,
    condition: (Vec2i) -> Boolean,
    diagonals: Boolean = false
) =
    floodFill(start) { (if (diagonals) it.adjacent() else it.adjacentSides()).filter(condition) }

data class DijkstraPath<T>(val end: T, val path: List<T>, val cost: Int)

inline fun <T> dijkstra(
    initial: T,
    isEnd: (T) -> Boolean,
    neighbors: (T) -> Iterable<T>,
    crossinline findCost: (T) -> Int
): DijkstraPath<T>? {
    val seen = hashSetOf(initial)
    val cameFrom = hashMapOf<T, T>()
    val queue = PriorityQueue<Pair<T, Int>>(compareBy { [_, c] -> c }).also { it.add(initial to 0) }

    queue.drain { [current, currentCost] ->
        if (isEnd(current)) return DijkstraPath(
            end = current,
            path = generateSequence(current) { cameFrom[it] }.toList().asReversed(),
            cost = currentCost
        )

        neighbors(current).forEach { new ->
            if (seen.add(new)) {
                cameFrom[new] = current
                queue.offer(new to currentCost + findCost(new))
            }
        }
    }

    return null
}

fun <T> Grid<T>.dijkstra(
    initial: Vec2i,
    isEnd: (Vec2i) -> Boolean,
    findCost: (Vec2i) -> Int,
    diagonals: Boolean = false
) = dijkstra(initial, isEnd, { if (diagonals) it.adjacent() else it.adjacentSides() }, findCost)

fun <T> Grid<T>.dijkstra(
    initial: Vec2i,
    end: Vec2i,
    findCost: (Vec2i) -> Int,
    diagonals: Boolean = false
) = dijkstra(initial, { it == end }, findCost, diagonals)

fun Grid<Int>.dijkstra(initial: Vec2i, end: Vec2i, diagonals: Boolean = false) =
    dijkstra(initial, end, { this[it] }, diagonals)

typealias Graph<T> = Map<T, List<T>>

fun <T> Graph<T>.dijkstra(start: T, end: T): DijkstraPath<T>? =
    dijkstra(start, { it == end }, { this[it] ?: listOf() }, { 1 })

fun <T> Graph<T>.bfs(start: T) = bfs(start, { false }, { this[it] ?: listOf() })
