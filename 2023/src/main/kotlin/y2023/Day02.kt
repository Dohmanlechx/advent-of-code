package y2023

import aoc.Day
import aoc.runHere
import aoc.rows
import kotlin.math.max

class Day02 : Day {
    override fun part1(input: String): Any = d2a(input)
    override fun part2(input: String): Any = d2b(input)
}

private fun d2a(text: String): Any {
    val games = text.rows()
    val possibleGameIndices = (1..games.count()).toMutableList()

    for (game in games) {
        val gameIndex = game.substringAfter("Game ").substringBefore(":").toInt()
        val sets = game.substringAfter(":").split(";")

        for (set in sets) {
            for (color in RGB.entries) {
                val cubes = set.split(", ")
                if (cubes.countOfColor(color) > color.limit) {
                    possibleGameIndices.remove(gameIndex)
                    break
                }
            }
        }
    }

    val sum = possibleGameIndices.sum()
    return sum
}

private fun d2b(text: String): Any {
    val games = text.rows()
    var sum = 0

    for (game in games) {
        val sets = game.substringAfter(":").split(";")

        var r = 0
        var g = 0
        var b = 0

        for (set in sets) {
            val cubes = set.split(", ")
            r = max(r, cubes.countOfColor(RGB.RED))
            g = max(g, cubes.countOfColor(RGB.GREEN))
            b = max(b, cubes.countOfColor(RGB.BLUE))
        }

        sum += (r * g * b)
    }

    return sum
}

enum class RGB(val limit: Int) {
    RED(12), GREEN(13), BLUE(14)
}

fun List<String>.countOfColor(color: RGB): Int {
    val name = color.name.lowercase()
    return find { it.contains(name) }?.substringBefore(" $name")?.trim()?.toInt() ?: 0
}

fun main() {
    Day02().runHere()
}
