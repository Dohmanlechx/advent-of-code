package y2023

import aoc.Day
import aoc.runHere
import aoc.rows
import kotlin.math.pow

class Day04 : Day {
    // Part 2 is a known-slow brute force (about 4.5 minutes), kept as it was solved.
    override val timeoutSeconds = 600L

    override fun part1(input: String): Any = d4a(input)
    override fun part2(input: String): Any = d4b(input)
}

private fun d4a(text: String): Any {
    val cards = generateCardsFromInput(text)
    val points = cards.fold(0) { acc, card ->
        acc + 2.0.pow(card.matchingNumbers().count() - 1).toInt()
    }
    return points
}

private fun d4b(text: String): Any {
    // Bad solution :) Very slow compile, like 3-5 minutes
    val cards = generateCardsFromInput(text)
    val cardsToCheck = cards.toMutableList()
    var cardCount = cardsToCheck.count()

    while (cardsToCheck.isNotEmpty()) {
        val card = cardsToCheck.first()
        val matching = card.matchingNumbers().count()

        if (matching <= 0) {
            cardsToCheck.removeFirst()
        } else {
            cardCount += matching
            val newCardsToAdd = cards.drop(card.number).take(matching)
            cardsToCheck.addAll(newCardsToAdd)
            cardsToCheck.removeFirst()
        }
    }
    return cardCount
}

data class Card(
    val index: Int,
    val number: Int,
    val winningNumbers: List<Int>,
    val playingNumbers: List<Int>,
) {
    fun matchingNumbers(): List<Int> {
        return winningNumbers.filter { it in playingNumbers }
    }
}

private fun generateCardsFromInput(text: String): List<Card> {
    return text.rows().map { line ->
        val number = line.substringAfter("Card ").substringBefore(": ").toInt()
        val winningNumbers =
            line.substringAfter(": ").substringBefore(" | ").split(" ").filterNot(String::isEmpty).map(String::toInt)
        val playingNumbers = line.substringAfter(" | ").split(" ").filterNot(String::isEmpty).map(String::toInt)

        Card(number - 1, number, winningNumbers, playingNumbers)
    }
}

fun main() {
    Day04().runHere()
}
