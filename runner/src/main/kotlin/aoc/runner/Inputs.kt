package aoc.runner

import java.net.URI
import java.net.http.HttpClient
import java.net.http.HttpRequest
import java.net.http.HttpResponse
import java.nio.file.Path
import java.time.Duration
import java.time.Instant
import java.time.ZoneOffset
import java.time.ZonedDateTime
import kotlin.io.path.createParentDirectories
import kotlin.io.path.exists
import kotlin.io.path.moveTo
import kotlin.io.path.readText
import kotlin.io.path.writeText

sealed interface InputOutcome {
    data class Ready(val path: Path) : InputOutcome
    data class Unavailable(val reason: String, val hint: String? = null) : InputOutcome
}

/** Finds a day's input, downloading it once from adventofcode.com when missing. */
class Inputs(private val repo: Repo, private val env: Map<String, String> = System.getenv()) {
    private val baseUrl = env["AOC_BASE_URL"] ?: "https://adventofcode.com"
    private val client by lazy { HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10)).build() }

    fun ensure(year: Int, day: Int): InputOutcome {
        val path = repo.input(year, day)
        if (path.exists()) return InputOutcome.Ready(path)
        if (Instant.now() < releaseOf(year, day)) return InputOutcome.Unavailable("not released yet")
        val token = sessionToken()
            ?: return InputOutcome.Unavailable("no input, set AOC_SESSION", TOKEN_HINT)
        return download(year, day, token, path)
    }

    private fun download(year: Int, day: Int, token: String, path: Path): InputOutcome {
        val request = HttpRequest.newBuilder(URI("$baseUrl/$year/day/$day/input"))
            .header("Cookie", "session=$token")
            .header("User-Agent", USER_AGENT)
            .timeout(Duration.ofSeconds(30))
            .GET().build()
        val response = try {
            client.send(request, HttpResponse.BodyHandlers.ofString())
        } catch (e: Exception) {
            return InputOutcome.Unavailable("download failed: ${e.message ?: e::class.simpleName}")
        }
        if (response.statusCode() != 200) {
            val hint = if (response.statusCode() in listOf(400, 401, 500)) "the session token may have expired; $TOKEN_HINT" else null
            return InputOutcome.Unavailable("download failed: HTTP ${response.statusCode()}", hint)
        }
        // Write to a temp file first so an interrupted download never leaves a half input behind.
        val tmp = path.resolveSibling(path.fileName.toString() + ".part")
        tmp.createParentDirectories()
        tmp.writeText(response.body())
        tmp.moveTo(path, overwrite = true)
        return InputOutcome.Ready(path)
    }

    fun sessionToken(): String? {
        env["AOC_SESSION"]?.trim()?.takeIf { it.isNotEmpty() }?.let { return it }
        val file = repo.root.resolve(".aoc-session")
        return if (file.exists()) file.readText().trim().takeIf { it.isNotEmpty() } else null
    }

    companion object {
        const val USER_AGENT = "github.com/Dohmanlechx/advent-of-code solution runner"
        const val TOKEN_HINT = "set the AOC_SESSION environment variable or put your adventofcode.com session cookie in .aoc-session at the repo root"

        /** Puzzles unlock at midnight US Eastern time, i.e. 05:00 UTC. */
        fun releaseOf(year: Int, day: Int): Instant = ZonedDateTime.of(year, 12, day, 5, 0, 0, 0, ZoneOffset.UTC).toInstant()
    }
}
