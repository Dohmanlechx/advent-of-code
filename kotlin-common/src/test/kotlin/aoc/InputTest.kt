package aoc

import kotlin.test.Test
import kotlin.test.assertEquals

class InputTest {
    @Test
    fun `rows splits on newlines and trims each row`() {
        assertEquals(listOf("a", "b c", "d"), "a\n b c \nd".rows())
    }

    @Test
    fun `rows collapses runs of spaces when trimming`() {
        assertEquals(listOf("1 2 3"), "1    2  3".rows())
    }

    @Test
    fun `rows can trim without collapsing inner spaces`() {
        assertEquals(listOf("1  2", "3"), " 1  2 \n3".rows(collapse = false))
    }

    @Test
    fun `rows keeps the text as is without trimming`() {
        assertEquals(listOf(" 1  2", "3 "), " 1  2\n3 ".rows(trim = false))
    }

    @Test
    fun `rows splits on any separator, or not at all`() {
        assertEquals(listOf("a\nb", "c"), "a\nb\n\nc".rows("\n\n"))
        assertEquals(listOf("1-2", "3-4"), "1-2, 3-4".rows(","))
        assertEquals(listOf("whole\ntext"), "whole\ntext".rows(null))
    }

    @Test
    fun `ints finds every integer including negatives`() {
        assertEquals(listOf(1, -2, 30), "x=1, y=-2 z30".ints())
    }
}
