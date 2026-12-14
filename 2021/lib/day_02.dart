import 'package:aoc_common/aoc.dart';

class Day02 extends Day {
  @override
  Object? part1(String input) => part01(input);

  @override
  Object? part2(String input) => part02(input);
}

Object? part01(String text) {
  final input = rows(text);
  var horizontal = 0;
  var depth = 0;

  for (final command in input) {
    final direction = command.split(' ').first;
    final units = int.parse(command.split(' ').last);

    switch (direction) {
      case 'forward':
        horizontal += units;
        break;
      case 'down':
        depth += units;
        break;
      case 'up':
        depth -= units;
        break;
    }
  }

  final res = horizontal * depth;

  return res;
}

Object? part02(String text) {
  final input = rows(text);
  var horizontal = 0;
  var depth = 0;
  var aim = 0;

  for (final command in input) {
    final direction = command.split(' ').first;
    final units = int.parse(command.split(' ').last);

    switch (direction) {
      case 'forward':
        horizontal += units;
        depth += (aim * units);
        break;
      case 'down':
        aim += units;
        break;
      case 'up':
        aim -= units;
        break;
    }
  }

  final res = horizontal * depth;

  return res;
}
