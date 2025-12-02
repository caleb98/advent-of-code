class_name TimeSettings extends RefCounted

static var time_scale := 1.0


static func is_animating() -> bool:
	return time_scale != INF


static func is_instant() -> bool:
	return time_scale == INF
