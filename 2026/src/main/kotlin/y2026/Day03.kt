package y2026

import aoc.Day
import aoc.runHere

class Day03 : Day {
    override fun part1(input: String): Any = solve(parse(input), Part.ONE)

    override fun part2(input: String): Any = solve(parse(input), Part.TWO)
}

private fun solve(grid: List<List<Position>>, part: Part): Int {
    return grid.fold(0) { acc, row ->
        acc + row.filter(Position::tree).sumOf { tree ->
            tree.countSquares(grid, allowRotation = part == Part.TWO)
        }
    }
}

private fun Position.countSquares(
    grid: List<List<Position>>,
    allowRotation: Boolean,
): Int {
    var count = 0

    for (column in 1..grid.size) {
        if (grid.hasTreeAt(y = y, x = x + column)
            && grid.hasTreeAt(y = y + column, x = x)
            && grid.hasTreeAt(y = y + column, x = x + column)
        ) count++
    }

    if (!allowRotation) return count

    for (rotate in 1..grid.size) {
        for (column in 1..grid.size) {
            if (grid.hasTreeAt(y = y + rotate, x = x + column)
                && grid.hasTreeAt(y = y + column, x = x - rotate)
                && grid.hasTreeAt(y = y + column + rotate, x = x + column - rotate)
            ) count++
        }
    }

    return count
}

private fun List<List<Position>>.hasTreeAt(y: Int, x: Int): Boolean {
    return getOrNull(y)?.getOrNull(x)?.tree == true
}

private fun parse(input: String): List<List<Position>> {
    val grid = mutableListOf<List<Position>>()
    val rows = input.split("\n")

    for (y in rows.indices) {
        val column = mutableListOf<Position>()
        for (x in rows.first().indices) {
            column.add(Position(y, x, rows[y][x] == '#'))
        }
        grid.add(column)
    }

    return grid
}

data class Position(
    val y: Int,
    val x: Int,
    val tree: Boolean
)

fun main() {
    Day03().runHere()
}
