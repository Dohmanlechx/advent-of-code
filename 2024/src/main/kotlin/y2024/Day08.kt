package y2024

import aoc.Day
import aoc.runHere
import aoc.rows

class Day08 : Day {
    override fun part1(input: String): Any = d08(input).first
    override fun part2(input: String): Any = d08(input).second
}

private fun d08(text: String): Pair<Int, Int> {
    var p1Input = text.rows()
    var p2Input = text.rows()
    val antennas = mutableMapOf<Char, MutableList<Vector2>>()

    for (x in 0..<p1Input[0].count()) {
        for (y in 0..<p1Input.count()) {
            p1Input[y][x].let { if (it != '.') antennas.getOrPut(it) { mutableListOf() }.add(Vector2(x, y)) }
        }
    }

    for (positions in antennas.values) {
        for (i in positions.indices) {
            for (j in i + 1..<positions.size) {
                val pos1 = positions[i]
                val pos2 = positions[j]
                val dis = Vector2(pos1.x - pos2.x, pos1.y - pos2.y)
                p1Input = p1Input
                    .placeNode(pos1.x + dis.x, pos1.y + dis.y)
                    .placeNode(pos2.x - dis.x, pos2.y - dis.y)
                repeat(p2Input.count()) {
                    p2Input = p2Input
                        .placeNode(pos1.x + (dis.x * it), pos1.y + (dis.y * it))
                        .placeNode(pos2.x - (dis.x * it), pos2.y - (dis.y * it))
                }
            }
        }
    }

    return p1Input.countNodes() to p2Input.countNodes()
}

private fun List<String>.countNodes() = joinToString().count { it == '#' }

private fun List<String>.placeNode(x: Int, y: Int): List<String> =
    mapIndexed { col, row ->
        if (x !in row.indices || y > col || col != y) row
        else row.toCharArray().apply { this[x] = '#' }.concatToString()
    }

fun main() {
    Day08().runHere()
}
