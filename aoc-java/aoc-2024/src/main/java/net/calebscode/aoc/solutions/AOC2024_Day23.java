package net.calebscode.aoc.solutions;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import net.calebscode.aoc.BasicSolution;

public class AOC2024_Day23 extends BasicSolution<String> {

	public AOC2024_Day23() {
		super(23);
	}
	
	@Override
	public String solveFirst() {
		var connections = loadConnections();
		
		var setsOfThree = new HashSet<Set<String>>();
		for (var computer : connections.keySet()) {
			var connected = connections.get(computer);
			
			for (var first : connected) {
				for (var second : connected) {
					if (first == second) continue;
					
					if (connections.get(first).contains(second)) {
						setsOfThree.add(Set.of(computer, first, second));
					}
				}
			}
		}
		
		System.out.println(connections.size());
		
		var potentialMatches = setsOfThree.parallelStream()
			.filter(set -> set.stream().anyMatch(computer -> computer.startsWith("t")))
			.collect(Collectors.toSet());
		
		return String.valueOf(potentialMatches.size());
	}

	/*
	 * This is not what I used, but it looks like there's an algorithm for this. 
	 * See this wikipedia page to learn more about how you can calculate this
	 * efficiently:
	 * 
	 * https://en.wikipedia.org/wiki/Bron%E2%80%93Kerbosch_algorithm
	 */
	@Override
	public String solveSecond() {
		var connections = loadConnections();
		var potentialSets = new HashSet<Set<String>>();
		
		for (var computer : connections.keySet()) {
			var connected = new ArrayList<>(connections.get(computer));
			
			for (int i = 0; i < Math.pow(2, connected.size()); i++) {
				var potential = new HashSet<String>();
				potential.add(computer);
				for (int j = 0; j < connected.size(); j++) {
					if ((i & (1 << j)) > 0) {
						potential.add(connected.get(j));
					}
				}
				potentialSets.add(potential);
			}
		}
		
		var potentialSetsList = new ArrayList<>(potentialSets);
		Collections.sort(potentialSetsList, (a, b) -> -Integer.compare(a.size(), b.size()));
		
		Set<String> bestSet = new HashSet<>();
		for (var test : potentialSetsList) {
			if (isFullyConnected(connections, new ArrayList<>(test))) {
				System.out.println("Found fully connected set: " + test);
				bestSet = test;
				break;
			}
		}
		
		return bestSet.stream().sorted().collect(Collectors.joining(","));
	}
	
	private boolean isFullyConnected(Map<String, Set<String>> connections, List<String> test) {
		for (int i = 0; i < test.size(); i++) {
			for (int j = i + 1; j < test.size(); j++) {
				var first = test.get(i);
				var second = test.get(j);
				
				if (!connections.get(first).contains(second)) {
					return false;
				}
			}
		}
		
		return true;
	}
	
	private HashMap<String, Set<String>> loadConnections() {
		var connections = new HashMap<String, Set<String>>();
		
		for (var line : input.getLines()) {
			var data = line.split("-");
			
			var leftConnections = connections.computeIfAbsent(data[0], x -> new HashSet<>());
			var rightConnections = connections.computeIfAbsent(data[1], x -> new HashSet<>());
			leftConnections.add(data[1]);
			rightConnections.add(data[0]);
		}
		return connections;
	}
	
	private record Connection(String computer, Set<String> connected) {}

}
