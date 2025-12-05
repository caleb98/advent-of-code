package net.calebscode.aoc.solutions;

import net.calebscode.aoc.BasicSolution;
import net.calebscode.aoc.numeric.Range;
import net.calebscode.aoc.numeric.RangeSet;

public class AOC2025_Day05 extends BasicSolution<Long> {

	public AOC2025_Day05() {
		super(5);
	}
	
	@Override
	public Long solveFirst() {
		var sections = input.splitByBlankLine();
		
		var freshRanges = sections.get(0);
		var freshRangeSet = freshRanges
			.parallelStream()
			.map(s -> {
				var parts = s.split("-");
				var start = Long.parseLong(parts[0]);
				var end = Long.parseLong(parts[1]);
				return new Range(start, end + 1);
			})
			.map(RangeSet::new)
			.reduce(RangeSet::union)
			.get();
		
		var numFresh = sections.get(1)
			.stream()
			.map(Long::parseLong)
			.filter(freshRangeSet::contains)
			.count();
		
		return numFresh;
	}

	@Override
	public Long solveSecond() {
		var sections = input.splitByBlankLine();
		
		var freshRanges = sections.get(0);
		var freshRangeSet = freshRanges
			.parallelStream()
			.map(s -> {
				var parts = s.split("-");
				var start = Long.parseLong(parts[0]);
				var end = Long.parseLong(parts[1]);
				return new Range(start, end + 1);
			})
			.map(RangeSet::new)
			.reduce(RangeSet::union)
			.get();
		
		return freshRangeSet.length();
	}

}
