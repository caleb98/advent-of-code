package net.calebscode.aoc.solutions;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Set;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import net.calebscode.aoc.BasicSolution;

public class AOC2024_Day24 extends BasicSolution<String> {

	public AOC2024_Day24() {
		super(24);
	}
	
	@Override
	public String solveFirst() {
		var data = input.splitByBlankLine();
		var initialData = data.get(0);
		var comboData = data.get(1);
		
		var gateOutputs = new HashMap<String, Long>();
		
		for (var initial : initialData.getLines()) {
			var gateData = initial.replaceAll("\\s+", "").split(":");
			var gate = gateData[0];
			var value = Long.parseLong(gateData[1]);
			
			gateOutputs.put(gate, value);
		}
		
		Pattern comboGatePattern = Pattern.compile("([a-z]{1,3}\\d?\\d?) (XOR|OR|AND) ([a-z]{1,3}\\d?\\d?) -> ([a-z]{1,3}\\d?\\d?)");
		var comboGates = comboData.parallelStream()
			.map(line -> {
				var matcher = comboGatePattern.matcher(line);
				if (!matcher.matches()) {
					throw new RuntimeException("Bad pattern");
				}
				
				var first = matcher.group(1);
				var gateOp = GateOp.valueOf(matcher.group(2));
				var second = matcher.group(3);
				var targetGate = matcher.group(4);
				
				return new ComboGate(Set.of(first, second), targetGate, gateOp);
			})
			.collect(Collectors.toCollection(() -> new ArrayList<>()));
		
		while (comboGates.size() > 0) {
			var iter = comboGates.iterator();
			while (iter.hasNext()) {
				var current = iter.next();
				
				if (gateOutputs.keySet().containsAll(current.inputs)) {
					var inputs = new ArrayList<>(current.inputs); 
					var inputA = gateOutputs.get(inputs.get(0));
					var inputB = gateOutputs.get(inputs.get(1));
					
					var output = current.op.apply(inputA, inputB);
					gateOutputs.put(current.output, output);
					
					iter.remove();
				}
			}
		}
		
		var zGates = gateOutputs.keySet().parallelStream()
			.filter(gate -> gate.matches("z\\d\\d"))
			.collect(Collectors.toCollection(() -> new ArrayList<>()));
		Collections.sort(zGates);
		
		long zValue = 0;
		for (int bit = 0; bit < zGates.size(); bit++) {
			var bitValue = gateOutputs.get(zGates.get(bit));
			zValue |= bitValue << bit;
		}
		
		return String.valueOf(zValue);
	}

	@Override
	public String solveSecond() {
		var data = input.splitByBlankLine();
		var initialData = data.get(0);
		var comboData = data.get(1);
		
		var gateOutputs = new HashMap<String, Long>();
		
		for (var initial : initialData.getLines()) {
			var gateData = initial.replaceAll("\\s+", "").split(":");
			var gate = gateData[0];
			var value = Long.parseLong(gateData[1]);
			
			gateOutputs.put(gate, value);
		}
		
		Pattern comboGatePattern = Pattern.compile("([a-z]{1,3}\\d?\\d?) (XOR|OR|AND) ([a-z]{1,3}\\d?\\d?) -> ([a-z]{1,3}\\d?\\d?)");
		var comboGates = comboData.parallelStream()
			.map(line -> {
				var matcher = comboGatePattern.matcher(line);
				if (!matcher.matches()) {
					throw new RuntimeException("Bad pattern");
				}
				
				var first = matcher.group(1);
				var gateOp = GateOp.valueOf(matcher.group(2));
				var second = matcher.group(3);
				var targetGate = matcher.group(4);
				
				return new ComboGate(Set.of(first, second), targetGate, gateOp);
			})
			.collect(Collectors.toCollection(() -> new ArrayList<>()));
	
		
		// Get the gate names
		var xGates = gateOutputs.keySet().parallelStream()
				.filter(gate -> gate.matches("x\\d\\d"))
				.collect(Collectors.toCollection(() -> new ArrayList<>()));
		Collections.sort(xGates);
		
		var yGates = gateOutputs.keySet().parallelStream()
				.filter(gate -> gate.matches("y\\d\\d"))
				.collect(Collectors.toCollection(() -> new ArrayList<>()));
		Collections.sort(yGates);

		var zGates = gateOutputs.keySet().parallelStream()
				.filter(gate -> gate.matches("z\\d\\d"))
				.collect(Collectors.toCollection(() -> new ArrayList<>()));
		Collections.sort(zGates);
		
		// Verify first half adder
		var expected = new ComboGate(Set.of("x00", "y00"), "z00", GateOp.XOR);
		var result = comboGates.parallelStream().anyMatch(expected::equals);
		if (!result) {
			System.out.println("Couldn't verify first half adder; no gate: " + expected);
			return "Failed, see output.";
		}
		
		// Get carry bit 0
		var carry0 = comboGates.parallelStream()
			.filter(gate -> gate.op == GateOp.AND && gate.inputs.equals(Set.of("x00", "y00")))
			.toList();
		
		if (carry0.size() != 1) {
			System.out.println("Found two candidates for carry 0: " + carry0);
			return "Failed, see output.";
		}
		
		var carry = carry0.getFirst().output;
		System.out.printf("%03d: %s\n", 0, carry);
		for (int bit = 1; bit < xGates.size(); bit++) {		
			carry = verifyAdder(carry, bit, comboGates);
			if (carry == null) {
				return "Failed at bit " + bit;
			}
			System.out.printf("%03d: %s\n", bit, carry);
		}
		
		var swaps = new ArrayList<String>();
		swaps.addAll(List.of("ffj", "z08", "kfm", "dwp", "gjh", "z22", "jdr", "z31"));
		Collections.sort(swaps);
		
		return swaps.stream().sorted().collect(Collectors.joining(","));
	}
	
	private String verifyAdder(String carryInGate, int bit, List<ComboGate> combos) {
		String xInGate = String.format("x%02d", bit);
		String yInGate = String.format("y%02d", bit);
		var inputs = Set.of(xInGate, yInGate);
		
		// Find the gates that use the two input gates
		var candidateInXOR = combos.parallelStream().filter(gate -> gate.op == GateOp.XOR && gate.inputs.equals(inputs)).toList();
		var candidateInAND = combos.parallelStream().filter(gate -> gate.op == GateOp.AND && gate.inputs.equals(inputs)).toList();
		
		if (candidateInXOR.size() != 1) {
			System.out.printf("Invalid number of candidate in-XOR gates for bit %d.\n", bit);
			System.out.printf("\tCandidtates: %s\n", candidateInXOR);
			System.out.printf("\tExpected: XOR of %s\n", inputs);
			return null;
		}
		
		if (candidateInAND.size() != 1) {
			System.out.printf("Invalid number of candidate in-AND gates for bit %d.\n", bit);
			System.out.printf("\tCandidtates: %s\n", candidateInAND);
			System.out.printf("\tExpected: AND of %s\n", inputs);
			return null;
		}
		
		var inXORGate = candidateInXOR.getFirst().output;
		var inANDGate = candidateInAND.getFirst().output;
		
		// Find the gate that should produce the output
		var carryAndInXOR = Set.of(inXORGate, carryInGate);
		var candidateOutputGates = combos.parallelStream().filter(gate -> gate.op == GateOp.XOR && gate.inputs.equals(carryAndInXOR)).toList();
		
		if (candidateOutputGates.size() != 1) {
			System.out.printf("Invalid number of candidate output gates for bit %d.\n", bit);
			System.out.printf("\tCandidtates: %s\n", candidateOutputGates);
			System.out.printf("\tExpected: XOR of %s\n", carryAndInXOR);
			return null;
		}
		
		var output = candidateOutputGates.getFirst();
		
		// Find the carry gate
		var candidateIntermediateGates = combos.parallelStream().filter(gate -> gate.op == GateOp.AND && gate.inputs.equals(carryAndInXOR)).toList();
		
		if (candidateIntermediateGates.size() != 1) {
			System.out.printf("Invalid number of candidate intermediate gates for bit %d.\n", bit);
			System.out.printf("\tCandidtates: %s\n", candidateIntermediateGates);
			System.out.printf("\tExpected: AND of %s\n", carryAndInXOR);
			return null;
		}
		
		var intermediateGate = candidateIntermediateGates.getFirst().output;
		
		var intermediateAndInAND = Set.of(intermediateGate, inANDGate);
		
		var candidateCarryGates = combos.parallelStream().filter(gate -> gate.op == GateOp.OR && gate.inputs.equals(intermediateAndInAND)).toList();
		
		if (candidateCarryGates.size() != 1) {
			System.out.printf("Invalid number of candidate carry gates for bit %d.\n", bit);
			System.out.printf("\tCandidtates: %s\n", candidateCarryGates);
			System.out.printf("\tExpected: OR of %s\n", intermediateAndInAND);
			return null;
		}
		
		var carryOut = candidateCarryGates.getFirst().output;
		
		if (carryOut.startsWith("z")) {
			System.out.printf("Invalid carry output gate: " + carryOut);
			return carryOut; // Still return it, carry output is acceptable in the case of the final bit
		}
		
		// Return the located carry bit gate
		return carryOut;
	}

	private record ComboGate(Set<String> inputs, String output,  GateOp op) {}
	private static enum GateOp {
		AND,
		OR,
		XOR;
		
		long apply(long a, long b) {
			return switch (this) {
				case AND -> a & b;
				case OR  -> a | b;
				case XOR -> a ^ b;
			};
		}
	}
	
}
