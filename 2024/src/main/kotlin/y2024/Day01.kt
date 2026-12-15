package y2024

import aoc.Day
import aoc.runHere
import aoc.rows
import kotlin.math.abs

class Day01 : Day {
    override fun part1(input: String): Any = lists(input).let { (a, b) -> d01a(a, b) }
    override fun part2(input: String): Any = lists(input).let { (a, b) -> d01b(a, b) }
}

private fun lists(text: String): Pair<List<Int>, List<Int>> {
    val a = mutableListOf<Int>()
    val b = mutableListOf<Int>()
    for (line in text.rows()) {
        a.add(line.split(" ")[0].toInt())
        b.add(line.split(" ")[1].toInt())
    }
    a.sort()
    b.sort()

    return a to b
}

private fun d01a(a: List<Int>, b: List<Int>): Int {
    val sum = a.foldIndexed(0) { index, acc, i ->
        acc + abs(i - b[index])
    }
    return sum
}

private fun d01b(a: List<Int>, b: List<Int>): Int {
    val sum = a.fold(0) { acc, i ->
        acc + i * b.count { it == i }
    }
    return sum
}

fun main() {
    Day01().runHere()
}
