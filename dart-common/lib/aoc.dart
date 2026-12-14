/// Day contract and harness for Dart years. The runner starts `bin/harness.dart <year> <day> <inputPath>`
/// in a year folder; each part is reported on stdout as an `AOC-RESULT` line.
library;

import 'dart:convert';
import 'dart:io';

/// One day of Advent of Code. Gets the whole input as text, returns the answer per part.
abstract class Day {
  Object? part1(String input);
  Object? part2(String input) => notImplemented;
}

/// Returned by a part that is not solved yet; shown as "not implemented", never as an error.
const notImplemented = NotImplemented._();

class NotImplemented {
  const NotImplemented._();
}

/// Splits the input on [separator]; items are not trimmed (2021's reader did not trim either).
List<String> rows(String input, [String separator = '\n']) => input.split(separator);

/// Runs one day. [days] maps day numbers to constructors - Dart has no reflection, so this is the year's registry.
void runHarness(Map<int, Day Function()> days, List<String> args) {
  if (args.length != 3) {
    stderr.writeln('usage: harness <year> <day> <inputPath>');
    exitCode = 2;
    return;
  }
  final day = int.parse(args[1]);
  final make = days[day];
  if (make == null) {
    for (final part in [1, 2]) {
      _report({'part': part, 'status': 'error', 'message': 'day $day is not in the days map of bin/harness.dart'});
    }
    return;
  }
  final input = File(args[2]).readAsStringSync().replaceAll('\r', '').replaceFirst(RegExp(r'\n+$'), '');
  final solution = make();
  _runPart(1, () => solution.part1(input));
  _runPart(2, () => solution.part2(input));
}

void _runPart(int part, Object? Function() solve) {
  final watch = Stopwatch()..start();
  Map<String, Object> result;
  try {
    final answer = solve();
    final nanos = watch.elapsedMicroseconds * 1000;
    if (identical(answer, notImplemented)) {
      result = {'part': part, 'status': 'not_implemented'};
    } else if (answer == null) {
      result = {'part': part, 'status': 'error', 'message': 'part returned no answer (null)'};
    } else {
      result = {'part': part, 'status': 'ok', 'answer': answer.toString(), 'nanos': nanos};
    }
  } catch (e) {
    result = {'part': part, 'status': 'error', 'message': '${e.runtimeType}: $e'};
  }
  _report(result);
}

void _report(Map<String, Object> result) {
  // Start on a fresh line in case the solution printed without a trailing newline.
  // Pure ASCII: the runner then reads the same answer whatever the console code page is (Windows).
  final json = jsonEncode(result).codeUnits.map((c) => c > 0x7e ? '\\u${c.toRadixString(16).padLeft(4, '0')}' : String.fromCharCode(c)).join();
  stdout.write('\nAOC-RESULT $json\n');
}
