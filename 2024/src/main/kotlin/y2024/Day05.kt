package y2024

import aoc.Day
import aoc.runHere
import aoc.rows

class Day05 : Day {
    override fun part1(input: String): Any = solve(input).first
    override fun part2(input: String): Any = solve(input).second
}

private fun solve(text: String): Pair<Int, Int> {
    val (rules, updates) = text.rows("\n\n")
    val pages = mutableMapOf<Int, Page>()

    for (rule in rules.split("\n")) {
        val (a, b) = rule.split("|").map(String::toInt)
        pages[a] = pages.getOrDefault(a, Page(a)).apply { aft.addIfAbsent(b) }
        pages[b] = pages.getOrDefault(b, Page(b)).apply { bef.addIfAbsent(a) }
    }

    val validUpdates = mutableListOf<String>()
    val invalidUpdates = mutableListOf<String>()

    updates.split("\n").forEach { update ->
        update.toPageNumbers().let { numbers ->
            numbers.forEachIndexed { i, p ->
                val bef = numbers.subList(0, i)
                val aft = numbers.subList(i + 1, numbers.size)
                val page = pages[p]!!

                if (bef.any { it in page.aft } || aft.any { it in page.bef }) {
                    invalidUpdates.add(numbers.toSortedPages(pages))
                    return@forEach
                }
            }
        }
        validUpdates.add(update)
    }

    return validUpdates.sum() to invalidUpdates.sum()
}

private fun List<Int>.toSortedPages(pages: MutableMap<Int, Page>) =
    map { pages[it]!! }.sorted().map(Page::num).joinToString(",")

private fun String.toPageNumbers(): List<Int> =
    split(",").map(String::toInt)

private fun List<String>.sum(): Int =
    fold(0) { acc, it ->
        val pages = it.split(",").map(String::toInt)
        acc + pages[pages.count() / 2]
    }

private fun MutableList<Int>.addIfAbsent(e: Int) {
    if (!contains(e)) add(e)
}

private data class Page(
    val num: Int,
    val bef: MutableList<Int> = mutableListOf(),
    val aft: MutableList<Int> = mutableListOf(),
) : Comparable<Page> {
    override fun compareTo(other: Page) = if (num in other.bef) 0 else -1
}

fun main() {
    Day05().runHere()
}
