package y1999

import aoc.Day

/** Part 2 returns a drawing spread over several lines. */
class Day06 : Day {
    override fun part1(input: String): Any = input.lines().size
    override fun part2(input: String): Any = "#..#\n####\n#..#"
}
