package aoc.runner

import com.sun.net.httpserver.HttpServer
import java.net.InetSocketAddress
import java.util.concurrent.CopyOnWriteArrayList
import kotlin.io.path.deleteExisting
import kotlin.io.path.exists
import kotlin.io.path.readText
import kotlin.io.path.writeText
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/** A stand-in for adventofcode.com that records every request. */
class FakeAoc {
    data class Request(val path: String, val cookie: String?, val userAgent: String?)

    val requests = CopyOnWriteArrayList<Request>()
    private val server = HttpServer.create(InetSocketAddress("127.0.0.1", 0), 0).apply {
        createContext("/") { ex ->
            requests += Request(ex.requestURI.path, ex.requestHeaders.getFirst("Cookie"), ex.requestHeaders.getFirst("User-Agent"))
            val body = "1\n2\n3\n4\n".toByteArray()
            ex.sendResponseHeaders(200, body.size.toLong())
            ex.responseBody.use { it.write(body) }
        }
        start()
    }
    val url = "http://127.0.0.1:${server.address.port}"

    fun stop() = server.stop(0)
}

class InputsTest {
    private val repo = FixtureRepo()
    private val aoc = FakeAoc()

    @AfterTest
    fun stop() = aoc.stop()

    @Test
    fun `a missing input is downloaded once and reused without any network call`() {
        repo.file("inputs/1999/01.txt").deleteExisting()
        val env = mapOf("AOC_BASE_URL" to aoc.url, "AOC_SESSION" to "secret-token")

        val first = repo.run("1999", "1", env = env)
        assertContains(first.row(1999, 1, 1), "pass")
        assertEquals(listOf("/1999/day/1/input"), aoc.requests.map { it.path })
        assertEquals("session=secret-token", aoc.requests.single().cookie)
        assertTrue(aoc.requests.single().userAgent!!.contains("github.com/"), "User-Agent names the repo")
        assertEquals("1\n2\n3\n4\n", repo.file("inputs/1999/01.txt").readText())

        val second = repo.run("1999", "1", env = env)
        assertContains(second.row(1999, 1, 1), "pass")
        assertEquals(1, aoc.requests.size, "no second download")
    }

    @Test
    fun `without a session token the user is told how to set one and the other days still run`() {
        repo.file("inputs/1999/01.txt").deleteExisting()
        val run = repo.run("1999", "--timeout", "2", env = mapOf("AOC_BASE_URL" to aoc.url))
        assertContains(run.row(1999, 1, 1), "skipped (no input, set AOC_SESSION)")
        assertContains(run.out + run.err, ".aoc-session")
        assertContains(run.row(1999, 6, 2), "pass")
        assertTrue(aoc.requests.isEmpty())
    }

    @Test
    fun `the token is read from the token file when the variable is not set`() {
        repo.file("inputs/1999/01.txt").deleteExisting()
        repo.file(".aoc-session").writeText("file-token\n")
        repo.run("1999", "1", env = mapOf("AOC_BASE_URL" to aoc.url))
        assertEquals("session=file-token", aoc.requests.single().cookie)
    }

    @Test
    fun `the environment variable wins over the token file`() {
        repo.file("inputs/1999/01.txt").deleteExisting()
        repo.file(".aoc-session").writeText("file-token")
        repo.run("1999", "1", env = mapOf("AOC_BASE_URL" to aoc.url, "AOC_SESSION" to "env-token"))
        assertEquals("session=env-token", aoc.requests.single().cookie)
    }

    @Test
    fun `no download is attempted for a puzzle that has not been released`() {
        val run = repo.run("2999", "1", env = mapOf("AOC_BASE_URL" to aoc.url, "AOC_SESSION" to "t"))
        assertContains(run.row(2999, 1, 1), "skipped (not released yet)")
        assertTrue(aoc.requests.isEmpty())
        assertFalse(repo.file("inputs/2999/01.txt").exists())
        assertEquals(0, run.exitCode)
    }
}
