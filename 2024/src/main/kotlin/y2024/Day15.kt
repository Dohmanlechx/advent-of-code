package y2024

import aoc.Day
import aoc.runHere
import aoc.rows

private const val WALL_P1 = '#'
private const val BOX_P1 = 'O'
private const val ROBOT_P1 = '@'
private var room_p1 = mutableListOf<String>()
private val walls_P1 = mutableSetOf<Vector2>()
private val boxes_P1 = mutableSetOf<Vector2>()

private var room_p2 = mutableListOf<String>()
private val walls_P2 = mutableSetOf<Pair<Vector2, Vector2>>()
private val boxes_P2 = mutableSetOf<Pair<Vector2, Vector2>>()

class Day15 : Day {
    override fun part1(input: String): Any = d15a(input)
}

private fun d15a(text: String): Int {
    val lines = text.rows("\n\n")
    val moves = lines[1].map { mapOf('<' to Dir.W, '^' to Dir.N, '>' to Dir.E, 'v' to Dir.S)[it] }.filterNotNull()
    val robot = Pusher()

    room_p1 = lines[0].split("\n").toMutableList()

    for (y in room_p1.indices) {
        for (x in 0..<room_p1[0].length) {
            when (room_p1[y][x]) {
                WALL_P1 -> walls_P1.add(Vector2(x, y))
                BOX_P1 -> boxes_P1.add(Vector2(x, y))
                ROBOT_P1 -> robot.p = Vector2(x, y)
            }
        }
    }

    for (move in moves) {
        robot.advance(move)
    }

    val sum = boxes_P1.fold(0) { acc, it -> acc + 100 * it.y + it.x }
    return sum
}

/** Unfinished part 2; it only ever ran on the example. */
private fun d15b(example: String) {
    val lines = example.rows("\n\n")
    val moves = lines[1].map { mapOf('<' to Dir.W, '^' to Dir.N, '>' to Dir.E, 'v' to Dir.S)[it] }.filterNotNull()

    room_p2 = lines[0].split("\n").map { line ->
        line
            .replace("#", "##")
            .replace("O", "[]")
            .replace(".", "..")
            .replace("@", "@.")
    }.toMutableList()

    for (y in room_p2.indices) {
        for (x in 0..<room_p2[0].length step 2) {
            print(room_p2[y][x])
            print(room_p2[y][x + 1])
            when (room_p2[y][x]) {
                '#' -> walls_P2.add(Pair(Vector2(x, y), Vector2(x + 1, y)))
                '[' -> boxes_P2.add(Pair(Vector2(x, y), Vector2(x + 1, y)))
            }
        }
        println()
    }

    boxes_P2.forEach { println(it) }
}

private fun peek(p: Vector2, f: Dir, char: Char): Boolean {
    val peek = Vector2(p.x + f.x, p.y + f.y)
    return when (char) {
        WALL_P1 -> walls_P1.any { it == peek }
        BOX_P1 -> boxes_P1.any { it == peek }
        else -> false
    }
}

private fun pushBox(p: Vector2, f: Dir): Boolean {
    fun update() {
        val stone = boxes_P1.first { it == p }
        boxes_P1.remove(stone)
        boxes_P1.add(stone.offset(f))
    }

    when (f) {
        Dir.E, Dir.S, Dir.W, Dir.N -> {
            if (peek(p, f, WALL_P1)) return false
            if (peek(p, f, BOX_P1)) {
                val pushed = pushBox(p.offset(f), f)
                if (pushed) update()
                return pushed
            } else {
                update()
                return true
            }
        }

        else -> throw NotImplementedError()
    }
}

private fun printRoom(robot: Pusher) {
    for (y in room_p1.indices) {
        for (x in 0..<room_p1[0].length) {
            if (x == 0 || y == 0 || walls_P1.any { it == Vector2(x, y) }) {
                print(WALL_P1)
                continue
            }
            if (boxes_P1.any { it == Vector2(x, y) }) {
                print(BOX_P1)
                continue
            }
            if (robot.p == Vector2(x, y)) {
                print(ROBOT_P1)
                continue
            }
            print(".")
        }
        println()
    }
}

private data class Pusher(var p: Vector2 = Vector2(0, 0)) {
    fun advance(f: Dir) {
        if (peek(p, f, WALL_P1)) return
        if (peek(p, f, BOX_P1)) {
            val pushed = pushBox(p.offset(f), f)
            if (pushed) p = p.offset(f)
            return
        }
        p = p.offset(f)
    }
}

fun main() {
    Day15().runHere()
}
