import 'dart:math';

import 'package:aoc_common/aoc.dart';

class Day07 extends Day {
  @override
  Object? part1(String input) => part01(_crabs(input), _positions(input));

  @override
  Object? part2(String input) => part02(_crabs(input), _positions(input));
}

List<int> _crabs(String text) {
  final input = rows(text, ',');
  return input.map((e) => int.parse(e)).toList()..sort();
}

List<int> _positions(String text) {
  final crabs = _crabs(text);
  return [for (var i = crabs.first; i < crabs.last; i++) i];
}

int part01(
  List<int> crabs,
  List<int> positions,
) {
  var leastFuel = 0x7fffffff;
  for (var position in positions) {
    var fuelTank = 0;
    for (var crab in crabs) {
      fuelTank += (crab - position).abs();
    }
    if (leastFuel > fuelTank) {
      leastFuel = fuelTank;
    }
  }
  return leastFuel;
}

int part02(
  List<int> crabs,
  List<int> positions,
) {
  var leastFuel = 0x7fffffff;
  for (var position in positions) {
    var fuelTank = 0;
    for (var crab in crabs) {
      var step = 1;
      for (var i = min(crab, position); i < max(crab, position); i++) {
        fuelTank += step++;
      }
    }
    if (leastFuel > fuelTank) {
      leastFuel = fuelTank;
    }
  }
  return leastFuel;
}
