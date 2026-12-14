import 'package:aoc_common/aoc.dart';

class Day09 extends Day {
  @override
  Object? part1(String input) => part01(input);
}

int part01(String text) {
  final input = rows(text);
  final heightMap = List.generate(input.length, (index) => <int>[]);

  for (var i = 0; i < input.length; i++) {
    for (var c in input[i].replaceAll('\r', '').split('')) {
      heightMap[i].add(int.parse(c));
    }
  }

  final lowestPoints = <int>[];

  for (var i = 0; i < heightMap.length; i++) {
    for (var j = 0; j < heightMap[0].length; j++) {
      var left = 10;
      var up = 10;
      var right = 10;
      var down = 10;

      try {
        right = heightMap[i][j + 1];
      } catch (_) {}

      try {
        left = heightMap[i][j - 1];
      } catch (_) {}

      try {
        up = heightMap[i - 1][j];
      } catch (_) {}

      try {
        down = heightMap[i + 1][j];
      } catch (_) {}

      if (heightMap[i][j] < left &&
          heightMap[i][j] < up &&
          heightMap[i][j] < right &&
          heightMap[i][j] < down) {
        lowestPoints.add(heightMap[i][j]);
      }
    }
  }

  return lowestPoints
      .map((e) => e = e + 1)
      .reduce((a, b) => a + b);
}
