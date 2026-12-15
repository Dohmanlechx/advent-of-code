package y2024

import aoc.Day
import aoc.runHere
import aoc.rows

private lateinit var lines: List<String>
private val connections = mutableMapOf<String, MutableSet<String>>()

class Day23 : Day {
    override fun part1(input: String): Any { lines = input.rows(); return d23a() }
    override fun part2(input: String): Any { lines = input.rows(); return d23b() }
}

private fun d23a(): Int {
    val triplets = mutableSetOf<String>()

    for (line in lines) {
        val (a, b) = line.split("-")
        connections.getOrPut(a) { mutableSetOf() }.add(b)
        connections.getOrPut(b) { mutableSetOf() }.add(a)
    }

    for ((a, connected) in connections.entries) {
        for (b in connected) {
            for (c in connections[b]!!.filter { it in connected }) {
                triplets.add(",${listOf(a, b, c).sorted().joinToString(",")}")
            }
        }
    }

    val sum = triplets.count { it.contains(",t") }
    return sum
}

private fun d23b(): String {
    val network = mutableMapOf<String, MutableSet<String>>()

    for (line in lines) {
        val (a, b) = line.split("-")
        if (connections.values.any { it.contains(a) && it.contains(b) }) {
            network.getOrPut(a) { mutableSetOf() }.add(b)
            network.getOrPut(b) { mutableSetOf() }.add(a)
        }
    }

    val password = network
        .map { (listOf(it.key) + it.value).sorted().joinToString(",") }
        .groupingBy { it }.eachCount().maxBy { it.value }.key
    return password
}

fun main() {
    Day23().runHere()
}
