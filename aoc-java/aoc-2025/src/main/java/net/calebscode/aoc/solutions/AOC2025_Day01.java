package net.calebscode.aoc.solutions;

import net.calebscode.aoc.BasicSolution;

public class AOC2025_Day01 extends BasicSolution<Integer> {

	private int zeroEndings = 0;
	private int zeroCrossings = 0;
	
	public AOC2025_Day01() {
		super(1);
		
		int x = Math.floorMod(-4, 5);
		
		var lines = input.getLines();
		var dial = 50;
		
		for (var line : lines) {
			var direction = line.charAt(0);
			var distance = Integer.parseInt(line.substring(1));
			var movement = (direction == 'L' ? -1 : 1) * distance;
			
			var newDial = dial + movement;
			
			if (newDial >= 100) {
				zeroCrossings += newDial / 100;
			}
			else if (newDial < 0) {
				zeroCrossings += -newDial / 100;
				// Unless we're already at zero, then moving into the negatives means
				// we have at least one zero crossing.
				if (dial != 0) {
					zeroCrossings += 1;
				}
			}
			else if (newDial == 0) {
				zeroCrossings += 1;
			}
			
			dial = Math.floorMod(newDial, 100);
			if (dial == 0) {
				zeroEndings += 1;
			}
		}
	}
	
	@Override
	public Integer solveFirst() {
		return zeroEndings;
	}

	@Override
	public Integer solveSecond() {
		return zeroCrossings;
	}

}
