package nl.bartoostveen.aoc.days

import nl.bartoostveen.aoc.util.*
import kotlin.math.abs
import kotlin.math.roundToInt

private sealed interface Instruction {
    data class Absolute(val point: Vec2i) : Instruction
    data class Offset(val target: String, val dx: Int, val dy: Int) : Instruction
    data class Midpoint(val first: String, val second: String) : Instruction
}

val day202607 = puzzle {
    val instructions = lines.map { line ->
        when {
            line.contains(" is at ") -> {
                val (node, loc) = line.split(" is at ")
                val (x, y) = loc.trim().split(",").map { it.toInt() }
                node.trim() to Instruction.Absolute(Vec2i(x, y))
            }

            line.contains(" is between ") -> {
                val (node, bounds) = line.split(" is between ")
                val (left, right) = bounds.trim().split(" and ")
                node.trim() to Instruction.Midpoint(left.trim(), right.trim())
            }

            line.contains(" from ") -> {
                val (left, fromNode) = line.split(" from ")
                val (node, offsetStr) = left.split(" is ")
                val (dx, dy) = offsetStr.trim().split(",").map { it.toInt() }
                node.trim() to Instruction.Offset(fromNode.trim(), dx, dy)
            }

            else -> error(line)
        }
    }

//    val lut = mutableMapOf<String, Vec2i>()
//    fun resolve(node: String): Vec2i = lut.getOrPut(node) {
//        when (val inst = instructions[node]) {
//            is Instruction.Absolute -> inst.point
//            is Instruction.Offset -> {
//                val base = resolve(inst.target)
//                Vec2i(base.x + inst.dx, base.y + inst.dy)
//            }
//            is Instruction.Midpoint -> {
//                val p1 = resolve(inst.first)
//                val p2 = resolve(inst.second)
//                Vec2i((p1.x + p2.x) / 2, (p1.y + p2.y) / 2)
//            }
//            else -> instructions.entries.firstNotNullOfOrNull { (parentKey, instruction) ->
//                when (instruction) {
//                    is Instruction.Midpoint ->
//                        when {
//                            instruction.first == node -> resolve(instruction.second)
//                            instruction.second == node -> resolve(instruction.first)
//                            else -> null
//                        }?.let {
//                            val parentPos = resolve(parentKey)
//                            Vec2i(2 * parentPos.x - it.x, 2 * parentPos.y - it.y)
//                        }
//                    is Instruction.Offset ->
//                        if (instruction.target == node) {
//                            val childPos = resolve(parentKey)
//                            Vec2i(childPos.x - instruction.dx, childPos.y - instruction.dy)
//                        } else null
//                    else -> null
//                }
//            } ?: error("not found")
//        }
//    }


    val names = buildSet {
        for ((name, inst) in instructions) {
            add(name)
            when (inst) {
                is Instruction.Absolute -> Unit
                is Instruction.Offset -> add(inst.target)
                is Instruction.Midpoint -> {
                    add(inst.first)
                    add(inst.second)
                }
            }
        }
    }.toList()

    val idx = names.withIndex().associate { (i, n) -> n to i }
    val rows = mutableListOf<DoubleArray>()
    fun row(vararg terms: Pair<String, Double>, rx: Double, ry: Double) {
        val r = DoubleArray(names.size + 2)
        for ((name, c) in terms) r[idx.getValue(name)] += c
        r[names.size] = rx
        r[names.size + 1] = ry
        rows += r
    }

    /*
     * Fill linear system with rows, example:
     *
     * A is at 10606            [ 1  0  0  0  0  0  0 | 10606 ]
     * B is +17 from A          [-1  1  0  0  0  0  0 |    17 ]
     * C is -91 from D          [ 0  0  1 -1  0  0  0 |   -91 ]
     * E is at 10379            [ 0  0  0  0  1  0  0 | 10379 ]
     * F is at 9960             [ 0  0  0  0  0  1  0 |  9960 ]
     * D between E and B        [ 0 -1  0  2 -1  0  0 |     0 ]
     * SHOVEL between F and C   [ 0  0 -1  0  0 -1  2 |     0 ]
     *
     * N is at c --> N = c
     * N is dx,dy from T --> N - T = dx
     * N is between A and B --> N = (A+B)/2
     *
     * We have to solve this linear system of equations by putting them all in a matrix.
     *
     * Because x and y share the same coefficients, we store a single matrix with two
     * right-hand-side columns (n and n+1).
     *
     * In row-reduced echelon form, we should have that n + 1 and n + 2 (TODO: check these indices)
     * contain the x and y values respectively, for example for the pivot row of X:
     *
     * [0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 1.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 11310.0, 17924.0]
     *
     * This is all neccesary because we otherwise have to resolve recursive dependencies.
     *
     * TODO: check whether we even need doubles, can we get away with integers here as well?
     *
     * TODO: replace 1e-9 with something more sensible
     */
    for ((name, inst) in instructions) {
        when (inst) {
            is Instruction.Absolute ->
                row(name to 1.0, rx = inst.point.x.toDouble(), ry = inst.point.y.toDouble())

            is Instruction.Offset ->
                row(
                    name to 1.0,
                    inst.target to -1.0,
                    rx = inst.dx.toDouble(),
                    ry = inst.dy.toDouble()
                )

            is Instruction.Midpoint ->
                row(name to 2.0, inst.first to -1.0, inst.second to -1.0, rx = 0.0, ry = 0.0)
        }
    }

    // Gauss-Jordan elimination
    // TODO: clean up (this is such spaghetti that I probably have no clue anymore in an hour)
    // TODO: maybe implement more generic Gauss-Jordan function? The maker of AoC apparently likes LinAlg :D
    // https://en.wikipedia.org/wiki/Gaussian_elimination#Pseudocode
    val pivotRowOf = IntArray(names.size) { -1 }
    var r = 0
    for (col in names.indices) {
        if (r >= rows.size) break
        var best = r
        for (i in r..<rows.size) {
            if (abs(rows[i][col]) > abs(rows[best][col]))
                best = i
        }
        if (abs(rows[best][col]) < 1e-9) continue
        rows[r] = rows[best].also { rows[best] = rows[r] }

        val pivot = rows[r][col]
        for (j in 0 until names.size + 2) rows[r][j] /= pivot

        for (i in rows.indices) {
            if (i == r) continue
            val f = rows[i][col]
            if (abs(f) < 1e-9) continue
            for (j in 0..<names.size + 2) rows[i][j] -= f * rows[r][j]
        }

        pivotRowOf[col] = r
        r++
    }

    // a node is determined if its pivot row depends on no other variable
    val result = mutableMapOf<String, Vec2i>()
    for (col in names.indices) {
        val p = pivotRowOf[col].takeIf { it != -1 } ?: continue
        val determined =
            names.indices.none { it != col && abs(rows[p][it]) > 1e-9 }

        if (determined) {
            result[names[col]] = Vec2i(
                rows[p][names.size].roundToInt(),
                rows[p][names.size + 1].roundToInt()
            )
        }
    }

    for (row in rows) {
        if (row.lastOrNull { it == 11310.0 } != null) {
            row.toList().toString().copyToClipboard()
        }
    }

    val shovelPos = result["SHOVEL"]!!
    val xPos = result["X"]!!

//    val shovelPos = resolve("SHOVEL")
//    val xPos = resolve("X")

    partOne = "${shovelPos.x},${shovelPos.y}"
    partTwo = "${xPos.x},${xPos.y}"
}
