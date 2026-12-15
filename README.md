# Advent of Code

All my Advent of Code solutions (2020-2025) in one repo, plus `aoc`, a terminal runner that runs them,
checks the answers and shows how long each part took.

```
$ ./aoc 2025 1
Year  Day  Part  Answer                Status       Solve       Wall
2025  01   1     1195                  pass        13.9ms    141.7ms
2025  01   2     6770                  pass         4.9ms

2 pass, 0 FAIL
```

## Setup

1. **A JDK (17 or newer) to start Gradle.** The build itself uses JDK 25, which Gradle downloads on the first
   build (needs network once). The launchers always run on that JDK, whatever `java` is on your PATH.
2. **Dart (optional)**, only for 2021: install the Dart SDK and make sure `dart` is on your PATH.
   Without it, 2021's days show as `skipped (dart not found)` and everything else still runs.
3. **Your session cookie**, so missing inputs can be downloaded:
   1. Log in to adventofcode.com.
   2. Open the browser's developer tools (Cmd+Opt+I on macOS, F12 on Windows) and find the site's cookies:
      Chrome/Edge: Application > Cookies > `https://adventofcode.com`; Firefox and Safari: Storage > Cookies
      (Safari needs Settings > Advanced > "Show features for web developers").
   3. Copy the value of the `session` cookie (a long hex string) and either put it in a file named
      `.aoc-session` in the repo root (gitignored), or set the environment variable `AOC_SESSION` (it wins
      over the file).

   The cookie expires after a while. When downloads start failing with an HTTP error (the runner then
   says the token may have expired), repeat these steps to get a fresh one.

Inputs are downloaded once to `inputs/<year>/<dd>.txt` (gitignored: AoC asks that inputs are not published)
and never fetched again. Puzzles that are not released yet are never requested.

Run `./aoc` on macOS/Linux, `aoc.bat` on Windows (`.\aoc.bat` in PowerShell, which does not run programs
from the current folder by name). The first run builds the runner; later runs only rebuild
what changed.

## Commands

```
aoc                          menu: pick a year, then a day or all days
aoc 2025                     run one year
aoc 2025 1                   run one day
aoc --all                    run every year
aoc 2025 1 --example [N]     run on examples/2025/01.txt (or 01-N.txt), compares nothing
aoc 2025 1 --accept          save "new" answers as expected (year or day runs only)
aoc 2025 --timeout 120       stop a day after 120 s instead of 60
aoc 2025 --output            show what solutions print (always shown when running one day)
aoc new 2026 1               scaffold a day (and the year, if new)
```

Statuses: `pass`, `FAIL (expected X)`, `new` (no expected answer yet), `not implemented`, `error`,
`timeout`, `skipped (reason)`, `example`. Only FAIL, error and timeout make the run exit with a failure.

**Solve time** is measured by the solution's own process around each part. **Wall time** is the whole
day's process, including JVM or Dart startup.

## Adding a day (December 2026)

```
aoc new 2026 1                 # creates 2026/src/main/kotlin/y2026/Day01.kt, examples/2026/01.txt,
                               # answers/2026.txt (new year), and downloads the input
# paste the example from the puzzle into examples/2026/01.txt
aoc 2026 1 --example           # iterate until the example answer is right
aoc 2026 1                     # run on your input, submit on the AoC site
aoc 2026 1 --accept            # lock the confirmed answer in as expected
```

A new year needs no other edits: Gradle includes every `20XX/` folder by itself. A day is a class with two
functions that get the input as text (no `\r`, no trailing newline):

```kotlin
package y2026

import aoc.Day
import aoc.NotImplemented

class Day01 : Day {
    override fun part1(input: String): Any? = NotImplemented
    override fun part2(input: String): Any? = NotImplemented
}
```

Every day file ends with `fun main() { Day01().runHere() }`: press the IDE's run/debug arrow next to it
to run that day in-process on its input (breakpoints work; `runHere(example = 1)` uses the example). Open the
repo in IntelliJ as a Gradle project for that.

`aoc.rows()` and `aoc.ints()` in `kotlin-common` help with parsing. `println` freely: when you run one day
(or pass `--output`), what a solution prints on stdout is shown under its rows once the day finishes, up to
200 lines. stderr is only shown when a day crashes. A known-slow day can ask for more than the 60 s default with
`override val timeoutSeconds = 600L` (an explicit `--timeout` still wins).

## Layout

```
aoc, aoc.bat          launchers: build if needed, then start the runner on the build's JDK
runner/               the runner (Kotlin + Mordant); end-to-end tests run it against a fixture year
kotlin-common/        Day contract, the Kotlin harness and parsing helpers
dart-common/          the same for Dart years
2020/ 2022/ ... 2025/ Kotlin solutions, one class per day
2021/                 Dart solutions; bin/harness.dart lists its days
answers/<year>.txt    expected answers, one line per part: 01.1 = 1195 (drawings use \n)
examples/<year>/      example inputs from the puzzle texts
inputs/               your inputs (gitignored, downloaded)
```

The runner never calls solution code itself: it starts one process per day and reads its results
(see `docs/adr/0001-one-subprocess-per-day.md`). Terms used in the code are in `CONTEXT.md`.

Tests: `./gradlew test` (Windows: `gradlew.bat test`).
