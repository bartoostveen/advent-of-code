package nl.bartoostveen.aoc.days

import nl.bartoostveen.aoc.util.Graph
import nl.bartoostveen.aoc.util.Vec2i
import nl.bartoostveen.aoc.util.puzzle
import nl.bartoostveen.aoc.util.solve2x2
import kotlin.math.sqrt

val day202606 = puzzle {
    val map = mutableMapOf<Int, MutableSet<Int>>()
    for (line in lines) {
        if (line.isBlank()) continue
        val (light, other) = line.split('-')
        val u = light.trim().toInt()
        for (v in other.split(',').map { it.trim().toInt() }) {
            map.getOrPut(u) { mutableSetOf() }.add(v)
            map.getOrPut(v) { mutableSetOf() }.add(u)
        }
    }
    val graph: Graph<Int> = map.mapValues { (_, v) -> v.toList() }

    // traverse graph to obtain distances
    // todo: use bfs helpers for this
    fun distancesFrom(start: Int): Map<Int, Int> {
        val dist = mutableMapOf(start to 0)
        val queue = ArrayDeque<Int>().apply { add(start) }

        while (queue.isNotEmpty()) {
            val curr = queue.removeFirst()
            val d = dist.getValue(curr)

            for (next in graph[curr].orEmpty()) {
                if (next !in dist) {
                    dist[next] = d + 1
                    queue.add(next)
                }
            }
        }

        return dist
    }

    val n = sqrt(graph.size.toDouble()).toInt() // graph side length
    val corners = graph.filterValues { it.size == 2 }.keys.toList() // corner nodes

    val c1 = corners.first()
    val c1Dist = distancesFrom(c1) // distances from any node to corner

    partOne = graph.keys.first { node ->
        corners.all { corner -> distancesFrom(corner)[node] == n - 1 }
    } // first node in graph that has equal distance from all corners

    // second corner adjacent to c1
    val c2 = corners.first { it != c1 && c1Dist[it] == n - 1 }
    val c2Dist = distancesFrom(c2)

    // coordinates of lights
    // convert 1d-space c1-c2 into 2d-space with light coordinates
    val lightCoords = graph.keys.associateWith { node ->
        val d1 = c1Dist[node]!! // distance from c1
        val d2 = c2Dist[node]!! // distance from c2
        Vec2i((d1 - d2 + (n - 1)) / 2, (d1 + d2 - (n - 1)) / 2)
    }

    // given lights
    val g1 = lightCoords[1]!!
    val g2 = lightCoords[2]!!
    val g3 = lightCoords[3]!!

    // given coordinates
    val w1 = 47L to 30L
    val w2 = 29L to 59L
    val w3 = 56L to 35L

    // target to solve world coordinates for
    val gTarget = lightCoords[2026]!!

    // elements in 2x2 matrix
    // grid-space offsets to c1
    val dx1 = (g2.x - g1.x).toLong()
    val dy1 = (g2.y - g1.y).toLong()
    val dx2 = (g3.x - g1.x).toLong()
    val dy2 = (g3.y - g1.y).toLong()

    // world = a * x + b * y + translationOffset
    // https://en.wikipedia.org/wiki/Affine_transformation
    fun solveAffineAxis(wA: Long, wB: Long, wC: Long): Triple<Long, Long, Long> {
        val (a, b) = solve2x2(
            dx1, dy1, wB - wA,
            dx2, dy2, wC - wA
        )!!
        return Triple(a, b, wA - (a * g1.x + b * g1.y))
    }

    val (a, b, tx) = solveAffineAxis(w1.first, w2.first, w3.first) // solve x coords
    val (c, d, ty) = solveAffineAxis(w1.second, w2.second, w3.second) // solve y coords

    // apply calculated transformation formula to target
    val finalX = a * gTarget.x + b * gTarget.y + tx
    val finalY = c * gTarget.x + d * gTarget.y + ty

    partTwo = "$finalX,$finalY"
}
