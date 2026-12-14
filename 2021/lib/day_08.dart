import 'package:aoc_common/aoc.dart';

class Day08 extends Day {
  @override
  Object? part1(String input) => part01(input);

  @override
  Object? part2(String input) => part02(input);
}

int part01(String text) {
  final input = rows(text);
  final uniques = <int, int>{2: 1, 4: 4, 3: 7, 7: 8};
  final res = input
      .map((e) => e.split(' | ').last)
      .join(' ')
      .split(' ')
      .where((e) => uniques[e.length] != null)
      .length;
  return res;
}

int part02(String text) {
  final input = rows(text);
  final decodedOutputValues = <int>[];

  for (var entry in input.map((e) => e.replaceAll('\r', ' '))) {
    final decodedValues = {for (var i = 0; i < 10; i++) i: <String>[]};

    final blocks = entry.replaceAll(' | ', ' ').split(' ');
    for (var block in blocks) {
      switch (block.length) {
        case 2:
          decodedValues.addIfEmpty(1, block);
          break;
        case 4:
          decodedValues.addIfEmpty(4, block);
          break;
        case 3:
          decodedValues.addIfEmpty(7, block);
          break;
        case 7:
          decodedValues.addIfEmpty(8, block);
          break;
      }
    }

    for (var block in blocks.where((e) => e.length == 6)) {
      if (decodedValues[4]!.every((e) => block.contains(e)) &&
          decodedValues[7]!.every((e) => block.contains(e))) {
        decodedValues.addIfEmpty(9, block);
      } else if (decodedValues[7]!.every((e) => block.contains(e))) {
        decodedValues.addIfEmpty(0, block);
      } else {
        decodedValues.addIfEmpty(6, block);
      }
    }

    for (var block in blocks.where((e) => e.length == 5)) {
      if (decodedValues[1]!.every((e) => block.contains(e))) {
        decodedValues.addIfEmpty(3, block);
      } else if (decodedValues[9]!
          .every((e) => [decodedValues[1]!, block].join('').contains(e))) {
        decodedValues.addIfEmpty(5, block);
      } else {
        decodedValues.addIfEmpty(2, block);
      }
    }

    final encodedOutputValuesOfEntry = entry.split(' | ').last.split(' ');
    final decodedOutputValue = <String>[];

    for (var digit in encodedOutputValuesOfEntry) {
      for (var i = 0; i < 10; i++) {
        if (digit.split('').equalsTo(decodedValues[i]!)) {
          decodedOutputValue.add(i.toString());
          break;
        }
      }
    }
    decodedOutputValues.add(
      int.parse(decodedOutputValue.join()),
    );
  }

  return decodedOutputValues.reduce((a, b) => a + b);
}

extension on List {
  bool equalsTo(List other) {
    return (length == other.length) && every((item) => other.contains(item));
  }
}

extension on Map<int, List<String>> {
  void addIfEmpty(int key, String value) {
    if (this[key]!.isEmpty) {
      this[key] = value.split('');
    }
  }
}
