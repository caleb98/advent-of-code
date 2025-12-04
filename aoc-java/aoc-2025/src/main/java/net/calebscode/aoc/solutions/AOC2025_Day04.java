package net.calebscode.aoc.solutions;

import java.util.Set;

import net.calebscode.aoc.BasicSolution;
import net.calebscode.aoc.data.MapGrid;
import net.calebscode.aoc.geometry.Point2D;

public class AOC2025_Day04 extends BasicSolution<Integer> {

	private MapGrid<Character> grid;
	
	public AOC2025_Day04() {
		super(4);
		grid = input.asCharacterGrid(false, (x, y) -> ' ');
	}
	
	@Override
	public Integer solveFirst() {
		var accessibleRolls = computeAccessibleRolls(grid);
		return accessibleRolls.size();
	}

	@Override
	public Integer solveSecond() {
		var currentState = grid;
		var accessibleRolls = computeAccessibleRolls(grid);
		
		while (accessibleRolls.size() > 0) {
			currentState = removeAccessibleRolls(currentState, accessibleRolls);
			accessibleRolls = computeAccessibleRolls(currentState);
		}
		
		return currentState.getPointsWhere(c -> c == 'x').size();
	}
	
	private MapGrid<Character> removeAccessibleRolls(MapGrid<Character> currentState, Set<Point2D> accessible) {
		return currentState.map((x, y, c) -> accessible.contains(new Point2D(x, y)) ? 'x' : c);
	}

	private Set<Point2D> computeAccessibleRolls(MapGrid<Character> currentState) {
		return currentState
			.filterByValue(c -> c == '@')
			.getPointsWhere((p, c) -> {
				var numAdjacentRolls = 
					p.adjacent()
						.stream()
						.filter(adjacent -> currentState.get(adjacent) == '@')
						.count();
				
				return numAdjacentRolls < 4;
			});
	}

}
