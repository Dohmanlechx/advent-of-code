package y1999

import aoc.Day

/** Test day: part 1 sums the numbers, part 2 counts them. */
class Day01 : Day {
    override fun part1(input: String): Any = input.lines().sumOf { it.toInt() }
    override fun part2(input: String): Any = input.lines().size
}
