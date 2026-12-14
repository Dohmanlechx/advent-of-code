import 'package:aoc_common/aoc.dart';

class Day01 extends Day {
  @override
  Object? part1(String input) => part01(input);

  @override
  Object? part2(String input) => part02(input);
}

Object? part01(String text) {
  final input = rows(text);
  final depths = input.map((e) => int.parse(e)).toList();
  var increments = 0;

  for (var i = 1; i < input.length; i++) {
    if (depths[i] > depths[i - 1]) {
      increments++;
    }
  }

  return increments;
}

Object? part02(String text) {
  final input = rows(text);
  final depths = input.map((e) => int.parse(e)).toList();
  var increments = 0;

  for (var i = 0; i < input.length - 3; i++) {
    final sum = depths[i] + depths[i + 1] + depths[i + 2];
    final sum2 = depths[i + 1] + depths[i + 2] + depths[i + 3];
    if (sum2 > sum) {
      increments++;
    }
  }

  return increments;
}
