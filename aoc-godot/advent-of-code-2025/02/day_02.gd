extends Solver

class IdRange:
	var start: int
	var end: int
	
	func _init(range_start: int, range_end: int) -> void:
		start = range_start
		end = range_end
	
	
	func _to_string() -> String:
		return "[%d-%d]" % [start, end]


var _input: ProblemInput


func _ready() -> void:
	_input = ProblemInput.from_day_file(2)
	_solve()


func _solve() -> void:
	var range_strings := _input\
		.raw_input()\
		.replace("\n", "")\
		.split(",")
	
	var single_repeats: Array[int] = []
	var multi_repeats: Array[int] = []
	
	for raw in range_strings:
		for id in _parse_id_range(raw):
			if _is_single_repeat(id):
				single_repeats.push_back(id)
			
			if _is_n_repeat(id):
				multi_repeats.push_back(id)
				print(id)
	
	var single_repeat_sum: int = single_repeats.reduce(_sum, 0)
	var multi_repeat_sum: int = multi_repeats.reduce(_sum, 0)
	
	print("single_repeat_sum: %d" % single_repeat_sum)
	print("multi_repeat_sum: %d" % multi_repeat_sum)


func _parse_id_range(raw: String) -> Array:
	var split := raw.split("-")
	var start := int(split[0])
	var end := int(split[1])
	return range(start, end + 1)


func _is_single_repeat(num: int) -> bool:
	var string_rep := str(num)
	if len(string_rep) % 2 != 0:
		return false
	
	var half := len(string_rep) / 2
	var a := string_rep.substr(0, half)
	var b := string_rep.substr(half)
	
	return a == b


func _is_n_repeat(num: int) -> bool:
	var string_rep := str(num)
	var length := len(string_rep)
	
	for factor in range(1, (length / 2) + 1):
		if length % factor != 0:
			continue
		
		var base := string_rep.substr(0, factor)
		var all_same := true
		for start in range(factor, length, factor):
			var test := string_rep.substr(start, factor)
			if test != base:
				all_same = false
				break
		
		if all_same:
			return true
	
	return false


#func _has_repeats(num: int) -> bool:
	#var string_rep := str(num)
	#for repeat_len in range(1, len(string_rep) / 2 + 1):
		#for start in range(0, len(string_rep) - 2 * repeat_len + 1):
			#var a := string_rep.substr(start, repeat_len)
			#var b := string_rep.substr(start + repeat_len, repeat_len)
			#if a == b:
				#return true
	#
	#return false

func _sum(a: int, b: int) -> int:
	return a + b
