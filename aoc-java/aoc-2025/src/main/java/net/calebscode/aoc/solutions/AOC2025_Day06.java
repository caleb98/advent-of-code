package net.calebscode.aoc.solutions;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.stream.Collectors;

import net.calebscode.aoc.BasicSolution;

public class AOC2025_Day06 extends BasicSolution<Long> {

	public AOC2025_Day06() {
		super(6);
	}
	
	@Override
	public Long solveFirst() {
		var splitLines = input.stream()
				.map(String::trim)
				.map(line -> line.split("\\s+")).toList();
		var numProblems = splitLines.get(0).length;
		
		long sum = 0;
		for (int i = 0; i < numProblems; i++) {
			var values = new ArrayList<Long>();
			for (int j = 0; j < splitLines.size() - 1; j++) {
				values.add(Long.parseLong(splitLines.get(j)[i]));
			}
			
			char op = splitLines.getLast()[i].charAt(0);
			long result;
			switch (op) {
			
				case '*':
					result = values.stream().reduce(1L, (a, b) -> a * b);
					break;
					
				case '+':
					result = values.stream().reduce(0L, Long::sum);
					break;
			
				default:
					throw new RuntimeException("Unrecognized operator: " + op);
			
			}
			
			sum += result;
		}
		
		return sum;
	}

	@Override
	public Long solveSecond() {
		var lines = new ArrayList<>(input.getLines());
		var ops = Arrays.stream(lines.getLast().trim().split("\s+")).map(s -> s.charAt(0)).toList();
		lines.removeLast();

		var lineLength = lines.getFirst().length();
		long sum = 0;
		
		int problemIndex = 0;
		char currentOp = ops.get(0);
		long currentProblem = currentOp == '*' ? 1L : 0L;
		
		for (int i = 0; i < lineLength; i++) {
			var iCopy = i;
			var currentDigits = lines.stream().map(l -> l.charAt(iCopy)).toList();
			
			if (currentDigits.stream().allMatch(c -> c == ' ')) {
				sum += currentProblem;
				problemIndex++;
				currentOp = ops.get(problemIndex);
				currentProblem = currentOp == '*' ? 1L : 0L;
			}
			else {
				String numString = "";
				for (var digit : currentDigits) {
					numString += digit;
				}
				var num = Long.parseLong(numString.trim());
				
				if (currentOp == '*') {
					currentProblem *= num;
				}
				else {
					currentProblem += num;
				}
			}
		}
		
		sum += currentProblem;
		
		return sum;
	}
	
	private long sumDigits(String number) {
		long sum = 0;
		for (char c : number.toCharArray()) {
			sum += (c - '0');
		}
		return sum;
	}

}
