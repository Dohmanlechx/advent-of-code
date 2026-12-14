package aoc

/** Every integer in the text, including negative ones, in order. */
fun String.ints(): List<Int> = Regex("-?\\d+").findAll(this).map { it.value.toInt() }.toList()

/**
 * Splits the input on [separator] (null: the whole text as one item). With [trim], every item is trimmed; with
 * [collapse] (on by default when trimming), runs of spaces inside an item also shrink to one, so column-aligned
 * input splits cleanly on " ".
 */
fun String.rows(separator: String? = "\n", trim: Boolean = true, collapse: Boolean = trim): List<String> {
    var items = if (separator == null) listOf(this) else split(separator)
    if (trim) items = items.map { it.trim() }
    if (collapse) items = items.map { it.replace(Regex(" {2,}"), " ") }
    return items
}
