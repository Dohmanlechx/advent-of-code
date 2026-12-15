package y2024

import aoc.Day
import aoc.runHere
import aoc.rows

private lateinit var patterns: List<String>
private lateinit var designs: List<String>
private val cache = mutableMapOf<String, Long>()

class Day19 : Day {
    override fun part1(input: String): Any = load(input).let { d19a() }
    override fun part2(input: String): Any = load(input).let { d19b() }
}

private fun load(text: String) {
    val input = text.rows("\n\n")
    patterns = input[0].split(", ")
    designs = input[1].split("\n")
}

private fun d19a(): Int {
    val sum = designs.count(::p1)
    return sum
}

private fun d19b(): Long {
    val sum = designs.fold(0L) { acc, it -> acc + p2(it, 0L) }
    return sum
}

private fun p1(d: String): Boolean {
    cache[d]?.let { return false }
    if (d.isEmpty()) return true
    for (p in patterns.filter { d.startsWith(it) }) {
        if (p1(d.substring(p.length))) return true
    }
    cache.putIfAbsent(d, 0)
    return false
}

private fun p2(d: String, s: Long): Long {
    cache[d]?.let { return it }
    var sum = s
    if (d.isEmpty()) return sum + 1L
    for (p in patterns.filter { d.startsWith(it) }) {
        val temp = d.substring(p.length)
        val res = p2(temp, s)
        cache.putIfAbsent(temp, res)
        sum += res
    }
    return sum
}

fun main() {
    Day19().runHere()
}
