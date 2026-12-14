# One subprocess per day, for every language

The runner never calls solution code directly; it starts a harness process per day and reads
`AOC-RESULT` lines from its stdout. This keeps Kotlin and Dart (2021) on the same path, isolates
crashes, infinite loops and memory blowups to one day, and lets the runner measure real wall time.
The cost is ~0.5 s of JVM/Dart startup per day and cold (un-JITted) solve times, which we accept;
calling Kotlin days in-process would be faster but would need a second code path for Dart and lose
the isolation.
