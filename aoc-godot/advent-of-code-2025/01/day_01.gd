extends Solver

var _input: ProblemInput
var _current_value := 50
var _zeros := 0
var _zero_crossings := 0

@onready var _value_label: Label = %ValueLabel
@onready var _instructions_label: RichTextLabel = %InstructionsLabel
@onready var _zeros_label: Label = %ZeroCountLabel
@onready var _instructions_input: TextEdit = %InstructionsInput


func _ready() -> void:
	TimeSettings.time_scale = 1000
	_input = ProblemInput.from_day_file(1)
	if _input != null:
		_instructions_input.text = _input.raw_input()


func _process(_delta: float) -> void:
	_update_labels()


func _reset() -> void:
	_current_value = 50
	_zeros = 0
	_zero_crossings = 0
	_update_labels()


func _solve() -> void:
	_reset()
	
	var finished_instructions := ""
	for instruction in _instructions_input.text.split("\n"):
		if instruction.is_empty():
			continue
			
		_instructions_label.text = "[color=yellow]%s[/color]\n%s" % [instruction, finished_instructions]
		await _turn_dial(instruction)
		
		var format := "%s\n%s"
		if _current_value == 0:
			format = "[color=green]%s[/color]\n%s"
		finished_instructions = format % [instruction, finished_instructions]
	
	_instructions_label.text = finished_instructions
	_update_labels()


func _turn_dial(instruction: String) -> void:
	var dir := -1 if instruction[0] == 'L' else 1
	var dist := instruction.to_int()
	var move := dir * dist
	var new_value := _current_value + move
	
	if new_value >= 100:
		_zero_crossings += new_value / 100
	elif new_value < 0:
		_zero_crossings += -new_value / 100
		# Unless we were already at zero, then moving into the negatives means we have at least
		# one zero crossing.
		if _current_value != 0:
			_zero_crossings += 1
	elif new_value == 0:
		_zero_crossings += 1
	
	new_value = posmod(new_value, 100)
	if new_value == 0:
		_zeros += 1
	
	if TimeSettings.is_instant():
		_current_value = new_value
	else:
		await _animate_current_value(new_value)
		if _current_value == 0:
			await _flash_current_value()
		else:
			await wait_max(0.25)


func _animate_current_value(new_value: int) -> void:
	await get_tree()\
		.create_tween()\
		.set_ease(Tween.EASE_IN_OUT)\
		.set_trans(Tween.TRANS_CUBIC)\
		.tween_property(self, "_current_value", new_value, time(0.25))\
		.finished


func _flash_current_value() -> void:
	var tween := get_tree().create_tween()
	tween.set_parallel(false)
	var original_color := _value_label.label_settings.font_color
	tween.tween_property(_value_label.label_settings, "font_color", Color.GREEN, time_max(0.25))
	tween.tween_property(_value_label.label_settings, "font_color", original_color, time_max(0.25))
	tween.tween_property(_value_label.label_settings, "font_color", Color.GREEN, time_max(0.25))
	tween.tween_property(_value_label.label_settings, "font_color", original_color, time_max(0.25))
	await tween.finished


func _update_labels() -> void:
	_value_label.text = str(_current_value)
	_zeros_label.text = "%d (%d)" % [_zeros, _zero_crossings]


func _on_solve_button_pressed() -> void:
	_solve()
