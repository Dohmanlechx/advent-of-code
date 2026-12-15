package y2020

import aoc.Day
import aoc.runHere
import aoc.rows

class Day04 : Day {
    override fun part1(input: String): Any? = Day04PassportProcessing(input).solveFirstPart()
    override fun part2(input: String): Any? = Day04PassportProcessing(input).solveSecondPart()
}

private class Day04PassportProcessing(private val text: String) {
    fun solveFirstPart(): Int {
        return text.rows("\n\n", collapse = false)
            .map(String::toPassport)
            .filter(Passport::isValid)
            .size
    }

    fun solveSecondPart(): Int {
        return text.rows("\n\n", collapse = false)
            .map(String::toPassport)
            .filter(Passport::isValidPartTwo)
            .size
    }
}

/// ----- Extensions -----

private fun String.toPassport(): Passport {
    val attributes = this.replace(" ", "\n").split("\n")

    fun List<String>.findAttribute(attr: String) =
        this.find { it.contains(attr) }?.split(":")?.last()

    return Passport(
        attributes.findAttribute("byr"),
        attributes.findAttribute("iyr"),
        attributes.findAttribute("eyr"),
        attributes.findAttribute("hgt"),
        attributes.findAttribute("hcl"),
        attributes.findAttribute("ecl"),
        attributes.findAttribute("pid"),
        attributes.findAttribute("cid"),
    )
}

private fun String.toIntOrZero() = this.filter(Char::isDigit).toIntOrNull() ?: 0

/// ----- Model class and inner methods -----

private data class Passport(
    val birthYear: String?,
    val issueYear: String?,
    val expirationYear: String?,
    val height: String?,
    val hairColor: String?,
    val eyeColor: String?,
    val passportID: String?,
    val countryID: String?
) {
    fun isValid(): Boolean {
        return !birthYear.isNullOrBlank() &&
                !issueYear.isNullOrBlank() &&
                !expirationYear.isNullOrBlank() &&
                !height.isNullOrBlank() &&
                !hairColor.isNullOrBlank() &&
                !eyeColor.isNullOrBlank() &&
                !passportID.isNullOrBlank()
    }

    fun isValidPartTwo(): Boolean {
        return (birthYear?.toIntOrZero() in 1920..2002) &&
                (issueYear?.toIntOrZero() in 2010..2020) &&
                (expirationYear?.toIntOrZero() in 2020..2030) &&
                (height?.isValidHeight() == true) &&
                (hairColor?.isValidHairColor() == true) &&
                (eyeColor?.isValidEyeColor() == true) &&
                (passportID?.isValidPassportID() == true)
    }

    private fun String.isValidHeight(): Boolean {
        return when {
            this.contains("cm") -> this.toIntOrZero() in 150..193
            this.contains("in") -> this.toIntOrZero() in 59..76
            else -> false
        }
    }

    private fun String.isValidHairColor() =
        this.startsWith("#") && this.filter(Char::isLetterOrDigit).length == 6

    private fun String.isValidEyeColor(): Boolean {
        var validColorsCount = 0

        listOf("amb", "blu", "brn", "gry", "grn", "hzl", "oth").forEach { color ->
            if (this.contains(color)) validColorsCount++
        }

        return validColorsCount == 1
    }

    private fun String.isValidPassportID() =
        this.filter(Char::isDigit).length == 9
}

fun main() {
    Day04().runHere()
}
