package net.calebscode.aoc.solutions;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;

import net.calebscode.aoc.BasicSolution;

public class AOC2025_Day07 extends BasicSolution<Long> {

	public AOC2025_Day07() {
		super(7);
	}
	
	@Override
	public Long solveFirst() {
		var lines = new ArrayList<>(input.getLines());
		int splits = 0;
		
		for (int i = 0; i < lines.size() - 1; i++) {
			var curr = lines.get(i).toCharArray();
			var next = lines.get(i + 1).toCharArray();
			
			for (int j = 0; j < curr.length; j++) {
				switch (curr[j]) {

					case '|':
					case 'S':
						if (next[j] == '^') {
							splits++;
							if (j > 0) next[j - 1] = '|';
							if (j < next.length - 1) next[j + 1] = '|';
						}
						else {
							next[j] = '|';
						}
						
						break;
						
					default:
						break;
				
				}
			}
			
			lines.set(i + 1, new String(next));
		}
		
		return (long) splits;
	}

	@Override
	public Long solveSecond() {
		var lines = new ArrayList<>(input.getLines());
		var columns = lines.getFirst().length();
		
		var timelines = new long[columns];
		
		var start = lines.getFirst().indexOf('S');
		timelines[start] = 1;
		
		for (int i = 0; i < lines.size(); i++) {
			var line = lines.get(i).toCharArray();
			var nextTimelines = new long[columns];
			
			for (int j = 0; j < timelines.length; j++) {
				if (timelines[j] > 0) {
					if (line[j] == '^') {
						var splitTimelines = timelines[j];
						
						if (j > 0) {
							nextTimelines[j - 1] += splitTimelines;
						}
						
						if (j < line.length - 1) {
							nextTimelines[j + 1] += splitTimelines;
						}
					}
					else {
						nextTimelines[j] += timelines[j];
					} 
				}
			}
			
			timelines = nextTimelines;
		}
		
		return Arrays.stream(timelines).reduce(0, Long::sum);
	}
}

















