package net.calebscode.aoc.solutions;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Set;

import net.calebscode.aoc.BasicSolution;
import net.calebscode.aoc.geometry.Point3D;

public class AOC2025_Day08 extends BasicSolution<Long> {

	private static final int NUM_CONNECTIONS = 1000;
	
	record Pair(Point3D a, Point3D b) {
		
		double dist() {
			return a.distance(b);
		}
		
	}
	
	public AOC2025_Day08() {
		super(8);
	}
	
	@Override
	public Long solveFirst() {
		var points = input.stream()
			.map(s -> s.split(","))
			.map(p -> new Point3D(Integer.parseInt(p[0]), Integer.parseInt(p[1]), Integer.parseInt(p[2])))
			.toList();
	
		var pairs = new ArrayList<Pair>();
		for (int i = 0; i < points.size(); i++) {
			for (int j = i + 1; j < points.size(); j++) {
				pairs.add(new Pair(points.get(i), points.get(j)));
			}
		}
		
		Collections.sort(pairs, (a, b) -> Double.compare(a.dist(), b.dist()));
		
		var pointToNet = new HashMap<Point3D, Integer>();
		var netToPoint = new HashMap<Integer, Set<Point3D>>();
		
		var counter = 0;
		for (var p : points) {
			pointToNet.put(p, counter);
			netToPoint.computeIfAbsent(counter, HashSet::new).add(p);
			counter++;
		}
		
		for (int i = 0; i < NUM_CONNECTIONS; i++) {
			var pair = pairs.get(i);
			int aNet = pointToNet.getOrDefault(pair.a, -1);
			int bNet = pointToNet.getOrDefault(pair.b, -1);
			
			if (aNet != bNet) {
				// A and B are both already connected to separate networks, so combine the two
				var removed = netToPoint.remove(bNet);
				netToPoint.get(aNet).addAll(removed);
				for (var p : removed) {
					pointToNet.put(p, aNet);
				}
			}
		}
		
		var networks = new ArrayList<>(netToPoint.values());
		Collections.sort(networks, (a, b) -> -Integer.compare(a.size(), b.size()));
		
		long a = networks.get(0).size();
		long b = networks.get(1).size();
		long c = networks.get(2).size();
		
		return a * b * c;
	}

	@Override
	public Long solveSecond() {
		var points = input.stream()
			.map(s -> s.split(","))
			.map(p -> new Point3D(Integer.parseInt(p[0]), Integer.parseInt(p[1]), Integer.parseInt(p[2])))
			.toList();
	
		var pairs = new ArrayList<Pair>();
		for (int i = 0; i < points.size(); i++) {
			for (int j = i + 1; j < points.size(); j++) {
				pairs.add(new Pair(points.get(i), points.get(j)));
			}
		}
		
		Collections.sort(pairs, (a, b) -> Double.compare(a.dist(), b.dist()));
		
		var pointToNet = new HashMap<Point3D, Integer>();
		var netToPoint = new HashMap<Integer, Set<Point3D>>();
		
		var counter = 0;
		for (var p : points) {
			pointToNet.put(p, counter);
			netToPoint.computeIfAbsent(counter, HashSet::new).add(p);
			counter++;
		}
		
		while (!pairs.isEmpty()) {
			var pair = pairs.removeFirst();
			int aNet = pointToNet.getOrDefault(pair.a, -1);
			int bNet = pointToNet.getOrDefault(pair.b, -1);
			
			if (aNet != bNet) {
				// A and B are both already connected to separate networks, so combine the two
				var removed = netToPoint.remove(bNet);
				netToPoint.get(aNet).addAll(removed);
				for (var p : removed) {
					pointToNet.put(p, aNet);
				}
			}
			
			if (netToPoint.size() == 1) {
				long aX = pair.a.getX();
				long bX = pair.b.getX();
				return aX * bX;
			}
		}
		
		return null;
	}

}
