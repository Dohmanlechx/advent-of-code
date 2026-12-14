import 'package:aoc_common/aoc.dart';

class Day03 extends Day {
  @override
  Object? part1(String input) => part01(input);

  @override
  Object? part2(String input) => part02(input);
}

Object? part01(String text) {
  final report = rows(text);
  var gamma = '';

  for (var i = 0; i < report.bitCount; i++) {
    gamma += report.containsMostOnesAtIndex(i) ? '1' : '0';
  }

  final epsilon = gamma.inverted;
  final res = gamma.toDecimal * epsilon.toDecimal;
  return res;
}

Object? part02(String text) {
  var reportGenerator = rows(text);
  var reportScrubber = rows(text);

  for (var i = 0; i < reportGenerator.bitCount; i++) {
    if (reportGenerator.length > 1) {
      reportGenerator = reportGenerator.containsMostOnesAtIndex(i)
          ? reportGenerator.filteredOn(i, '1')
          : reportGenerator.filteredOn(i, '0');
    }
    if (reportScrubber.length > 1) {
      reportScrubber = reportScrubber.containsMostOnesAtIndex(i)
          ? reportScrubber.filteredOn(i, '0')
          : reportScrubber.filteredOn(i, '1');
    }
    if (reportGenerator.length == 1 && reportScrubber.length == 1) {
      break;
    }
  }

  final res = reportGenerator.first.toDecimal * reportScrubber.first.toDecimal;
  return res;
}

extension StringExts on String {
  int get toDecimal => int.parse(this, radix: 2);

  String get inverted => split('').map((e) => e == '1' ? '0' : '1').join();
}

extension ListStringExts on List<String> {
  int get bitCount => first.length;

  int countOf(int index, String c) =>
      map((e) => e[index]).where((e) => e == c).length;

  List<String> filteredOn(int index, String c) =>
      List.of(this).where((e) => e[index] == c).toList();

  bool containsMostOnesAtIndex(int index) =>
      countOf(index, '1') >= countOf(index, '0');
}
