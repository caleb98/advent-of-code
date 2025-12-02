class_name TimeSettings extends RefCounted

const MAX_TIME_SCALE := INF
const MIN_TIME_SCALE := 0.01

static var time_scale := 1.0


## Used to determine whether animations should be performed based on the current
## time scale.
static func should_animate() -> bool:
	return time_scale != INF
