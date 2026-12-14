import 'package:aoc_common/aoc.dart';

class Day06 extends Day {
  @override
  Object? part1(String input) => calculateFish(input, 80);

  @override
  Object? part2(String input) => calculateFish(input, 256);
}

int calculateFish(String text, int days) {
  final input = rows(text, ',');

  var fishList = input.map((e) => int.parse(e)).toList();

  final fishOfTimer = <int, int>{
    0: fishList.where((e) => e == 0).length,
    1: fishList.where((e) => e == 1).length,
    2: fishList.where((e) => e == 2).length,
    3: fishList.where((e) => e == 3).length,
    4: fishList.where((e) => e == 4).length,
    5: fishList.where((e) => e == 5).length,
    6: fishList.where((e) => e == 6).length,
    7: fishList.where((e) => e == 7).length,
    8: fishList.where((e) => e == 8).length,
  };

  for (var i = 0; i < days; i++) {
    final drainedFishCount = fishOfTimer[0];
    for (var j = 0; j <= 8; j++) {
      if (j == 6) {
        fishOfTimer[j] = fishOfTimer[j + 1]! + drainedFishCount!;
      } else if (j < 8) {
        fishOfTimer[j] = fishOfTimer[j + 1]!;
      } else {
        fishOfTimer[8] = drainedFishCount!;
      }
    }
  }

  final res = fishOfTimer.values
      .fold(0, (int previousValue, int element) => previousValue + element);

  return res;
}
