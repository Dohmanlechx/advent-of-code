package y2024

import aoc.Day
import aoc.runHere
import aoc.rows
import kotlin.math.abs

private const val SIZE = 71
private const val BYTES = 1024
private var BYTES_OFFSET = 0

private val START = Vector2(0, 0)
private val GOAL = Vector2(SIZE - 1, SIZE - 1)
private lateinit var nodes: List<MutableList<Node>>

class Day18 : Day {
    override fun part1(input: String): Any = d18a(input)!!
    override fun part2(input: String): Any = d18b(input)
}

private fun d18a(text: String, p2: ((String) -> Unit)? = null): Int? {
    val reader = text.rows()

    val bytePositions = reader
        .take(BYTES + BYTES_OFFSET)
        .map { it.split(",").let { (x, y) -> x.toInt() to y.toInt() } }
        .toSet()

    nodes = List(SIZE) { mutableListOf() }

    for (y in 0..<SIZE) {
        for (x in 0..<SIZE) {
            nodes[y].add(Node(Vector2(x, y), obstacle = x to y in bytePositions))
        }
    }

    val openNodes = mutableListOf<Node>()
    var currentNode = nodes[0][0]

    while (!currentNode.goal) {
        val x = currentNode.v2.x
        val y = currentNode.v2.y
        openNodes.remove(currentNode)

        listOf(Dir.N, Dir.E, Dir.S, Dir.W)
            .mapNotNull { nodes.maybeGet(x, y, it) }
            .forEach { node ->
                if (!node.open && !node.obstacle) {
                    node.open = true
                    node.parent = currentNode
                    openNodes.add(node)
                }
            }

        var bestNodeIndex = 0
        var bestNodeTotalCost = Int.MAX_VALUE

        openNodes.forEachIndexed { i, node ->
            if (node.fCost < bestNodeTotalCost) {
                bestNodeIndex = i
                bestNodeTotalCost = node.fCost
            }
        }

        val node = openNodes.getOrNull(bestNodeIndex)

        if (node != null) {
            currentNode = node
        } else {
            p2?.invoke(reader[(BYTES + BYTES_OFFSET) - 1])
            break
        }
    }

    if (p2 == null) {
        var path = 0
        while (!currentNode.start) {
            currentNode = currentNode.parent!!
            path++
        }
        return path
    }
    return null
}


private fun d18b(text: String): String {
    var res: String? = null
    while (res == null) {
        d18a(text) { res = it }
        BYTES_OFFSET++
    }
    return res!!
}

fun List<List<Node>>.maybeGet(x: Int, y: Int, dir: Dir): Node? =
    getOrNull(y + dir.y)?.getOrNull(x + dir.x)

data class Node(val v2: Vector2, val obstacle: Boolean) {
    var parent: Node? = null
    var open = false

    // If node is the start
    val start = v2 == START

    // If node is the goal
    val goal = v2 == GOAL

    // Cost from start node until current node
    private val gCost = abs(v2.x - START.x) + abs(v2.y - START.y)

    // Cost from current node until goal node
    private val hCost = abs(v2.x - GOAL.x) + abs(v2.y - GOAL.y)

    // Total cost
    val fCost = gCost + hCost
}

fun main() {
    Day18().runHere()
}
