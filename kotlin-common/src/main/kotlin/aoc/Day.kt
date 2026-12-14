package aoc

/** One day of Advent of Code. Gets the whole input as text, returns the answer per part. */
interface Day {
    fun part1(input: String): Any?
    fun part2(input: String): Any? = NotImplemented

    /** A known-slow day can ask for more time than the runner's 60 s default; an explicit --timeout still wins. */
    val timeoutSeconds: Long? get() = null
}

/** Returned by a part that is not solved yet; shown as "not implemented", never as an error. */
object NotImplemented
