package aoc.runner

/** What a harness reported for one part. */
sealed interface PartResult {
    val part: Int

    data class Ok(override val part: Int, val answer: String, val nanos: Long) : PartResult
    data class NotImplemented(override val part: Int) : PartResult
    data class Error(override val part: Int, val message: String) : PartResult
}

/** Parses `AOC-RESULT {...}` lines. Anything else (debug output, broken lines) yields null. */
object ResultLine {
    const val PREFIX = "AOC-RESULT "
    const val LIMIT_PREFIX = "AOC-LIMIT "

    /** `AOC-LIMIT <seconds>`: the day's own time limit, or null for any other line. */
    fun parseLimit(line: String): Long? = if (line.startsWith(LIMIT_PREFIX)) line.substring(LIMIT_PREFIX.length).trim().toLongOrNull()?.takeIf { it > 0 } else null

    fun parse(line: String): PartResult? {
        if (!line.startsWith(PREFIX)) return null
        val fields = try {
            FlatJson(line.substring(PREFIX.length).trim()).parseObject()
        } catch (_: IllegalArgumentException) {
            return null
        }
        val part = (fields["part"] as? Long)?.toInt() ?: return null
        return when (fields["status"]) {
            "ok" -> {
                val answer = fields["answer"] as? String ?: return null
                val nanos = fields["nanos"] as? Long ?: return null
                PartResult.Ok(part, answer, nanos)
            }
            "not_implemented" -> PartResult.NotImplemented(part)
            "error" -> PartResult.Error(part, fields["message"] as? String ?: "unknown error")
            else -> null
        }
    }
}

/** Minimal parser for a flat JSON object whose values are strings or integers - all the protocol needs. */
private class FlatJson(private val s: String) {
    private var i = 0

    fun parseObject(): Map<String, Any> {
        val result = mutableMapOf<String, Any>()
        expect('{')
        skipWs()
        if (peek() == '}') {
            return result.also {
                i++
                end()
            }
        }
        while (true) {
            skipWs()
            val key = parseString()
            skipWs()
            expect(':')
            skipWs()
            result[key] = if (peek() == '"') parseString() else parseLong()
            skipWs()
            when (next()) {
                ',' -> continue
                '}' -> return result.also { end() }
                else -> fail()
            }
        }
    }

    private fun parseString(): String {
        expect('"')
        val sb = StringBuilder()
        while (true) {
            when (val c = next()) {
                '"' -> return sb.toString()
                '\\' -> when (val e = next()) {
                    '"', '\\', '/' -> sb.append(e)
                    'n' -> sb.append('\n')
                    'r' -> sb.append('\r')
                    't' -> sb.append('\t')
                    'b' -> sb.append('\b')
                    'f' -> sb.append('\u000c')
                    'u' -> {
                        require(i + 4 <= s.length) { "bad escape" }
                        sb.append(s.substring(i, i + 4).toInt(16).toChar())
                        i += 4
                    }
                    else -> fail()
                }
                else -> sb.append(c)
            }
        }
    }

    private fun parseLong(): Long {
        val start = i
        if (peek() == '-') i++
        while (i < s.length && s[i].isDigit()) i++
        return s.substring(start, i).toLongOrNull() ?: fail()
    }

    private fun skipWs() {
        while (i < s.length && s[i].isWhitespace()) i++
    }
    private fun peek(): Char = if (i < s.length) s[i] else fail()
    private fun next(): Char = if (i < s.length) s[i++] else fail()
    private fun expect(c: Char) {
        if (next() != c) fail()
    }
    private fun end() {
        skipWs()
        if (i != s.length) fail()
    }
    private fun fail(): Nothing = throw IllegalArgumentException("malformed result line")
}
