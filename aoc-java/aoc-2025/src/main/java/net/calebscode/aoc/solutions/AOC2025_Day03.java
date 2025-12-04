package net.calebscode.aoc.solutions;

import net.calebscode.aoc.BasicSolution;

public class AOC2025_Day03 extends BasicSolution<Long> {

	public AOC2025_Day03() {
		super(3);
	}
	
	@Override
	public Long solveFirst() {
		return input.stream()
			.map(this::getHighestBatteryPair)
			.reduce(0L, Long::sum);
	}

	@Override
	public Long solveSecond() {
		return input.stream()
			.map(bank -> {
				return getHighestBatteryCombo(bank, 12);
			})
			.reduce(0L, Long::sum);
	}
	
	private long getHighestBatteryPair(String bank) {
		long highest = 0;
		
		for (int i = 0; i < bank.length(); i++) {
			for (int j = i + 1; j < bank.length(); j++) {
				var value = Long.parseLong(bank.charAt(i) + "" + bank.charAt(j));
				if (value > highest) {
					highest = value;
				}
			}
		}
		
		return highest;
	}
	
	private long getHighestBatteryCombo(String bank, int numBatteries) {
		if (numBatteries > bank.length()) {
			throw new RuntimeException("numBatteries can't be greater than bank length");
		}
		
		var best = bank.substring(0, numBatteries);
		var bestValue = Long.valueOf(best);
		var remaining = bank.substring(numBatteries);
		
		while (remaining.length() > 0) {
			var next = remaining.charAt(0);
			var current = best;
			
			for (int swap = 0; swap < best.length(); swap++) {
				var left = current.substring(0, swap);
				var right = current.substring(swap + 1);
				var candidate = left + right + next;
				var candidateValue = Long.valueOf(candidate);
				if (candidateValue > bestValue) {
					best = candidate;
					bestValue = candidateValue;
				}
			}
			
			remaining = remaining.substring(1);
		}
		
		return bestValue;
	}

}
