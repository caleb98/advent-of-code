class_name ProblemInput extends RefCounted


var _raw_input : String


static func from_day_file(day: int) -> ProblemInput:
	var file = FileAccess.open("inputs/day%d.txt" % day, FileAccess.READ)
	if file == null:
		return null
	
	var raw_input = file.get_as_text()
	file.close()
	return ProblemInput.new(raw_input)


func _init(raw_input: String) -> void:
	_raw_input = raw_input


func as_lines() -> Array[String]:
	var result: Array[String] = []
	for line in _raw_input.split("\n"):
		if not line.is_empty():
			result.push_back(line)
	return result


func as_lines_mapped(mapping: Callable) -> Array:
	return as_lines().map(mapping)


func raw_input() -> String:
	return _raw_input
