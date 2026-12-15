package y2024

import aoc.Day
import aoc.runHere
import aoc.rows

private const val W = 101
private const val H = 103
private const val W_MID = (W - 1) / 2
private const val H_MID = (H - 1) / 2

class Day14 : Day {
    override fun part1(input: String): Any = d14(input).first
    override fun part2(input: String): Any = d14(input).second
}

private fun d14(text: String): Pair<Int, String> {
    val robots = text.rows().map(Robot::parse)
    var result = 0
    var easterEgg = ""

    repeat(7037) { repeat ->
        val second = repeat + 1
        robots.forEach {
            it.p = it.p.offset(it.v)
            val x = if (it.p.x >= 0) it.p.x % W else (it.p.x % W + W) % W
            val y = if (it.p.y >= 0) it.p.y % H else (it.p.y % H + H) % H
            it.p = Vector2(x, y)
        }
        when (second) {
            7037 -> easterEgg = printEasterEgg(robots)
            100 -> {
                result = listOf(
                    robots.count { it.p.x < W_MID && it.p.y < H_MID },
                    robots.count { it.p.x > W_MID && it.p.y < H_MID },
                    robots.count { it.p.x < W_MID && it.p.y > H_MID },
                    robots.count { it.p.x > W_MID && it.p.y > H_MID }
                ).fold(1) { acc, it -> acc * it }
            }
        }
    }
    return result to easterEgg
}

data class Robot(var p: Vector2, val v: Vector2) {
    companion object {
        fun parse(str: String): Robot {
            val (px, py) = str.substringAfter("p=").substringBefore(" ").split(",").map(String::toInt)
            val (vx, vy) = str.substringAfter("v=").split(",").map(String::toInt)
            return Robot(Vector2(px, py), Vector2(vx, vy))
        }
    }
}

private fun printEasterEgg(robots: List<Robot>): String = buildString {
    for (y in 0..<H) {
        if (y > 0) append('\n')
        for (x in 0..<W) {
            append(if (robots.any { it.p == Vector2(x, y) }) "*" else " ")
        }
    }
}

fun main() {
    Day14().runHere()
}
