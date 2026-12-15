package y2023

import aoc.Day
import aoc.runHere
import aoc.rows

class Day06 : Day {
    override fun part1(input: String): Any = d6a(input)
    override fun part2(input: String): Any = d6b(input)
}

private fun d6a(text: String): Any {
    val times = text.rows()[0].times().map(String::toLong)
    val distances = text.rows()[1].distances().map(String::toLong)
    val races = List(size = 4) { Race(times[it], distances[it]) }
    val sum = races.fold(1L) { acc, race -> acc * race.winWays() }
    return sum
}

private fun d6b(text: String): Any {
    val time = text.rows()[0].timesFlattened()
    val distance = text.rows()[1].distancesFlattened()
    val sum = Race(time, distance).winWays()
    return sum
}

data class Race(val time: Long, val record: Long) {
    fun winWays(): Long {
        var count = 0L
        for (speed in 0..<time) {
            val remainder = time - speed
            val distance = remainder * speed
            if (distance > record) {
                count++
            }
        }
        return count
    }
}

fun String.times() = substringAfter(": ").substringBefore(",").split(" ")
fun String.distances() = substringAfter("Distance: ").split(" ")
fun String.timesFlattened() = times().join()
fun String.distancesFlattened() = distances().join()
fun List<String>.join() = joinToString(" ").replace(" ", "").let(String::toLong)

fun main() {
    Day06().runHere()
}
