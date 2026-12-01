package net.calebscode.aoc.solutions;

import java.util.ArrayList;
import java.util.Collections;

import net.calebscode.aoc.BasicSolution;
import net.calebscode.aoc.geometry.Point2D;

public class AOC2025_Day09 extends BasicSolution<Long> {

	record Rect(Point2D a, Point2D b) {
		
		long area() {
			long width = 1 + Math.abs(a.getX() - b.getX());
			long height = 1 + Math.abs(a.getY() - b.getY());
			return width * height;
		}
		
	}
	
	public AOC2025_Day09() {
		super(9);
	}
	
	@Override
	public Long solveFirst() {
		var redTiles = input
			.parallelStream()
			.map(s -> {
				var parts = s.trim().split(",");
				int x = Integer.parseInt(parts[0]);
				int y = Integer.parseInt(parts[1]);
				return new Point2D(x, y);
			})
			.toList();
		
		var rects = new ArrayList<Rect>();
		for (int i = 0; i < redTiles.size(); i++) {
			for (int j = i + 1; j < redTiles.size(); j++) {
				rects.add(new Rect(redTiles.get(i), redTiles.get(j)));
			}
		}
		
		Collections.sort(rects, (a, b) -> -Long.compare(a.area(), b.area()));
		return rects.get(0).area();
	}

	@Override
	public Long solveSecond() {		
		return null;
	}

}
