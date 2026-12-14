# Advent of Code

All of David's Advent of Code solutions in one place, plus a runner that executes them and checks
their answers.

## Language

### Puzzles

**Year**:
One December of Advent of Code puzzles, e.g. 2025.
_Avoid_: event, season

**Day**:
One puzzle within a year, identified by year + day number.
_Avoid_: puzzle, problem

**Part**:
Part 1 or part 2 of a day; answers and statuses are always per part.
_Avoid_: star, level

**Input**:
The personal puzzle input for a day.
_Avoid_: data, resource

**Example**:
A small sample input copied from the puzzle text; a day can have several, numbered.
_Avoid_: test input

### Solving

**Solution**:
The code that solves a day. Never the correct value.
_Avoid_: solver, impl

**Answer**:
The value a part returned on a given run.
_Avoid_: result, output

**Expected answer**:
The confirmed correct value for a part, as recorded in the repo. For drawn (ASCII-art) answers it
is the drawing itself, not the letters submitted to AoC.
_Avoid_: known answer, solution

**Accept**:
To turn a new answer into an expected answer, after confirming it on the AoC site.
_Avoid_: save, lock

### Running

**Status**:
The verdict for one part on a run: pass, FAIL, new, not implemented, error, timeout, or skipped.
Only FAIL, error and timeout make a run fail.
_Avoid_: result, outcome

**Skipped**:
A status for a day that could not be run here, always with a reason (no input, Dart not found).
_Avoid_: ignored, missing

**Harness**:
The per-language program the runner starts to run one day.
_Avoid_: executor, worker

**Solve time**:
Time spent computing one part, measured by the harness.
_Avoid_: duration, runtime

**Wall time**:
Time for the whole day's process, including startup, measured by the runner.
_Avoid_: duration, runtime
