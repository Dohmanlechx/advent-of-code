package aoc

/** Every integer in the text, including negative ones, in order. */
fun String.ints(): List<Int> = Regex("-?\\d+").findAll(this).map { it.value.toInt() }.toList()

/**
 * Splits the input on [separator] (null: the whole text as one item). With [trim], every item is trimmed and
 * runs of spaces inside it collapse to one, so column-aligned input splits cleanly on " ".
 */
fun String.rows(separator: String? = "\n", trim: Boolean = true): List<String> {
    val items = if (separator == null) listOf(this) else split(separator)
    if (!trim) return items
    return items.map { it.trim().replace(Regex(" {2,}"), " ") }
}
