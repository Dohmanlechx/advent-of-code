package y2020

import aoc.Day
import aoc.runHere
import aoc.rows

class Day13 : Day {
    override fun part1(input: String): Any? = Day13ShuttleSearch(input).solveFirstPart()
}

private class Day13ShuttleSearch(private val text: String) {
    data class Bus(
        val id: Int,
        var departures: MutableList<Long> = mutableListOf(0),
        var step: Long = -1
    )

    private val nowTimestamp = text.rows(collapse = false)[0].toInt()

    private val buses = text.rows(collapse = false)[1]
        .split(",")
        .mapIndexedNotNull { index, str ->
            if (str == "x") null else Bus(id = str.toInt(), step = index.toLong())
        }

    fun solveFirstPart(): Int {
        var timestamp = 0

        while (true) {
            timestamp++
            for (bus in buses) {
                if (timestamp % bus.id == 0 && timestamp >= nowTimestamp) {
                    return bus.id * (timestamp - nowTimestamp)
                }
            }
        }
    }

    // This only solves the examples, not the actual input, I gave up
    // Example of solution: https://github.com/tginsberg/advent-2020-kotlin/blob/main/src/main/kotlin/com/ginsberg/advent2020/Day13.kt
    fun solveSecondPart(): Long {
        val stepSize = buses.first().id
        var timestamp = 0L

        while (!isValidByRequirements(timestamp)) {
            timestamp++
            for (bus in buses) {
                if (timestamp % (bus.id) == 0L) {
                    if (bus.departures.size >= 3) {
                        bus.departures = bus.departures.takeLast(3).toMutableList()
                    }
                    bus.departures.add(timestamp)
                }
            }
        }

        return buses.first().departures.last()
    }

    private fun isValidByRequirements(timestamp: Long): Boolean {
        for (i in (buses.size - 1) downTo 1) {

            if (i == 1) {
                var index = 0
                while (buses.filter { it.departures.contains(timestamp) }.size > 1) {
                    buses[index].departures.removeLast()
                    index++
                }
            }

            val lastDepartureOfThisBus = buses[i].departures.last()
            val lastDepartureOfPreviousBus = buses[i - 1].departures.last()
            val stepOfThisBus = buses[i].step
            val stepOfPreviousBus = buses[i - 1].step

            if (lastDepartureOfThisBus - lastDepartureOfPreviousBus != stepOfThisBus - stepOfPreviousBus) {
                return false
            }
        }

        return true
    }
}

fun main() {
    Day13().runHere()
}
