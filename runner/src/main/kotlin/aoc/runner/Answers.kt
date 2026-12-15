package aoc.runner

import java.nio.file.Path
import kotlin.io.path.appendText
import kotlin.io.path.createParentDirectories
import kotlin.io.path.exists
import kotlin.io.path.readText

data class PartKey(val day: Int, val part: Int) {
    override fun toString() = "%02d.%d".format(day, part)
}

/**
 * `answers/<year>.txt`: one line per part, `01.1 = 1195`. Newlines inside an answer are written as `\n`,
 * backslashes as `\\`. Blank lines and `#` comments are allowed.
 */
object AnswersFile {
    class Malformed(message: String) : Exception(message)

    private val LINE = Regex("""^(\d{2})\.([12]) = (.*)$""")

    fun parse(text: String, name: String): Map<PartKey, String> {
        val result = LinkedHashMap<PartKey, String>()
        text.replace("\r", "").lines().forEachIndexed { index, line ->
            // Trailing spaces are part of the answer (the last row of a drawing), so the line is not trimmed.
            if (line.isBlank() || line.trimStart().startsWith("#")) return@forEachIndexed
            val m = LINE.matchEntire(line) ?: throw Malformed("$name line ${index + 1}: expected 'DD.P = answer', got '$line'")
            val key = PartKey(m.groupValues[1].toInt(), m.groupValues[2].toInt())
            if (key in result) throw Malformed("$name line ${index + 1}: $key is listed twice")
            result[key] = unescape(m.groupValues[3])
        }
        return result
    }

    fun read(path: Path, name: String): Map<PartKey, String> = if (path.exists()) parse(path.readText(), name) else emptyMap()

    fun formatLine(key: PartKey, answer: String): String = "$key = ${escape(answer)}"

    /** Appends lines for new answers; never touches an existing line. Returns the lines added. */
    fun append(path: Path, answers: Map<PartKey, String>): List<String> {
        if (answers.isEmpty()) return emptyList()
        val lines = answers.entries.sortedWith(compareBy({ it.key.day }, { it.key.part })).map { formatLine(it.key, it.value) }
        path.createParentDirectories()
        val existing = if (path.exists()) path.readText() else ""
        val separator = if (existing.isEmpty() || existing.endsWith("\n")) "" else "\n"
        path.appendText(separator + lines.joinToString("\n", postfix = "\n"))
        return lines
    }

    private fun escape(s: String) = s.replace("\\", "\\\\").replace("\r", "").replace("\n", "\\n")

    private fun unescape(s: String) = buildString {
        var i = 0
        while (i < s.length) {
            val c = s[i]
            if (c == '\\' && i + 1 < s.length) {
                when (s[i + 1]) {
                    'n' -> {
                        append('\n')
                        i += 2
                        continue
                    }
                    '\\' -> {
                        append('\\')
                        i += 2
                        continue
                    }
                }
            }
            append(c)
            i++
        }
    }
}
