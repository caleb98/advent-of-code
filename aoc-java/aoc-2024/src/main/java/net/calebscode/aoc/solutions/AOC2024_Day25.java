package net.calebscode.aoc.solutions;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.stream.Collectors;

import net.calebscode.aoc.BasicSolution;
import net.calebscode.aoc.data.Pair;

public class AOC2024_Day25 extends BasicSolution<Long> {

	public AOC2024_Day25() {
		super(25);
	}
	
	@Override
	public Long solveFirst() {
		var data = input.splitByBlankLine();
		var keysAndLocks = data.parallelStream()
			.map(input -> input.asCharacterArray())
			.map(chars -> {
				boolean isLock = chars[0][0] == '#';
				
				List<Integer> heights = new ArrayList<>(5);
				for (int col = 0; col < chars.length; col++) {
					int total = 0;
					for (int row = 1; row < chars[0].length - 1; row++) {
						if (chars[col][row] == '#') total++;
					}
					heights.add(total);
				}
				
				return Pair.of(isLock, heights);
			})
			.collect(Collectors.groupingBy(
				pair -> pair.first,
				Collectors.mapping(
					pair -> pair.second,
					Collectors.toList()
				)
			));
		
		var locks = keysAndLocks.get(true);
		var keys = keysAndLocks.get(false);
		
		System.out.println("Locks:");
		for (var lock : locks) {
			System.out.printf("  %s\n", lock);
		}
		
		System.out.println("\nKeys:");
		for (var key : keys) {
			System.out.printf("  %s\n", key);
		}
		
		var uniqueMatches = new HashSet<LockKey>();
		
		for (var lock : locks) {
			for (var key : keys) {
				boolean noOverlaps = true;
				
				for (int i = 0; i < 5; i++) {
					if (lock.get(i) + key.get(i) > 5) {
						noOverlaps = false;
						break;
					}
				}
				
				if (noOverlaps) {
					uniqueMatches.add(new LockKey(lock, key));
				}
			}
		}
		
		return (long) uniqueMatches.size();
	}

	@Override
	public Long solveSecond() {
		// TODO Auto-generated method stub
		return null;
	}
	
	private record LockKey(List<Integer> lock, List<Integer> key) {}

}
