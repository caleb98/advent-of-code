package net.calebscode.aoc.solutions;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import net.calebscode.aoc.BasicSolution;
import net.calebscode.aoc.data.Pair;

public class AOC2024_Day22 extends BasicSolution<Long> {

	public AOC2024_Day22() {
		super(22);
	}
	
	@Override
	public Long solveFirst() {
		var secrets = input.getLines().parallelStream()
				.map(Long::parseLong)
				.toList();
		
		return secrets.parallelStream()
				.mapToLong(secret -> getNthSecret(secret, 2000))
				.sum();
	}

	static long finished = 0;
	
	@Override
	public Long solveSecond() {
		var bananaData = input.getLines().parallelStream()
				.map(Long::parseLong)
				.map(startSecret -> getBananaData(startSecret, 2000))
				.toList();
		
		var allPatterns = bananaData.parallelStream()
				.flatMap(data -> getAllChangePatterns(data).stream())
				.collect(Collectors.toSet());
		
		long total = allPatterns.size();
		var lock = new Object();
		
		var patternSellValues = allPatterns.parallelStream()
			.map(pattern -> {
				long totalSellValue = 0;
				for (var data : bananaData) {
					totalSellValue += getSellValueForChangePattern(data, pattern);
				}
				
				synchronized (lock) {
					finished++;
					double percent = (double) finished / total * 100.0;
					System.out.printf("%d/%d (%.2f%%)\n", finished, total, percent);
				}
				
				return Pair.of(pattern, totalSellValue);
			})
			.filter(pair -> pair.second > 0)
			.collect(Collectors.groupingBy(pair -> pair.second))
			.entrySet().parallelStream()
			.collect(Collectors.toMap(
				entry -> entry.getKey(),
				entry -> entry.getValue().parallelStream().map(pair -> pair.first).toList()
			));
		
		var bestSell = patternSellValues.entrySet().parallelStream()
				.sorted((a, b) -> -Long.compare(a.getKey(), b.getKey()))
				.toList();
		
		var bestValue = bestSell.getFirst().getKey();
		var bestPattern = bestSell.getFirst().getValue();
		
		System.out.println("Best Value: " + bestValue);
		System.out.println(bestPattern);
		
		return bestValue;
	}
	
	private Set<List<Long>> getAllChangePatterns(List<BananaData> allData) {
		var patterns = new HashSet<List<Long>>();
		for (int i = 1; i <= allData.size() - 4; i++) {
			patterns.add(List.of(
				allData.get(i).change,
				allData.get(i + 1).change,
				allData.get(i + 2).change,
				allData.get(i + 3).change	
			));
		}
		return patterns;
	}
	
	private long getSellValueForChangePattern(List<BananaData> allData, List<Long> pattern) {
		if (pattern.size() == 0) throw new IllegalArgumentException("Pattern cannot have length 0");
		for (int i = 0; i <= allData.size() - pattern.size(); i++) {
			boolean matchesPattern = true;
			
			for (int j = 0; j < pattern.size(); j++) {
				if (allData.get(i + j).change != pattern.get(j)) {
					matchesPattern = false;
					break;
				}
			}
			
			if (matchesPattern) {
				return allData.get(i + 3).buy;
			}
		}
		
		return 0;
	}
	
	private List<BananaData> getBananaData(long startSecret, int length) {
		var data = new ArrayList<BananaData>(length + 1);
		data.add(new BananaData(startSecret, startSecret % 10, Long.MAX_VALUE));
		
		for (int i = 0; i < length; i++) {
			data.add(data.getLast().getNext());
		}
		
		return data;
	}
	
	private long getNthSecret(long start, long n) {
		long current = start;
		for (int i = 0; i < n; i++) {
			current = getNextSecret(current);
		}
		return current;
	}
	
	private static long getNextSecret(long current) {
		current ^= current * 64;
		current %= 16777216L;
		current ^= current / 32;
		current %= 16777216L;
		current ^= current * 2048;
		current %= 16777216L;
		return current;
	}
	
	private record BananaData(long secret, long buy, long change) {
		
		BananaData getNext() {
			long nextSecret = getNextSecret(secret);
			long nextBuy = nextSecret % 10;
			long change = nextBuy - buy;
			return new BananaData(nextSecret, nextBuy, change);
		}
		
		@Override
		public final String toString() {
			return String.format("%10d: %d (%d)", secret, buy, change);
		}
		
	}

}
