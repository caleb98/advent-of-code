class_name TimeSettingsPanel extends PanelContainer


@onready var _multiplier_label: Label = %MultiplierLabel
@onready var _speed_slider: HSlider = %SpeedSlider


func _ready() -> void:
	_speed_slider.value = TimeSettings.time_scale


func _on_speed_slider_value_changed(value: float) -> void:
	if value < 100:
		_multiplier_label.text = "%.2fx" % value
		TimeSettings.time_scale = value
	elif value == _speed_slider.max_value:
		_multiplier_label.text = "max"
		TimeSettings.time_scale = INF
	else:
		_multiplier_label.text = "%.0fx" % value
		TimeSettings.time_scale = value
	
