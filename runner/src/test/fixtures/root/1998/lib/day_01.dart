import 'package:aoc_common/aoc.dart';

/// Passes both parts: sum and count of the numbers.
class Day01 extends Day {
  @override
  Object? part1(String input) =>
      input.split('\n').map(int.parse).reduce((a, b) => a + b);

  @override
  Object? part2(String input) => input.split('\n').length;
}
