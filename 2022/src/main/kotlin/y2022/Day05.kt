package y2022

import aoc.Day
import aoc.runHere
import aoc.rows

typealias Stack = MutableList<Char>

class Day05 : Day {
    override fun part1(input: String): Any = load(input).let { p1() }
    override fun part2(input: String): Any = load(input).let { p2() }
}

private lateinit var instructions: List<String>

private fun load(text: String) {
    instructions = text.rows("\n\n", collapse = false)[1]
        .filter { it.isDigit() || it.isWhitespace() }
        .split("\n")
        .map(String::trim)
}

private fun crates(): Map<Int, Stack> =
    mapOf(
        1 to mutableListOf('B', 'S', 'V', 'Z', 'G', 'P', 'W'),
        2 to mutableListOf('J', 'V', 'B', 'C', 'Z', 'F'),
        3 to mutableListOf('V', 'L', 'M', 'H', 'N', 'Z', 'D', 'C'),
        4 to mutableListOf('L', 'D', 'M', 'Z', 'P', 'F', 'J', 'B'),
        5 to mutableListOf('V', 'F', 'C', 'G', 'J', 'B', 'Q', 'H'),
        6 to mutableListOf('G', 'F', 'Q', 'T', 'S', 'L', 'B'),
        7 to mutableListOf('L', 'G', 'C', 'Z', 'V'),
        8 to mutableListOf('N', 'L', 'G'),
        9 to mutableListOf('J', 'F', 'H', 'C')
    )

private fun p1(): Any {
    val crates = crates()

    for (instruction in instructions) {
        instruction.execute { count, from, to ->
            val a = crates.getValue(from)
            val b = crates.getValue(to)
            repeat(count) { a oneCrateTo b }
        }
    }

    val res = crates.values.tops()
    return res
}

private fun p2(): Any {
    val crates = crates()

    for (instruction in instructions) {
        instruction.execute { count, from, to ->
            val a = crates.getValue(from)
            val b = crates.getValue(to)
            a.cratesTo(b, count)
        }

    }

    val res = crates.values.tops()
    return res
}

private fun String.execute(action: (Int, Int, Int) -> Unit) {
    val digits = split("  ").map(String::toInt)
    action(digits[0], digits[1], digits[2])
}

private infix fun Stack.oneCrateTo(other: Stack) {
    val item = removeLast()
    other.add(item)
}

private fun Stack.cratesTo(other: Stack, count: Int) {
    val items = mutableListOf<Char>()
    repeat(count) { items.add(removeLast()) }
    other.addAll(items.reversed())
}

private fun Collection<Stack>.tops(): String =
    map(Stack::last).joinToString("")

fun main() {
    Day05().runHere()
}
