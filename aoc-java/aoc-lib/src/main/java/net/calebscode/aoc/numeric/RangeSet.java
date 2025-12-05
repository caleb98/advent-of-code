package net.calebscode.aoc.numeric;

import java.util.HashSet;
import java.util.Set;
import java.util.stream.LongStream;

public class RangeSet {

	private Set<Range> ranges;

	public RangeSet() {
		ranges = new HashSet<>();
	}
	
	public RangeSet(Range from) {
		ranges = new HashSet<>();
		ranges.add(from);
	}
	
	public RangeSet(RangeSet from) {
		ranges = new HashSet<>(from.ranges);
	}

	/**
	 * @return the sum of the lengths of each range in this set
	 */
	public long length() {
		return ranges.stream().mapToLong(Range::length).sum();
	}

	public LongStream stream() {
		return ranges.stream().flatMapToLong(Range::stream).sorted();
	}

	public void add(Range range) {
		// If the range overlaps any existing range,
		// replace them with their union.
		var iter = ranges.iterator();
		var current = range;
		while (iter.hasNext()) {
			var present = iter.next();

			if (current.isAdjacent(present)) {
				iter.remove();
				current = current.union(present);
			}
		}

		ranges.add(current);
	}
	
	public RangeSet with(Range range) {
		var setWithRange = new RangeSet(this);
		setWithRange.add(range);
		return setWithRange;
	}

	public RangeSet union(RangeSet other) {
		RangeSet union = new RangeSet();
		var allRanges = new HashSet<Range>(ranges);
		allRanges.addAll(ranges);
		allRanges.addAll(other.ranges);
		allRanges.forEach(union::add);
		return union;
	}

	public boolean contains(long value) {
		return ranges.stream().anyMatch(r -> r.contains(value));
	}
}
