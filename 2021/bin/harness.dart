import 'package:aoc_common/aoc.dart';
import 'package:Advent_of_Code_2021/day_01.dart' show Day01;
import 'package:Advent_of_Code_2021/day_02.dart' show Day02;
import 'package:Advent_of_Code_2021/day_03.dart' show Day03;
import 'package:Advent_of_Code_2021/day_04.dart' show Day04;
import 'package:Advent_of_Code_2021/day_05.dart' show Day05;
import 'package:Advent_of_Code_2021/day_06.dart' show Day06;
import 'package:Advent_of_Code_2021/day_07.dart' show Day07;
import 'package:Advent_of_Code_2021/day_08.dart' show Day08;
import 'package:Advent_of_Code_2021/day_09.dart' show Day09;
import 'package:Advent_of_Code_2021/day_10.dart' show Day10;

/// Dart has no reflection, so this map is 2021's registry of days.
void main(List<String> args) => runHarness({
  1: Day01.new,
  2: Day02.new,
  3: Day03.new,
  4: Day04.new,
  5: Day05.new,
  6: Day06.new,
  7: Day07.new,
  8: Day08.new,
  9: Day09.new,
  10: Day10.new,
}, args);
