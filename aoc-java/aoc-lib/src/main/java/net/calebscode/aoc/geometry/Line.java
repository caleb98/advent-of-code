package net.calebscode.aoc.geometry;

public class Line {

	private LineDefinition def;
	
	public Line(double x1, double y1, double x2, double y2) {
		def = new LineDefinition.Segment(x1, y1, x2, y2);
	}
	
	public double slope() {
		return def.slope();
	}
	
	public double length() {
		return def.length();
	}
	
	public boolean intersects(Line other) {
		return def.intersects(other.def);
	}
	
	private sealed interface LineDefinition {
		
		double slope();
		double length();
		boolean intersects(LineDefinition other);
		
		record Segment(double x1, double y1, double x2, double y2) implements LineDefinition {
			
			public double slope() {
				double denom = x2 - x1;
				return denom == 0 ? Double.NaN : (y2 - y1) / denom;
			}
			
			public double length() {
				return Math.sqrt(Math.pow(x1 - x2, 2) + Math.pow(y1 - y2, 2));
			}
			
			public boolean intersects(LineDefinition other) {
				return switch (other) {
					case Segment(var x1, var y1, var x2, var y2) -> {
						
						yield false;
					}
				};
			}
		}
		
	}
	
}
