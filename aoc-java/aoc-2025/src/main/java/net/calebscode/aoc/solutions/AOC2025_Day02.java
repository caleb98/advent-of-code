package net.calebscode.aoc.solutions;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Objects;
import java.util.stream.LongStream;

import net.calebscode.aoc.BasicSolution;

public class AOC2025_Day02 extends BasicSolution<Long> {
	
	private long singleRepeatSum = -1;
	private long multiRepeatSum = -1;
	
	public AOC2025_Day02() {
		super(2);
		
		var singleRepeats = new ArrayList<Long>();
		var multiRepeats = new ArrayList<Long>();
		
		var idRanges = Arrays.stream(input.asOneLine().split(","))
				.map(this::idRange)
				.map(LongStream::toArray)
				.toList();
		
		for (var range : idRanges) {
			for (var id : range) {
				if (isSingleRepeat(id)) {
					singleRepeats.add(id);
				}
				
				if (isMultiRepeat(id)) {
					multiRepeats.add(id);
				}
			}
		}
		
		singleRepeatSum = singleRepeats.stream().reduce(0L, Long::sum);
		multiRepeatSum = multiRepeats.stream().reduce(0L, Long::sum);
	}
	
	@Override
	public Long solveFirst() {
		return singleRepeatSum;
	}

	@Override
	public Long solveSecond() {
		return multiRepeatSum;
	}
 
	private LongStream idRange(String range) {
		var data = range.split("-");
		var start = Long.parseLong(data[0]);
		var end = Long.parseLong(data[1]);
		return LongStream.range(start, end + 1);
	}
	
	private boolean isSingleRepeat(long number) {
		var stringRep = String.valueOf(number);
		if (stringRep.length() % 2 != 0) {
			return false;
		}
		
		var half = stringRep.length() / 2;
		var a = stringRep.substring(0, half);
		var b = stringRep.substring(half);
		
		return Objects.equals(a, b);
	}
	
	private boolean isMultiRepeat(long number) {
		var stringRep = String.valueOf(number);
		var length = stringRep.length();
		
		
		for (int factor = 1; factor < length / 2 + 1; factor++) {
			if (length % factor != 0) {
				continue;
			}
			
			var base = stringRep.substring(0, factor);
			var allSame = true;
			
			for (int start = factor; start < length; start += factor) {
				var test = stringRep.substring(start, start + factor);
				if (!Objects.equals(test, base)) {
					allSame = false;
					break;
				}
			}
			
			if (allSame) {
				return true;
			}
		}
		
		return false;
	}
	
}
