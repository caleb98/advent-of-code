package net.calebscode.aoc.solutions;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

import net.calebscode.aoc.BasicSolution;
import net.calebscode.aoc.QuestionInput;
import net.calebscode.aoc.data.Grid;
import net.calebscode.aoc.data.MapGrid;
import net.calebscode.aoc.geometry.Point2D;
import net.calebscode.aoc.pathfinding.DijkstraPathfinder;
import net.calebscode.aoc.pathfinding.DijkstraPathfinder.DijkstraPath;

public class AOC2024_Day21 extends BasicSolution<Long> {

	private QuestionInput keypads = new QuestionInput("/inputs/day21-keypad.txt");
	private Grid<Character> numpadGrid;
	private Grid<Character> arrowsGrid;
	
	public AOC2024_Day21() {
		super(21);
		var keypadData = keypads.splitByBlankLine();
		numpadGrid = new MapGrid<>(keypadData.get(0).asCharacterArray(), false, (x, y) -> '.');
		arrowsGrid = new MapGrid<>(keypadData.get(1).asCharacterArray(), false, (x, y) -> '.');
	}
	
	@Override
	public Long solveFirst() {
		Pattern digits = Pattern.compile("^(\\d+).*");
		return input.getLines().parallelStream()
			.mapToLong(code -> {
				long inputLength = getShortestPresses(code);
				
				System.out.printf(" %s -> %3d\n", code, inputLength);
				
				var matcher = digits.matcher(code);
				matcher.matches();
				long value = Long.parseLong(matcher.group(1));
				return value * inputLength;
			})
			.sum();
	}

	@Override
	public Long solveSecond() {		
		Pattern digits = Pattern.compile("^(\\d+).*");
		return input.getLines().stream()
			.mapToLong(code -> {
				var sequences = getArrowSequencesForNumpad(code);
				
				var total = 0;
				for (var seq : sequences) {
					// One less robot since the 25th is the one going from
					// arrows to the numpad robot
					total += getNumPressesForArrows(seq, 2);
				}
				
				System.out.printf(" %s -> %3d\n", code, total);
				
				var matcher = digits.matcher(code);
				matcher.matches();
				long value = Long.parseLong(matcher.group(1));
				return value * total;
			})
			.sum();
	}
	
	private record NumPressesArrowsInput(String sequence, int depth) {}
	private Map<NumPressesArrowsInput, Long> numPressesArrowsCache = new HashMap<>();
	private long getNumPressesForArrows(String sequence, int depth) {
		assert !(sequence.startsWith("A") && sequence.length() > 1);
		assert sequence.endsWith("A");

		if (depth == 0) {
			return sequence.length();
		}
		
		var cacheKey = new NumPressesArrowsInput(sequence, depth);
		if (numPressesArrowsCache.containsKey(cacheKey)) {
			return numPressesArrowsCache.get(cacheKey);
		}
		
		var fromA = "A" + sequence;
		long total = 0;
		for (int i = 0; i < fromA.length() - 1; i++) {
			var current = fromA.charAt(i);
			var next = fromA.charAt(i + 1);
			var sub = getShortestPathForArrows(current, next) + "A";
			total += getNumPressesForArrows(sub, depth - 1);
		}
		
		numPressesArrowsCache.put(cacheKey, total);
		return total;
	}
	
	private List<String> getArrowSequencesForNumpad(String numpadCode) {
		var path = numpadCode = "A" + numpadCode; // Robots start on A, so we need to move starting from A
		return IntStream.range(0, path.length() - 1)
			.mapToObj(index -> getShortestPathForNumpad(path.charAt(index), path.charAt(index + 1)))
			.map(seq -> seq + "A")
			.toList();
	}
	
	private record ShortestArrowsInput(Character from, Character to) {};
	private Map<ShortestArrowsInput, String> shortestArrowsCache = new HashMap<>();
	private String getShortestPathForArrows(Character from, Character to) {
		var cacheKey = new ShortestArrowsInput(from, to);
		if (shortestArrowsCache.containsKey(cacheKey)) {
			return shortestArrowsCache.get(cacheKey);
		}
		
		var fromPos = arrowsGrid.getPointsWhere(from::equals).iterator().next();
		var toPos = arrowsGrid.getPointsWhere(to::equals).iterator().next();
		
		var pathfinder = new DijkstraPathfinder<TransitionState>(
			state -> {				
				return List.of(
						new TransitionState(state.current.up(),    state.input + "^"),
						new TransitionState(state.current.down(),  state.input + "v"),
						new TransitionState(state.current.left(),  state.input + "<"),
						new TransitionState(state.current.right(), state.input + ">"))
					.stream()
					.filter(nextState -> nextState.input.length() <= 3) // Longest move for arrows is 3, so if we're going over that then we're definitively wrong
					.filter(nextState -> arrowsGrid.get(state.current) != '.')
					.toList();
			},
			(a, b) -> 1,
			state -> toPos.equals(state.current)
		);
		
		var allInputs = pathfinder.pathfindAllBest(List.of(new TransitionState(fromPos, "")))
			.stream()
			.map(DijkstraPath::getPath)
			.map(path -> {
				var input = new StringBuilder();
				for (int i = path.size() - 2; i >= 0; i--) {
					var prevPos = path.get(i + 1).current;
					var currPos = path.get(i).current;
					
					if (currPos.equals(prevPos.up())) input.append("^");
					else if (currPos.equals(prevPos.down())) input.append("v");
					else if (currPos.equals(prevPos.left())) input.append("<");
					else if (currPos.equals(prevPos.right())) input.append(">");
					else throw new RuntimeException("Invalid transition.");
				}
				return input.toString();
			})
			.collect(Collectors.groupingBy(inputs -> {
				if (inputs.length() == 0) return -1;
				
				int switches = 0;
				for (int i = 0; i < inputs.length() - 1; i++) {
					if (inputs.charAt(i) != inputs.charAt(i + 1)) switches++; 
				}
				
				return switches;
			}));
		
		var inputSwitchAmounts = new ArrayList<>(allInputs.keySet());
		Collections.sort(inputSwitchAmounts);
		var leastSwitches = inputSwitchAmounts.getFirst();
		
		// All inputs which switch the same amount of times will require the 
		// same amount of presses by a controlling bot, so just grab the first
		// one.
		var shortest = allInputs.get(leastSwitches).getFirst();
		shortestArrowsCache.put(cacheKey, shortest);
		return shortest;
	}
	
	private record ShortestNumpadInput(Character from, Character to) {};
	private Map<ShortestNumpadInput, String> shortestNumpadCache = new HashMap<>();
	private String getShortestPathForNumpad(Character from, Character to) {
		var cacheKey = new ShortestNumpadInput(from, to);
		if (shortestNumpadCache.containsKey(cacheKey)) {
			return shortestNumpadCache.get(cacheKey);
		}
		
		var fromPos = numpadGrid.getPointsWhere(from::equals).iterator().next();
		var toPos = numpadGrid.getPointsWhere(to::equals).iterator().next();
		
		var pathfinder = new DijkstraPathfinder<TransitionState>(
			state -> {				
				return List.of(
						new TransitionState(state.current.up(),    state.input + "^"),
						new TransitionState(state.current.down(),  state.input + "v"),
						new TransitionState(state.current.left(),  state.input + "<"),
						new TransitionState(state.current.right(), state.input + ">"))
					.stream()
					.filter(nextState -> nextState.input.length() <= 5) // Longest move for numpad is 5, so if we're going over that then we're definitively wrong
					.filter(nextState -> numpadGrid.get(state.current) != '.')
					.toList();
			},
			(a, b) -> 1,
			state -> toPos.equals(state.current)
		);
		
		var allInputs = pathfinder.pathfindAllBest(List.of(new TransitionState(fromPos, "")))
			.stream()
			.map(DijkstraPath::getPath)
			.map(path -> {
				var input = new StringBuilder();
				for (int i = path.size() - 2; i >= 0; i--) {
					var prevPos = path.get(i + 1).current;
					var currPos = path.get(i).current;
					
					if (currPos.equals(prevPos.up())) input.append("^");
					else if (currPos.equals(prevPos.down())) input.append("v");
					else if (currPos.equals(prevPos.left())) input.append("<");
					else if (currPos.equals(prevPos.right())) input.append(">");
					else throw new RuntimeException("Invalid transition.");
				}
				return input.toString();
			})
			.collect(Collectors.groupingBy(inputs -> {
				if (inputs.length() == 0) return -1;
				
				int switches = 0;
				for (int i = 0; i < inputs.length() - 1; i++) {
					if (inputs.charAt(i) != inputs.charAt(i + 1)) switches++; 
				}
				
				return switches;
			}));
		
		var inputSwitchAmounts = new ArrayList<>(allInputs.keySet());
		Collections.sort(inputSwitchAmounts);
		var leastSwitches = inputSwitchAmounts.getFirst();
		
		// All inputs which switch the same amount of times will require the 
		// same amount of presses by a controlling bot, so just grab the first
		// one.
		var shortest = allInputs.get(leastSwitches).getFirst();
		shortestNumpadCache.put(cacheKey, shortest);
		return shortest;
	}
	
	private int getShortestPresses(String targetOutput) {
		var pathfinder = new DijkstraPathfinder<KeypadState>(
			state -> getNextStates(state, targetOutput),
			(from, to) -> to.input.length() - from.input.length(),
			state -> state.output.equals(targetOutput)
		);
		
		var path = pathfinder.pathfind(List.of(new KeypadState(new Point2D(2, 3), new Point2D(2, 0), new Point2D(2, 0), "", "")));
		return path.getPath().getLast().input.length();
	}
	
	private List<KeypadState> getNextStates(KeypadState state, String targetOutput) {
		var nextStates = new HashSet<KeypadState>();
		
		// Terminate if we messed up the output
		if (!targetOutput.startsWith(state.output)) return List.of();
		
		// I press ^
		nextStates.add(new KeypadState(state.robotA, state.robotB, state.robotC.up(), state.output, state.input + "^"));
		
		// I press v
		nextStates.add(new KeypadState(state.robotA, state.robotB, state.robotC.down(), state.output, state.input + "v"));
		
		// I press <
		nextStates.add(new KeypadState(state.robotA, state.robotB, state.robotC.left(), state.output, state.input + "<"));
		
		// I press >
		nextStates.add(new KeypadState(state.robotA, state.robotB, state.robotC.right(), state.output, state.input + ">"));
		
		// I press A
		var nextInput = state.input + "A";
		var robotCPresses = arrowsGrid.get(state.robotC);
		if (robotCPresses != 'A') {
			nextStates.add(new KeypadState(state.robotA, getPointForArrowPress(state.robotB, robotCPresses), state.robotC, state.output, nextInput));
		}
		else {
			var robotBPresses = arrowsGrid.get(state.robotB);
			if (robotBPresses != 'A') {
				nextStates.add(new KeypadState(getPointForArrowPress(state.robotA, robotBPresses), state.robotB, state.robotC, state.output, nextInput));
			}
			else {
				var robotAPresses = numpadGrid.get(state.robotA);
				nextStates.add(new KeypadState(state.robotA, state.robotB, state.robotC, state.output + robotAPresses, nextInput));
			}
		}
		
		return nextStates.parallelStream()
				.filter(next -> numpadGrid.get(next.robotA) != '.' 
								&& arrowsGrid.get(next.robotB) != '.' 
								&& arrowsGrid.get(next.robotC) != '.')
				.toList();
	}
	
	private Point2D getPointForArrowPress(Point2D point, Character value) {
		return switch (value) {
			case '^' -> point.up();
			case 'v' -> point.down();
			case '<' -> point.left();
			case '>' -> point.right();
			default -> throw new RuntimeException("wrong");
		};
	}
	
	private static class TransitionState {
		
		Point2D current;
		String input;
		
		public TransitionState(Point2D current, String input) {
			this.current = current;
			this.input = input;
		}

		@Override
		public int hashCode() {
			return Objects.hash(current);
		}

		@Override
		public boolean equals(Object obj) {
			if (this == obj)
				return true;
			if (obj == null)
				return false;
			if (getClass() != obj.getClass())
				return false;
			TransitionState other = (TransitionState) obj;
			return Objects.equals(current, other.current);
		}
		
	}
	
	private static class KeypadState {
		
		Point2D robotA; 
		Point2D robotB; 
		Point2D robotC; 
		String output;
		String input;
		
		public KeypadState(Point2D robotA, Point2D robotB, Point2D robotC, String output, String input) {
			this.robotA = robotA;
			this.robotB = robotB;
			this.robotC = robotC;
			this.output = output;
			this.input = input;
		}
		
		@Override
		public int hashCode() {
			return Objects.hash(output, robotA, robotB, robotC);
		}
		
		@Override
		public boolean equals(Object obj) {
			if (this == obj)
				return true;
			if (obj == null)
				return false;
			if (getClass() != obj.getClass())
				return false;
			KeypadState other = (KeypadState) obj;
			return Objects.equals(output, other.output) && Objects.equals(robotA, other.robotA)
					&& Objects.equals(robotB, other.robotB) && Objects.equals(robotC, other.robotC);
		}
		
	}

}
